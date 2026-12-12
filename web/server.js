import compression from "compression";
import cors from "cors";
import express from "express";
import fs from "fs";
import path from "path";
import { fileURLToPath } from "url";
import {
  CATALOG_CATEGORIES,
  CURATED_FRANCHISES,
  FIREBASE_CONFIG,
  OPEN_CATALOG,
  buildSampleVtt,
  checkUserMembershipFromFirestore,
  convertSrtToVtt,
  isDirectEmbeddableUrl,
  matchesCatalogCategory,
  resolveSmartSources,
  setMembershipInFirestore,
  verifyFirebaseIdToken
} from "./lib/sourceEngine.js";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const PUBLIC_DIR = path.join(__dirname, "public");
const CANONICAL_DOMAIN = process.env.CANONICAL_DOMAIN || "animeverse.com.ar";

const VALID_SPA_PREFIXES = [
  "/",
  "/catalogo",
  "/biblioteca",
  "/perfiles",
  "/membresia",
  "/admin",
  "/notificaciones",
  "/descargar-apk"
];

function resolveLocalApkPath() {
  const candidates = [
    path.join(PUBLIC_DIR, "downloads", "animeverse.apk"),
    path.resolve(__dirname, "..", ".build-outputs", "app-debug.apk")
  ];
  return candidates.find((p) => fs.existsSync(p)) || null;
}

function isSpaRoute(pathname) {
  if (VALID_SPA_PREFIXES.includes(pathname)) return true;
  if (/^\/anime\/[a-zA-Z0-9_\-]+$/.test(pathname)) return true;
  if (/^\/ver\/[a-zA-Z0-9_\-]+(\/\d+(\/\d+)?)?$/.test(pathname)) return true;
  return false;
}

export function createApp({ fetchImpl = fetch, verifyHealth = true } = {}) {
  const app = express();
  app.set("trust proxy", true);
  app.use(compression());
  app.use(express.json({ limit: "256kb" }));

  const extraOrigin = process.env.PUBLIC_ORIGIN ? [process.env.PUBLIC_ORIGIN] : [];
  app.use(
    cors({
      origin: [
        "https://animeverse.com.ar",
        "https://www.animeverse.com.ar",
        /\.onrender\.com$/,
        /\.koyeb\.app$/,
        /\.fly\.dev$/,
        /\.run\.app$/,
        /^http:\/\/localhost:\d+$/,
        /^http:\/\/127\.0\.0\.1:\d+$/,
        ...extraOrigin
      ],
      credentials: true
    })
  );

  // Domain & HTTPS canonical enforcement middleware (www -> animeverse.com.ar, http -> https in prod)
  app.use((req, res, next) => {
    const rawHost = String(req.headers["x-forwarded-host"] || req.headers.host || "").split(",")[0].split(":")[0].trim().toLowerCase();
    const proto = String(req.headers["x-forwarded-proto"] || req.protocol || "http").toLowerCase();
    const isProd = process.env.NODE_ENV === "production";

    if (rawHost === `www.${CANONICAL_DOMAIN}`) {
      return res.redirect(301, `https://${CANONICAL_DOMAIN}${req.originalUrl}`);
    }
    if (isProd && rawHost === CANONICAL_DOMAIN && proto !== "https") {
      return res.redirect(301, `https://${CANONICAL_DOMAIN}${req.originalUrl}`);
    }

    res.setHeader("X-Content-Type-Options", "nosniff");
    res.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
    if (isProd || proto === "https") {
      res.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload");
    }
    next();
  });

  // --- API Endpoints ---
  app.get("/api/health", (_req, res) => {
    res.json({
      ok: true,
      service: "AnimeVerse Web API",
      domain: CANONICAL_DOMAIN,
      projectId: FIREBASE_CONFIG.projectId,
      databaseId: FIREBASE_CONFIG.databaseId
    });
  });

  app.get("/api/config/public", (_req, res) => {
    const apkAvailable = Boolean(process.env.APK_DOWNLOAD_URL || resolveLocalApkPath());
    res.json({
      firebaseConfig: FIREBASE_CONFIG,
      canonicalUrl: `https://${CANONICAL_DOMAIN}`,
      apkAvailable
    });
  });

  app.get(["/api/download/apk", "/animeverse.apk"], (_req, res) => {
    const externalApk = String(process.env.APK_DOWNLOAD_URL || "").trim();
    if (externalApk && externalApk.startsWith("http")) {
      return res.redirect(302, externalApk);
    }
    const localApk = resolveLocalApkPath();
    if (localApk) {
      return res.download(localApk, "AnimeVerse.apk");
    }
    return res.redirect(302, "/descargar-apk");
  });

  app.get("/api/catalog/featured", async (_req, res) => {
    let livePopular = [];
    try {
      const resp = await fetchImpl("https://api.jikan.moe/v4/top/anime?filter=bypopularity&limit=16", {
        headers: { "User-Agent": "AnimeVerse-Web/4.0" }
      });
      if (resp.ok) {
        const json = await resp.json();
        livePopular = (json.data || []).map((item) => ({
          id: `mal_${item.mal_id}`,
          malId: item.mal_id,
          title: item.title_english || item.title,
          synopsis: item.synopsis || "Sin sinopsis disponible en MyAnimeList.",
          coverUrl: item.images?.webp?.large_image_url || item.images?.jpg?.large_image_url || "",
          bannerUrl: item.images?.webp?.large_image_url || "",
          genres: (item.genres || []).map((g) => g.name).slice(0, 4),
          year: item.year || 2024,
          status: item.airing ? "En emisión" : "Finalizado",
          seasonsCount: 1,
          episodesCount: item.episodes || 12,
          rating: item.score || 7.9,
          popularityRank: item.popularity || 999,
          mediaCategory: item.type === "Movie" ? "Películas" : item.type === "OVA" ? "OVAs" : item.type === "Special" ? "Especiales" : "Series",
          languages: ["Japonés", "Español Latino"],
          officialLinks: (item.streaming || []).map((s) => ({ site: s.name, url: s.url, isStreaming: true })),
          hasPlayableSource: false
        }));
      }
    } catch {
      // Graceful fallback to open + curated catalogs
    }

    const merged = [...OPEN_CATALOG, ...CURATED_FRANCHISES];
    const seen = new Set(merged.map((a) => a.id));
    for (const item of livePopular) {
      if (!seen.has(item.id)) {
        seen.add(item.id);
        merged.push(item);
      }
    }
    res.json({ items: merged, categories: CATALOG_CATEGORIES });
  });

  app.get("/api/catalog/search", async (req, res) => {
    const q = String(req.query.q || "").trim();
    const genre = String(req.query.genre || "").trim();
    const category = String(req.query.category || "Todo").trim();

    const matchesFilters = (a) => {
      const mQ =
        !q ||
        a.title.toLowerCase().includes(q.toLowerCase()) ||
        (a.synopsis || "").toLowerCase().includes(q.toLowerCase()) ||
        (a.franchiseTag || "").toLowerCase().includes(q.toLowerCase());
      const mG = !genre || (a.genres || []).some((g) => g.toLowerCase() === genre.toLowerCase());
      const mC = matchesCatalogCategory(a, category);
      return mQ && mG && mC;
    };

    const localMatches = [...OPEN_CATALOG, ...CURATED_FRANCHISES].filter(matchesFilters);

    if (!q) {
      return res.json({ items: localMatches });
    }

    let remoteItems = [];
    try {
      const resp = await fetchImpl(`https://api.jikan.moe/v4/anime?q=${encodeURIComponent(q)}&limit=18`, {
        headers: { "User-Agent": "AnimeVerse-Web/4.0" }
      });
      if (resp.ok) {
        const json = await resp.json();
        remoteItems = (json.data || []).map((item) => ({
          id: `mal_${item.mal_id}`,
          malId: item.mal_id,
          title: item.title_english || item.title,
          synopsis: item.synopsis || "Sin sinopsis disponible.",
          coverUrl: item.images?.webp?.large_image_url || item.images?.jpg?.large_image_url || "",
          bannerUrl: item.images?.webp?.large_image_url || "",
          genres: (item.genres || []).map((g) => g.name).slice(0, 4),
          year: item.year || 2024,
          status: item.airing ? "En emisión" : "Finalizado",
          seasonsCount: 1,
          episodesCount: item.episodes || 12,
          rating: item.score || 7.8,
          popularityRank: item.popularity || 999,
          mediaCategory: item.type === "Movie" ? "Películas" : item.type === "OVA" ? "OVAs" : item.type === "Special" ? "Especiales" : "Series",
          languages: ["Japonés", "Español Latino"],
          officialLinks: (item.streaming || []).map((s) => ({ site: s.name, url: s.url, isStreaming: true })),
          hasPlayableSource: false
        }));
      }
    } catch {
      // graceful offline fallback
    }

    const seen = new Set(localMatches.map((a) => a.id));
    const combined = [...localMatches];
    for (const r of remoteItems) {
      if (!seen.has(r.id) && matchesFilters(r)) {
        seen.add(r.id);
        combined.push(r);
      }
    }
    res.json({ items: combined });
  });

  app.get("/api/sources/resolve", async (req, res) => {
    const authHeader = String(req.headers.authorization || "");
    const idToken = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : null;
    const animeId = String(req.query.animeId || "").trim();
    const seasonNumber = Number(req.query.season || 1);
    const episodeNumber = Number(req.query.episode || 1);
    const title = String(req.query.title || "").trim();
    const requestedServer = String(req.query.server || "zeus").trim();

    const forceRefresh = req.query.refresh === "1" || req.query.refresh === "true";

    if (!animeId) {
      return res.status(400).json({ error: "MISSING_ANIME_ID", message: "animeId es obligatorio" });
    }

    const result = await resolveSmartSources({
      animeId,
      seasonNumber,
      episodeNumber,
      title,
      requestedServer,
      idToken,
      fetchImpl,
      verifyHealth,
      forceRefresh
    });
    return res.status(result.status).json(result);
  });

  app.get("/api/subtitles/sample/:episodeId.vtt", (req, res) => {
    const lang = String(req.query.lang || "es").trim();
    const vtt = buildSampleVtt(req.params.episodeId, lang);
    res.setHeader("Content-Type", "text/vtt; charset=utf-8");
    res.setHeader("Cache-Control", "public, max-age=3600");
    return res.status(200).send(vtt);
  });

  app.get("/api/subtitles/fetch", async (req, res) => {
    const rawUrl = String(req.query.url || "").trim();
    if (!rawUrl || !isDirectEmbeddableUrl(rawUrl)) {
      return res.status(400).json({ error: "INVALID_SUBTITLE_URL", message: "URL de subtítulo no autorizada." });
    }
    let parsed;
    try {
      parsed = new URL(rawUrl);
    } catch {
      return res.status(400).json({ error: "INVALID_SUBTITLE_URL", message: "URL malformada." });
    }
    const host = parsed.hostname.toLowerCase();
    if (host === "localhost" || host === "127.0.0.1" || host.startsWith("169.254.") || host.startsWith("10.") || host.startsWith("192.168.")) {
      return res.status(403).json({ error: "FORBIDDEN_HOST", message: "Host no permitido." });
    }
    try {
      const resp = await fetchImpl(rawUrl, { headers: { "User-Agent": "AnimeVerse-Web/4.0 (Subtitles)" } });
      if (!resp.ok) {
        return res.status(502).json({ error: "SUBTITLE_FETCH_FAILED", message: "No se pudo obtener el archivo de subtítulos." });
      }
      const rawText = await resp.text();
      const vtt = convertSrtToVtt(rawText);
      res.setHeader("Content-Type", "text/vtt; charset=utf-8");
      return res.status(200).send(vtt);
    } catch {
      return res.status(502).json({ error: "SUBTITLE_FETCH_FAILED", message: "Error al cargar subtítulos." });
    }
  });

  app.get("/api/membership/status", async (req, res) => {
    const authHeader = String(req.headers.authorization || "");
    const idToken = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : null;
    const user = await verifyFirebaseIdToken(idToken, fetchImpl);
    if (!user) {
      return res.status(401).json({ error: "UNAUTHORIZED", message: "Inicia sesión para consultar tu membresía." });
    }
    const status = await checkUserMembershipFromFirestore(user.uid, idToken, fetchImpl);
    return res.json({ uid: user.uid, ...status });
  });

  app.post("/api/membership/activate", async (req, res) => {
    const authHeader = String(req.headers.authorization || "");
    const idToken = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : null;
    const user = await verifyFirebaseIdToken(idToken, fetchImpl);
    if (!user) {
      return res.status(401).json({ error: "UNAUTHORIZED", message: "Inicia sesión para activar AnimeVerse Plus." });
    }
    try {
      const updated = await setMembershipInFirestore(
        user.uid,
        idToken,
        true,
        req.body?.paymentLabel || "Activación Web Plus ($2.000 ARS/mes)",
        fetchImpl
      );
      return res.json({ ok: true, ...updated });
    } catch (err) {
      return res.status(500).json({ error: "MEMBERSHIP_UPDATE_FAILED", message: err.message });
    }
  });

  app.post("/api/membership/cancel", async (req, res) => {
    const authHeader = String(req.headers.authorization || "");
    const idToken = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : null;
    const user = await verifyFirebaseIdToken(idToken, fetchImpl);
    if (!user) {
      return res.status(401).json({ error: "UNAUTHORIZED", message: "Inicia sesión para gestionar tu membresía." });
    }
    try {
      const updated = await setMembershipInFirestore(user.uid, idToken, false, "Plan Gratuito", fetchImpl);
      return res.json({ ok: true, ...updated });
    } catch (err) {
      return res.status(500).json({ error: "MEMBERSHIP_UPDATE_FAILED", message: err.message });
    }
  });

  // Unknown API route -> JSON 404
  app.use("/api/*", (_req, res) => {
    res.status(404).json({ error: "NOT_FOUND", message: "Endpoint no encontrado en AnimeVerse API." });
  });

  // Static assets with sensible caching
  app.use(
    express.static(PUBLIC_DIR, {
      extensions: ["html"],
      maxAge: "1h",
      setHeaders: (res, filePath) => {
        if (filePath.endsWith(".html")) {
          res.setHeader("Cache-Control", "no-cache");
        }
      }
    })
  );

  // Known SPA routes -> index.html; anything else -> custom 404.html with HTTP 404
  app.get("*", (req, res) => {
    if (isSpaRoute(req.path)) {
      return res.sendFile(path.join(PUBLIC_DIR, "index.html"));
    }
    const notFoundPath = path.join(PUBLIC_DIR, "404.html");
    if (fs.existsSync(notFoundPath)) {
      return res.status(404).sendFile(notFoundPath);
    }
    return res.status(404).send("404 — Página no encontrada en AnimeVerse");
  });

  return app;
}

const isMain = process.argv[1] && path.resolve(process.argv[1]) === path.resolve(__filename);
if (isMain) {
  const port = Number(process.env.PORT || 8080);
  const app = createApp();
  app.listen(port, () => {
    console.log(`AnimeVerse Web running on http://localhost:${port} (canonical: https://${CANONICAL_DOMAIN})`);
  });
}
