import assert from "node:assert/strict";
import fs from "node:fs";
import http from "node:http";
import path from "node:path";
import test from "node:test";
import { fileURLToPath } from "node:url";
import { createApp } from "../server.js";
import {
  FIREBASE_CONFIG,
  MSG_CONTENT_NOT_YET_AVAILABLE,
  MSG_EPISODE_UNAVAILABLE_IN_PLAYER,
  detectStreamFormat,
  isMembershipRecordValid,
  partitionSourcesByServer
} from "../lib/sourceEngine.js";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const PUBLIC_DIR = path.resolve(__dirname, "../public");

function listenEphemeral(app) {
  return new Promise((resolve) => {
    const server = http.createServer(app);
    server.listen(0, "127.0.0.1", () => {
      const addr = server.address();
      resolve({ server, baseUrl: `http://127.0.0.1:${addr.port}` });
    });
  });
}

function createMockFetch({ membershipActive = false, expiresAt = null } = {}) {
  return async (url) => {
    const u = String(url);
    if (u.includes("identitytoolkit.googleapis.com/v1/accounts:lookup")) {
      return new Response(
        JSON.stringify({
          users: [
            {
              localId: "user_test_123",
              email: "otaku@animeverse.com.ar",
              displayName: "Otaku Test",
              emailVerified: true
            }
          ]
        }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }

    if (u.includes("/membership/plus")) {
      return new Response(
        JSON.stringify({
          fields: {
            active: { booleanValue: membershipActive },
            planId: { stringValue: membershipActive ? "plus_ars_2000" : "free" },
            planName: { stringValue: membershipActive ? "AnimeVerse Plus" : "Plan Gratuito" },
            priceArs: { integerValue: membershipActive ? "2000" : "0" },
            currency: { stringValue: "ARS" },
            paymentLabel: { stringValue: "Test" },
            ...(expiresAt ? { expiresAt: { timestampValue: expiresAt } } : {})
          }
        }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }

    if (u.includes("archive.org/advancedsearch.php")) {
      return new Response(JSON.stringify({ response: { docs: [] } }), {
        status: 200,
        headers: { "Content-Type": "application/json" }
      });
    }

    // Firestore empty episode/auto/omega doc fallback
    return new Response("{}", { status: 404 });
  };
}

test("GET /api/health exposes shared Firebase databaseId and domain", async () => {
  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(`${baseUrl}/api/health`);
    assert.equal(resp.status, 200);
    const data = await resp.json();
    assert.equal(data.ok, true);
    assert.equal(data.domain, "animeverse.com.ar");
    assert.equal(data.databaseId, FIREBASE_CONFIG.databaseId);
    assert.equal(data.projectId, FIREBASE_CONFIG.projectId);
  } finally {
    server.close();
  }
});

test("Host www.animeverse.com.ar redirects 301 to canonical https://animeverse.com.ar", async () => {
  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const targetUrl = new URL(`${baseUrl}/catalogo?q=dragon`);
    const res = await new Promise((resolve, reject) => {
      const req = http.request(
        {
          hostname: targetUrl.hostname,
          port: targetUrl.port,
          path: targetUrl.pathname + targetUrl.search,
          method: "GET",
          headers: { Host: "www.animeverse.com.ar" }
        },
        resolve
      );
      req.on("error", reject);
      req.end();
    });
    assert.equal(res.statusCode, 301);
    assert.equal(res.headers.location, "https://animeverse.com.ar/catalogo?q=dragon");
    res.resume();
  } finally {
    server.close();
  }
});

test("Unmatched routes return HTTP 404 with custom AnimeVerse 404 page", async () => {
  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(`${baseUrl}/ruta-inexistente-xyz`);
    assert.equal(resp.status, 404);
    const html = await resp.text();
    assert.match(html, /404/);
    assert.match(html, /ANIMEVERSE/i);
  } finally {
    server.close();
  }
});

test("OMEGA server rejects non-members with 403 MEMBERSHIP_REQUIRED", async () => {
  const app = createApp({
    fetchImpl: createMockFetch({ membershipActive: false }),
    verifyHealth: false
  });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(
      `${baseUrl}/api/sources/resolve?animeId=open_sintel&season=1&episode=1&server=omega`,
      { headers: { Authorization: "Bearer fake-token" } }
    );
    assert.equal(resp.status, 403);
    const data = await resp.json();
    assert.equal(data.error, "MEMBERSHIP_REQUIRED");
    assert.equal(data.omegaLocked, true);
    assert.deepEqual(data.omega, []);
  } finally {
    server.close();
  }
});

test("Expired membership cannot unlock OMEGA server", async () => {
  const pastIso = new Date(Date.now() - 60_000).toISOString();
  assert.equal(isMembershipRecordValid({ active: true, expiresAt: pastIso }), false);

  const app = createApp({
    fetchImpl: createMockFetch({ membershipActive: true, expiresAt: pastIso }),
    verifyHealth: false
  });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(
      `${baseUrl}/api/sources/resolve?animeId=open_sintel&season=1&episode=1&server=omega`,
      { headers: { Authorization: "Bearer fake-token" } }
    );
    assert.equal(resp.status, 403);
    const data = await resp.json();
    assert.equal(data.omegaLocked, true);
  } finally {
    server.close();
  }
});

test("Active Plus member unlocks OMEGA sorted by highest quality and DARK alternates from ZEUS", async () => {
  const futureIso = new Date(Date.now() + 86400_000).toISOString();
  const app = createApp({
    fetchImpl: createMockFetch({ membershipActive: true, expiresAt: futureIso }),
    verifyHealth: false
  });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(
      `${baseUrl}/api/sources/resolve?animeId=open_sintel&season=1&episode=1&server=omega`,
      { headers: { Authorization: "Bearer valid-member-token" } }
    );
    assert.equal(resp.status, 200);
    const data = await resp.json();
    assert.equal(data.membershipActive, true);
    assert.equal(data.omegaLocked, false);
    assert.ok(data.zeus.length > 0);
    assert.ok(data.dark.length > 0);
    assert.ok(data.omega.length > 0);
    assert.notEqual(data.dark[0], data.zeus[0]);
    assert.ok(data.omega[0].includes("x36xhzz.m3u8"));
    assert.equal(data.sourceMetadata?.zeus?.status, "working");
    assert.ok(data.subtitleUrls && data.subtitleUrls["Español"]);
  } finally {
    server.close();
  }
});

test("DASH (.mpd), HLS (.m3u8), MP4 and WebM formats resolve and report metadata properly", async () => {
  assert.equal(detectStreamFormat("https://example.com/stream.mpd?token=1"), "dash");
  assert.equal(detectStreamFormat("https://example.com/master.m3u8"), "hls");
  assert.equal(detectStreamFormat("https://example.com/video.mp4"), "mp4");
  assert.equal(detectStreamFormat("https://example.com/video.webm"), "webm");

  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(
      `${baseUrl}/api/sources/resolve?animeId=open_tears_of_steel&season=1&episode=3&server=zeus`
    );
    assert.equal(resp.status, 200);
    const data = await resp.json();
    assert.equal(data.available, true);
    assert.ok(data.zeus[0].includes(".mpd"));
    assert.equal(data.sourceMetadata?.zeus?.format, "dash");
    assert.ok(Array.isArray(data.sourceMetadata?.zeus?.availableQualities));
  } finally {
    server.close();
  }
});

test("Subtitles endpoint serves valid WebVTT cues", async () => {
  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(`${baseUrl}/api/subtitles/sample/open_sintel_s1_e1.vtt?lang=es`);
    assert.equal(resp.status, 200);
    assert.match(resp.headers.get("content-type") || "", /text\/vtt/i);
    const vtt = await resp.text();
    assert.ok(vtt.startsWith("WEBVTT"));
    assert.match(vtt, /00:00:01\.000 --> 00:00:06\.000/);
  } finally {
    server.close();
  }
});

test("Unavailable content without legal sources returns exact in-player unavailable message", async () => {
  assert.equal(
    MSG_EPISODE_UNAVAILABLE_IN_PLAYER,
    "Este episodio todavía no está disponible en nuestro reproductor"
  );
  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(
      `${baseUrl}/api/sources/resolve?animeId=unknown_anime_999&season=1&episode=1&title=NoExisteNada999&server=zeus`
    );
    assert.equal(resp.status, 200);
    const data = await resp.json();
    assert.equal(data.available, false);
    assert.equal(data.message, MSG_CONTENT_NOT_YET_AVAILABLE);
  } finally {
    server.close();
  }
});

test("partitionSourcesByServer strips external non-embeddable hosts", () => {
  const result = partitionSourcesByServer({
    standardUrls: [
      "https://www.crunchyroll.com/watch/123",
      "https://www.netflix.com/watch/456",
      "https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4",
      "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    ],
    omegaUrls: [],
    includeOmega: true
  });
  assert.equal(result.zeus.length, 2);
  assert.ok(!result.zeus.some((u) => u.includes("crunchyroll.com") || u.includes("netflix.com")));
  assert.notEqual(result.dark[0], result.zeus[0]);
});

test("Web SPA has zero external redirect buttons and implements custom HUD, DASH, responsive CSS and continuity sync", () => {
  const html = fs.readFileSync(path.join(PUBLIC_DIR, "index.html"), "utf8");
  const css = fs.readFileSync(path.join(PUBLIC_DIR, "styles.css"), "utf8");
  const js = fs.readFileSync(path.join(PUBLIC_DIR, "app.js"), "utf8");

  assert.match(html, /dashjs/);
  assert.match(css, /@media \(max-width:\s*680px\)/);
  assert.match(css, /\.player-overlay/);
  assert.match(css, /\.pseudo-fullscreen/);
  assert.match(js, /mountedRouteKey/);
  assert.match(js, /loadGeneration/);
  assert.match(js, /fullscreenBtn/);
  assert.match(js, /speedMenuBtn/);
  assert.match(js, /diagnosticsToggleBtn/);
  assert.match(js, /preferences.*playback|"playback"/);
  assert.match(js, /Recomendaciones relacionadas/);
  assert.match(js, /Ver Anime/);
  assert.match(js, /Descargar APK/);

  assert.doesNotMatch(js, /<video[^>]+crossorigin=/i);
  assert.doesNotMatch(js, /Ir a Crunchyroll|Ver en Netflix|Abrir en otra plataforma|Dónde ver legalmente/);
  assert.doesNotMatch(js, /target=["']_blank["']/);
});

test("APK download routes and public config work cleanly", async () => {
  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const cfgResp = await fetch(`${baseUrl}/api/config/public`);
    assert.equal(cfgResp.status, 200);
    const cfg = await cfgResp.json();
    assert.equal(typeof cfg.apkAvailable, "boolean");

    const pageResp = await fetch(`${baseUrl}/descargar-apk`);
    assert.equal(pageResp.status, 200);
    const html = await pageResp.text();
    assert.match(html, /ANIMEVERSE/i);

    const apkResp = await fetch(`${baseUrl}/api/download/apk`, { method: "HEAD" });
    assert.ok([200, 302, 404].includes(apkResp.status));
  } finally {
    server.close();
  }
});

test("Catalog categories filter Populares, Recientes, Clásicos, Películas, Temporadas and keep catalog-only items honest", async () => {
  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const featuredResp = await fetch(`${baseUrl}/api/catalog/featured`);
    assert.equal(featuredResp.status, 200);
    const featured = await featuredResp.json();
    assert.ok(Array.isArray(featured.categories));
    assert.ok(featured.categories.includes("Populares"));
    assert.ok(featured.categories.includes("Temporadas"));

    const classicResp = await fetch(`${baseUrl}/api/catalog/search?category=${encodeURIComponent("Clásicos")}`);
    assert.equal(classicResp.status, 200);
    const classics = await classicResp.json();
    assert.ok(classics.items.length > 0);
    assert.ok(classics.items.every((item) => item.year <= 2010));

    const dragonBall = classics.items.find((item) => item.id === "mal_813");
    assert.ok(dragonBall, "Dragon Ball Z should appear in Clásicos");
    assert.equal(dragonBall.hasPlayableSource, false);

    const seasonsResp = await fetch(`${baseUrl}/api/catalog/search?category=${encodeURIComponent("Temporadas")}`);
    assert.equal(seasonsResp.status, 200);
    const seasonsData = await seasonsResp.json();
    assert.ok(seasonsData.items.length > 0);
    assert.ok(seasonsData.items.every((item) => (item.seasonsCount || 1) > 1));
  } finally {
    server.close();
  }
});

test("Health probe keeps open-license streams on transient timeout and drops HTTP 404 dead links", async () => {
  const mockProbeFetch = async (url, opts) => {
    const u = String(url);
    if (u.includes("sintel-2048-stereo_512kb.mp4")) {
      return new Response("Not found", { status: 404 });
    }
    if (u.includes("test-streams.mux.dev") || u.includes("sintel_trailer-720p.mp4")) {
      throw new Error("Simulated transient timeout");
    }
    if (u.includes("archive.org/advancedsearch.php")) {
      return new Response(JSON.stringify({ response: { docs: [] } }), {
        status: 200,
        headers: { "Content-Type": "application/json" }
      });
    }
    return new Response("", { status: 200 });
  };
  const app = createApp({ fetchImpl: mockProbeFetch, verifyHealth: true });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(`${baseUrl}/api/sources/resolve?animeId=open_sintel&season=1&episode=1&server=zeus&refresh=1`);
    assert.equal(resp.status, 200);
    const data = await resp.json();
    assert.equal(data.available, true);
    assert.ok(!data.zeus.some((u) => u.includes("sintel-2048-stereo_512kb.mp4")), "404 dead URL must be dropped");
    assert.ok(data.zeus.length > 0, "Transient timeouts should not wipe valid open-license streams");
  } finally {
    server.close();
  }
});

test("OPEN_CATALOG avoids non-CORS Apple/Theo HLS manifests for Web compatibility", async () => {
  const { OPEN_CATALOG } = await import("../lib/sourceEngine.js");
  for (const anime of OPEN_CATALOG) {
    for (const ep of anime.episodes || []) {
      assert.ok((ep.urls || []).length > 0, `${ep.id} must have at least one URL`);
      for (const u of ep.urls) {
        assert.ok(
          !u.includes("devstreaming-cdn.apple.com") &&
            !u.includes("cdn.theoplayer.com") &&
            !u.includes("media.w3.org"),
          `Incompatible or 403/non-CORS URL found in Web OPEN_CATALOG (${ep.id}): ${u}`
        );
      }
    }
  }
});

test("resolveSmartSources includes user customSources and custom subtitles from Firestore", async () => {
  const customFetch = async (url) => {
    const u = String(url);
    if (u.includes("identitytoolkit.googleapis.com/v1/accounts:lookup")) {
      return new Response(
        JSON.stringify({
          users: [{ localId: "user_custom_1", email: "user@animeverse.com.ar", displayName: "Otaku", emailVerified: true }]
        }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }
    if (u.includes("/users/user_custom_1/customSources")) {
      return new Response(
        JSON.stringify({
          documents: [
            {
              fields: {
                animeId: { stringValue: "mal_813" },
                seasonNumber: { integerValue: "1" },
                episodeNumber: { integerValue: "1" },
                videoUrl: { stringValue: "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8" },
                subtitleUrl: { stringValue: "https://example.com/subs/dbz_es.vtt" },
                audioLanguage: { stringValue: "Español" }
              }
            }
          ]
        }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }
    if (u.includes("archive.org/advancedsearch.php")) {
      return new Response(JSON.stringify({ response: { docs: [] } }), { status: 200 });
    }
    return new Response("{}", { status: 404 });
  };

  const app = createApp({ fetchImpl: customFetch, verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const resp = await fetch(`${baseUrl}/api/sources/resolve?animeId=mal_813&season=1&episode=1&server=zeus`, {
      headers: { Authorization: "Bearer valid-token" }
    });
    assert.equal(resp.status, 200);
    const data = await resp.json();
    assert.equal(data.available, true);
    assert.ok(data.zeus.includes("https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"));
    assert.equal(data.subtitleUrls?.Español, "https://example.com/subs/dbz_es.vtt");
  } finally {
    server.close();
  }
});

test("GET /api/admin/diagnostics enforces RBAC (401/403) and returns redacted diagnostics for admin", async () => {
  const diagFetch = async (url) => {
    const u = String(url);
    if (u.includes("identitytoolkit.googleapis.com/v1/accounts:lookup")) {
      return new Response(
        JSON.stringify({
          users: [{ localId: "user_1", email: "viewer@example.com", displayName: "Viewer", emailVerified: true }]
        }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }
    if (u.includes("/admins/user_1")) {
      return new Response(JSON.stringify({ error: { code: 404, status: "NOT_FOUND" } }), { status: 404 });
    }
    if (u.includes("/users/user_1") && !u.includes("/membership/")) {
      return new Response(
        JSON.stringify({ fields: { role: { stringValue: "user" } } }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }
    if (u.includes("api.jikan.moe")) {
      throw new Error("Jikan failed ?key=AIzaSySecretKey123456789012345678901&token=tok_abc");
    }
    return new Response("{}", { status: 200, headers: { "Content-Type": "application/json" } });
  };

  const app = createApp({ fetchImpl: diagFetch, verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const unauth = await fetch(`${baseUrl}/api/admin/diagnostics`);
    assert.equal(unauth.status, 401);

    const nonAdmin = await fetch(`${baseUrl}/api/admin/diagnostics`, {
      headers: { Authorization: "Bearer non-admin-token" }
    });
    assert.equal(nonAdmin.status, 403);
  } finally {
    server.close();
  }

  const adminFetch = async (url) => {
    const u = String(url);
    if (u.includes("identitytoolkit.googleapis.com/v1/accounts:lookup")) {
      return new Response(
        JSON.stringify({
          users: [{ localId: "admin_uid", email: "aybaragustin510@gmail.com", displayName: "Admin", emailVerified: true }]
        }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }
    if (u.includes("/users/admin_uid")) {
      return new Response(
        JSON.stringify({ fields: { role: { stringValue: "admin" } } }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }
    if (u.includes("api.jikan.moe")) {
      throw new Error("Bearer secretJwtToken.part2.part3 ?key=AIzaSySecretKey123456789012345678901");
    }
    if (u.includes("graphql.anilist.co")) {
      return new Response(JSON.stringify({ data: { Page: { media: [] } } }), { status: 200 });
    }
    return new Response(JSON.stringify({ response: { docs: [] } }), { status: 200 });
  };

  const adminApp = createApp({ fetchImpl: adminFetch, verifyHealth: false });
  const srv2 = await listenEphemeral(adminApp);
  try {
    // Trigger an error containing secrets to verify ring buffer redaction
    await fetch(`${srv2.baseUrl}/api/catalog/featured`);
    const resp = await fetch(`${srv2.baseUrl}/api/admin/diagnostics`, {
      headers: { Authorization: "Bearer admin-token" }
    });
    assert.equal(resp.status, 200);
    const data = await resp.json();
    assert.ok(data.checkedAt);
    assert.equal(data.servers.zeus.server, "ZEUS");
    assert.equal(data.servers.dark.server, "DARK");
    assert.equal(data.servers.omega.server, "OMEGA");
    assert.equal(data.servers.omega.membershipEnforced, true);
    assert.ok(data.database);
    assert.ok(Array.isArray(data.apis) && data.apis.length >= 4);
    assert.ok(data.playerCapabilities.formats.includes("MPEG-DASH (.mpd)"));
    const serialized = JSON.stringify(data.recentErrors || []);
    assert.ok(!serialized.includes("secretJwtToken"));
    assert.ok(!serialized.includes("AIzaSySecretKey"));
  } finally {
    srv2.server.close();
  }
});

test("SSRF blocklist rejects private/loopback/IPv6 hosts in /api/subtitles/fetch and validates /api/sources/resolve params", async () => {
  const app = createApp({ fetchImpl: createMockFetch(), verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    for (const badUrl of [
      "http://172.16.0.1/sub.vtt",
      "http://[::1]/sub.vtt",
      "http://0.0.0.0/sub.vtt",
      "http://metadata.google.internal/computeMetadata/v1/"
    ]) {
      const resp = await fetch(`${baseUrl}/api/subtitles/fetch?url=${encodeURIComponent(badUrl)}`);
      assert.equal(resp.status, 403, `Expected 403 for SSRF URL ${badUrl}`);
    }

    const badSeason = await fetch(`${baseUrl}/api/sources/resolve?animeId=open_sintel&season=0&episode=1`);
    assert.equal(badSeason.status, 400);

    const badEp = await fetch(`${baseUrl}/api/sources/resolve?animeId=open_sintel&season=1&episode=-5`);
    assert.equal(badEp.status, 400);
  } finally {
    server.close();
  }
});

test("Catalog featured & search support pagination and AniList/TVMaze fallback when Jikan fails", async () => {
  const multiApiFetch = async (url) => {
    const u = String(url);
    if (u.includes("api.jikan.moe")) {
      throw new Error("Simulated Jikan outage");
    }
    if (u.includes("graphql.anilist.co")) {
      return new Response(
        JSON.stringify({
          data: {
            Page: {
              media: [
                {
                  id: 9901,
                  idMal: 52991,
                  title: { english: "Frieren: Beyond Journey's End", romaji: "Sousou no Frieren" },
                  description: "Aventura fantástica.",
                  coverImage: { extraLarge: "https://example.com/frieren.jpg" },
                  genres: ["Adventure", "Fantasy"],
                  seasonYear: 2023,
                  status: "FINISHED",
                  episodes: 28,
                  averageScore: 91,
                  popularity: 300000,
                  format: "TV"
                }
              ]
            }
          }
        }),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }
    if (u.includes("api.tvmaze.com")) {
      return new Response(
        JSON.stringify([
          {
            score: 1.0,
            show: {
              id: 83,
              name: "The Simpsons",
              type: "Animation",
              genres: ["Comedy"],
              status: "Running",
              premiered: "1989-12-17",
              rating: { average: 8.7 },
              image: { original: "https://example.com/simpsons.jpg" },
              summary: "Familia animada."
            }
          }
        ]),
        { status: 200, headers: { "Content-Type": "application/json" } }
      );
    }
    return new Response("{}", { status: 404 });
  };

  const app = createApp({ fetchImpl: multiApiFetch, verifyHealth: false });
  const { server, baseUrl } = await listenEphemeral(app);
  try {
    const p1 = await fetch(`${baseUrl}/api/catalog/featured?page=1&limit=5`);
    assert.equal(p1.status, 200);
    const d1 = await p1.json();
    assert.equal(d1.items.length, 5);
    assert.equal(d1.page, 1);
    assert.equal(d1.limit, 5);
    assert.equal(d1.hasMore, true);
    assert.ok(d1.total > 5);

    const searchResp = await fetch(`${baseUrl}/api/catalog/search?q=Simpsons&page=1&limit=10`);
    assert.equal(searchResp.status, 200);
    const searchData = await searchResp.json();
    assert.ok(searchData.items.some((x) => x.title.includes("Simpsons")));
  } finally {
    server.close();
  }
});


