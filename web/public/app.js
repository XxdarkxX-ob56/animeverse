import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import {
  GoogleAuthProvider,
  createUserWithEmailAndPassword,
  getAuth,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  signInWithPopup,
  signOut
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import {
  Timestamp,
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  initializeFirestore,
  onSnapshot,
  orderBy,
  query,
  serverTimestamp,
  setDoc,
  updateDoc
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";

const BOOTSTRAP_ADMIN_EMAIL = "aybaragustin510@gmail.com";
const GENRES = [
  "Todos", "Acción", "Aventura", "Comedia", "Fantasía",
  "Artes marciales", "Ciencia ficción", "Sobrenatural", "Isekai", "Terror", "Magia"
];
const CATEGORIES = [
  "Todo",
  "Populares",
  "Recientes",
  "Clásicos",
  "Películas",
  "Temporadas",
  "Series",
  "OVAs",
  "Especiales"
];

const MSG_EPISODE_UNAVAILABLE_IN_PLAYER =
  "Este episodio todavía no está disponible en nuestro reproductor";

const CLIENT_FALLBACK_CATALOG = [
  {
    id: "open_sintel",
    title: "Sintel — Crónicas del Dragón",
    synopsis: "Serie de fantasía oscura y artes marciales bajo licencia abierta Creative Commons.",
    coverUrl: "https://durian.blender.org/wp-content/uploads/2010/09/sintel_poster.jpg",
    bannerUrl: "https://durian.blender.org/wp-content/uploads/2010/06/05.8b_comp_000272.jpg",
    genres: ["Acción", "Aventura", "Fantasía", "Artes marciales"],
    year: 2024,
    status: "Finalizado",
    seasonsCount: 2,
    episodesCount: 4,
    rating: 9.0,
    popularityRank: 1,
    mediaCategory: "Series",
    languages: ["Español Latino", "Español Castellano", "Japonés", "Inglés"],
    hasPlayableSource: true,
    featured: true,
    premiere: true
  },
  {
    id: "open_hls_showcase",
    title: "Cosmos HLS: Portal Multi-Audio",
    synopsis: "Transmisión adaptativa HLS multi-idioma y cambio de resolución en vivo (1080p/720p/480p).",
    coverUrl: "https://archive.org/services/img/Sintel",
    bannerUrl: "https://durian.blender.org/wp-content/uploads/2010/06/05.8b_comp_000272.jpg",
    genres: ["Magia", "Fantasía", "Isekai", "Reencarnación"],
    year: 2025,
    status: "En emisión",
    seasonsCount: 1,
    episodesCount: 3,
    rating: 9.1,
    popularityRank: 5,
    mediaCategory: "Series",
    languages: ["Inglés", "Español Latino", "Japonés"],
    hasPlayableSource: true,
    featured: true,
    premiere: true
  },
  {
    id: "open_tears_of_steel",
    title: "Tears of Steel: Neo-Ámsterdam",
    synopsis: "Acción ciberpunk y ciencia ficción con licencia abierta CC-BY en una metrópoli futurista.",
    coverUrl: "https://archive.org/services/img/Tears-of-Steel",
    bannerUrl: "https://archive.org/services/img/Tears-of-Steel",
    genres: ["Ciencia ficción", "Acción", "Sobrenatural"],
    year: 2024,
    status: "En emisión",
    seasonsCount: 1,
    episodesCount: 3,
    rating: 8.6,
    popularityRank: 3,
    mediaCategory: "Series",
    languages: ["Español Latino", "Inglés", "Japonés"],
    hasPlayableSource: true,
    featured: true,
    premiere: true
  },
  {
    id: "open_namakura_gatana",
    title: "Namakura Gatana (Anime Clásico 1917)",
    synopsis: "Clásico histórico del anime japonés en dominio público creado por Jun'ichi Kōuchi en 1917.",
    coverUrl: "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1d/Namakura_Gatana_with_music.webm/960px-Namakura_Gatana_with_music.webm.jpg",
    bannerUrl: "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1d/Namakura_Gatana_with_music.webm/960px-Namakura_Gatana_with_music.webm.jpg",
    genres: ["Comedia", "Artes marciales", "Acción"],
    year: 1917,
    status: "Finalizado",
    seasonsCount: 1,
    episodesCount: 2,
    rating: 8.7,
    popularityRank: 2,
    mediaCategory: "Películas",
    languages: ["Japonés", "Español Latino"],
    hasPlayableSource: true
  },
  {
    id: "open_escape_horizons",
    title: "Horizontes de Neón: Especiales",
    synopsis: "Antología de cortos de acción, romance y velocidad en mundos paralelos.",
    coverUrl: "https://media.w3.org/2010/05/sintel/poster.png",
    bannerUrl: "https://durian.blender.org/wp-content/uploads/2010/06/05.8b_comp_000272.jpg",
    genres: ["Romance", "Acción", "Aventura"],
    year: 2025,
    status: "En emisión",
    seasonsCount: 1,
    episodesCount: 4,
    rating: 8.5,
    popularityRank: 7,
    mediaCategory: "Especiales",
    languages: ["Español Latino", "Japonés"],
    hasPlayableSource: true,
    premiere: true
  },
  {
    id: "mal_813",
    title: "Dragon Ball Z",
    synopsis: "Goku descubre su origen saiyajin y defiende la Tierra junto a Gohan, Vegeta y Piccolo.",
    coverUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx813-ZhnFNOeCU5dQ.png",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/1277/142022.jpg",
    genres: ["Acción", "Artes marciales", "Aventura", "Fantasía"],
    year: 1989,
    status: "Finalizado",
    seasonsCount: 9,
    episodesCount: 291,
    rating: 8.2,
    popularityRank: 8,
    mediaCategory: "Series",
    franchiseTag: "Dragon Ball",
    languages: ["Español Latino", "Japonés"],
    hasPlayableSource: false
  },
  {
    id: "open_elephants_dream",
    title: "Elephants Dream: Máquina Onírica",
    synopsis: "Obra surrealista de ciencia ficción y terror psicológico bajo licencia abierta CC-BY.",
    coverUrl: "https://archive.org/services/img/ElephantsDream",
    bannerUrl: "https://archive.org/services/img/ElephantsDream",
    genres: ["Ciencia ficción", "Terror", "Sobrenatural", "Isekai"],
    year: 2023,
    status: "Finalizado",
    seasonsCount: 1,
    episodesCount: 2,
    rating: 8.4,
    popularityRank: 4,
    mediaCategory: "Películas",
    languages: ["Español Latino", "Inglés", "Japonés"],
    hasPlayableSource: true
  },
  {
    id: "open_big_buck_bunny",
    title: "El Guardián del Bosque",
    synopsis: "Aventura y comedia animada bajo licencia Creative Commons.",
    coverUrl: "https://peach.blender.org/wp-content/uploads/title_anouncement.jpg",
    bannerUrl: "https://peach.blender.org/wp-content/uploads/title_anouncement.jpg",
    genres: ["Comedia", "Aventura", "Fantasía"],
    year: 2022,
    status: "Finalizado",
    seasonsCount: 1,
    episodesCount: 2,
    rating: 8.3,
    popularityRank: 6,
    mediaCategory: "Películas",
    languages: ["Español Latino", "Inglés"],
    hasPlayableSource: true
  },
  {
    id: "mal_223",
    title: "Dragon Ball",
    synopsis: "El joven Goku acompaña a Bulma en la búsqueda de las siete Esferas del Dragón mientras entrena artes marciales.",
    coverUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx223-scE5uJfXqqj8.png",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/1887/92364.jpg",
    genres: ["Acción", "Aventura", "Comedia", "Fantasía", "Artes marciales"],
    year: 1986,
    status: "Finalizado",
    seasonsCount: 5,
    episodesCount: 153,
    rating: 8.0,
    popularityRank: 9,
    mediaCategory: "Series",
    franchiseTag: "Dragon Ball",
    languages: ["Español Latino", "Japonés"],
    hasPlayableSource: false
  },
  {
    id: "mal_30694",
    title: "Dragon Ball Super",
    synopsis: "Tras derrotar a Majin Buu, Goku descubre nuevos universos, dioses de la destrucción y transformaciones legendarias.",
    coverUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx21175-1W9n8kS0oY5v.jpg",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/7/74606.jpg",
    genres: ["Acción", "Aventura", "Comedia", "Artes marciales"],
    year: 2015,
    status: "Finalizado",
    seasonsCount: 5,
    episodesCount: 131,
    rating: 7.4,
    popularityRank: 10,
    mediaCategory: "Series",
    franchiseTag: "Dragon Ball",
    languages: ["Español Latino", "Japonés"],
    hasPlayableSource: false,
    premiere: true
  },
  {
    id: "mal_21",
    title: "One Piece",
    synopsis: "Monkey D. Luffy zarpa junto a los Sombrero de Paja para encontrar el tesoro legendario One Piece y convertirse en el Rey de los Piratas.",
    coverUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx21-YCDoj1EkAxFn.jpg",
    bannerUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx21-YCDoj1EkAxFn.jpg",
    genres: ["Acción", "Aventura", "Comedia", "Fantasía"],
    year: 1999,
    status: "En emisión",
    seasonsCount: 21,
    episodesCount: 1120,
    rating: 8.7,
    popularityRank: 11,
    mediaCategory: "Series",
    languages: ["Español Latino", "Japonés"],
    hasPlayableSource: false,
    premiere: true
  },
  {
    id: "mal_52991",
    title: "Sousou no Frieren",
    synopsis: "La maga elfa Frieren emprende un nuevo viaje para comprender a los humanos tras la despedida de su antiguo grupo de héroes.",
    coverUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx154587-n1fmj33dG87k.jpg",
    bannerUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx154587-n1fmj33dG87k.jpg",
    genres: ["Aventura", "Fantasía", "Drama"],
    year: 2023,
    status: "Finalizado",
    seasonsCount: 1,
    episodesCount: 28,
    rating: 9.3,
    popularityRank: 12,
    mediaCategory: "Series",
    languages: ["Español Latino", "Japonés"],
    hasPlayableSource: false,
    premiere: true
  },
  {
    id: "tvmaze_83",
    title: "Los Simpson (Todas las Temporadas)",
    synopsis: "Sátira animada de la familia Simpson en Springfield a lo largo de más de 35 temporadas.",
    coverUrl: "https://static.tvmaze.com/uploads/images/original_untouched/483/1208293.jpg",
    bannerUrl: "https://static.tvmaze.com/uploads/images/original_untouched/483/1208293.jpg",
    genres: ["Comedia", "Aventura"],
    year: 1989,
    status: "En emisión",
    seasonsCount: 36,
    episodesCount: 780,
    rating: 8.7,
    popularityRank: 13,
    mediaCategory: "Series",
    franchiseTag: "Los Simpson",
    languages: ["Español Latino", "Inglés"],
    hasPlayableSource: false,
    premiere: true
  }
];

const state = {
  app: null,
  auth: null,
  db: null,
  user: null,
  idToken: null,
  apkAvailable: false,
  isAdmin: false,
  activeProfileId: "principal",
  profiles: [],
  favorites: new Map(),
  customLists: [],
  customSources: [],
  watchHistory: new Map(),
  membership: { active: false, planId: "free", planName: "Plan Gratuito", priceArs: 0, expiresAt: null },
  customization: {
    themeKey: "cyber_violet",
    backgroundStyle: "void",
    cardShapeStyle: "rounded",
    gridColumnsMode: "auto",
    neonGlowEnabled: true,
    seekIncrementSeconds: 10,
    customBadge: "STREAMING NEXUS",
    showWeeklyPick: true,
    showGenresStrip: true
  },
  featuredCatalog: [...CLIENT_FALLBACK_CATALOG],
  remoteAnimes: [],
  remoteEpisodesByAnime: new Map(),
  searchResults: null,
  searchQuery: "",
  selectedGenre: "Todos",
  selectedCategory: "Todo",
  sortBy: "popular",
  catalogPageSize: 24,
  adminDiagnostics: { loading: false, error: null, data: null },
  route: window.location.pathname || "/",
  player: {
    mountedRouteKey: null,
    animeId: null,
    seasonNumber: 1,
    episodeNumber: 1,
    selectedServer: "zeus",
    status: "idle",
    statusMessage: "Listo para reproducir",
    sources: null,
    activeUrlIndex: 0,
    retryAttemptOnUrl: 0,
    loadGeneration: 0,
    initialLoadTimer: null,
    pendingSeekSeconds: 0,
    hlsInstance: null,
    dashInstance: null,
    saveTimer: null,
    stallTimer: null,
    hudTimer: null,
    openMenu: null,
    isBuffering: false,
    playbackSpeed: 1,
    preferredAudio: "Español Latino",
    subtitlesOn: true,
    preferredQuality: "Auto",
    qualityOptions: [{ label: "Auto", index: -1 }],
    audioTracks: [],
    activeFormat: "Stream",
    diagnostics: [],
    stallRetryCount: 0,
    lastObservedTime: -1,
    stalledMs: 0,
    playbackPrefsSynced: false
  },
  unsubs: []
};

// --- DOM Utilities ---
const $ = (sel, root = document) => root.querySelector(sel);
const $$ = (sel, root = document) => Array.from(root.querySelectorAll(sel));

function esc(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function showToast(msg) {
  const el = $("#toast");
  if (!el) return;
  el.textContent = msg;
  el.classList.remove("hidden");
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => el.classList.add("hidden"), 3400);
}

function openModal(id) {
  const modal = document.getElementById(id);
  if (modal) modal.classList.remove("hidden");
}

function closeModal(id) {
  const modal = document.getElementById(id);
  if (modal) modal.classList.add("hidden");
}

function serverPrefKey(uid) {
  return `animeverse_selected_server_${uid || "anon"}`;
}

function readRememberedServer(uid) {
  try {
    const val = localStorage.getItem(serverPrefKey(uid));
    if (val === "zeus" || val === "dark" || val === "omega") return val;
  } catch {
    // ignore storage errors
  }
  return "zeus";
}

function saveRememberedServer(uid, server) {
  try {
    localStorage.setItem(serverPrefKey(uid), server);
  } catch {
    // ignore
  }
}

function formatSeconds(sec) {
  const total = Math.max(0, Math.floor(sec || 0));
  const h = Math.floor(total / 3600);
  const m = Math.floor((total % 3600) / 60);
  const s = total % 60;
  if (h > 0) return `${h}:${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
  return `${m}:${String(s).padStart(2, "0")}`;
}

function applyThemeCustomization() {
  const c = state.customization;
  const body = document.body;
  body.className = `theme-${c.themeKey || "cyber_violet"} bg-${c.backgroundStyle || "void"}`;
  const badge = $("#brandBadge");
  if (badge) {
    badge.textContent = state.membership.active && c.customBadge ? c.customBadge : "STREAMING NEXUS";
  }
}

function normalizeStatusLabel(status) {
  const s = String(status || "").trim();
  if (s === "Airing") return "En emisión";
  if (s === "Finished") return "Finalizado";
  if (s === "Upcoming") return "Próximamente";
  return s || "Disponible";
}

function getAllAnimesMerged() {
  const map = new Map();
  for (const a of state.featuredCatalog) map.set(a.id, a);
  for (const a of state.remoteAnimes) {
    if (!map.has(a.id)) map.set(a.id, a);
  }
  return Array.from(map.values());
}

function findAnimeById(animeId) {
  return getAllAnimesMerged().find((a) => a.id === animeId) || null;
}

async function ensureCloudEpisodesLoaded(animeId) {
  if (!state.db || !state.user || !animeId || state.remoteEpisodesByAnime.has(animeId)) return;
  try {
    const snap = await getDocs(collection(state.db, "animes", animeId, "episodes"));
    const eps = snap.docs
      .map((d) => {
        const data = d.data();
        const urls = [data.videoUrl, ...Object.values(data.audioUrls || {})].filter(Boolean);
        return {
          id: d.id,
          seasonNumber: Number(data.seasonNumber || 1),
          episodeNumber: Number(data.episodeNumber || 1),
          title: data.title || `Episodio ${data.episodeNumber || 1}`,
          synopsis: data.synopsis || "",
          durationSeconds: Number(data.durationSeconds || 1440),
          urls
        };
      })
      .sort((a, b) => a.seasonNumber - b.seasonNumber || a.episodeNumber - b.episodeNumber);
    state.remoteEpisodesByAnime.set(animeId, eps);
    if (window.location.pathname === `/anime/${animeId}`) {
      renderRoute();
    }
  } catch {
    // Non-fatal if anime doc only exists in external catalog
  }
}

function getEpisodesForAnime(anime) {
  if (!anime) return [];
  const cloudEps = state.remoteEpisodesByAnime.get(anime.id);
  let baseEps = [];
  if (Array.isArray(cloudEps) && cloudEps.length > 0) {
    baseEps = cloudEps.map((e) => ({ ...e, urls: [...(e.urls || [])] }));
  } else if (Array.isArray(anime.episodes) && anime.episodes.length > 0) {
    baseEps = anime.episodes.map((e) => ({ ...e, urls: [...(e.urls || [])] }));
  } else {
    const count = Math.min(Math.max(Number(anime.episodesCount || 12), 1), 36);
    const seasons = Math.max(Number(anime.seasonsCount || 1), 1);
    for (let i = 1; i <= count; i++) {
      const s = seasons > 1 ? Math.min(seasons, Math.ceil(i / Math.max(1, Math.ceil(count / seasons)))) : 1;
      baseEps.push({
        id: `${anime.id}_s${s}_e${i}`,
        seasonNumber: s,
        episodeNumber: i,
        title: `Episodio ${i}`,
        durationSeconds: 1440,
        urls: []
      });
    }
  }
  const matchingCustom = state.customSources.filter((cs) => cs.animeId === anime.id && cs.videoUrl);
  if (matchingCustom.length > 0) {
    for (const cs of matchingCustom) {
      const sNum = Number(cs.seasonNumber || 1);
      const eNum = Number(cs.episodeNumber || 1);
      const existing = baseEps.find((ep) => ep.seasonNumber === sNum && ep.episodeNumber === eNum);
      if (existing) {
        if (!existing.urls.includes(cs.videoUrl)) existing.urls.push(cs.videoUrl);
      } else {
        baseEps.push({
          id: `${anime.id}_s${sNum}_e${eNum}`,
          seasonNumber: sNum,
          episodeNumber: eNum,
          title: cs.title || `Episodio ${eNum}`,
          durationSeconds: 1440,
          urls: [cs.videoUrl]
        });
      }
    }
    baseEps.sort((a, b) => a.seasonNumber - b.seasonNumber || a.episodeNumber - b.episodeNumber);
  }
  return baseEps;
}

// --- Router ---
function navigate(path, { replace = false } = {}) {
  if (path !== state.route) {
    if (replace) window.history.replaceState({}, "", path);
    else window.history.pushState({}, "", path);
  }
  state.player.mountedRouteKey = null;
  cleanupPlayerMedia();
  state.route = window.location.pathname + window.location.search;
  updateNavActive();
  renderRoute();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function updateNavActive() {
  const path = window.location.pathname || "/";
  $$(".nav-item").forEach((el) => {
    const target = el.getAttribute("data-link");
    const active = target === "/" ? path === "/" : path.startsWith(target);
    el.classList.toggle("active", Boolean(active));
  });
}

function matchesCategory(anime, category = "Todo") {
  const cat = String(category || "Todo").trim();
  if (!cat || cat === "Todo") return true;
  if (cat === "Populares") {
    return (Number(anime.popularityRank || 999) <= 25) || Number(anime.rating || 0) >= 8.3 || Boolean(anime.featured);
  }
  if (cat === "Recientes") {
    return Number(anime.year || 0) >= 2023 || Boolean(anime.premiere) || anime.status === "En emisión";
  }
  if (cat === "Clásicos") {
    return Number(anime.year || 2025) <= 2010;
  }
  if (cat === "Temporadas") {
    return Number(anime.seasonsCount || 1) >= 2;
  }
  return anime.mediaCategory === cat;
}

// --- Firebase Bootstrap & Realtime Sync ---
async function initFirebase() {
  const resp = await fetch("/api/config/public");
  const data = await resp.json();
  const cfg = data.firebaseConfig;
  state.apkAvailable = Boolean(data.apkAvailable);

  state.app = initializeApp(cfg);
  state.auth = getAuth(state.app);
  state.db = initializeFirestore(state.app, {}, cfg.databaseId);

  onAuthStateChanged(state.auth, async (user) => {
    const prevUid = state.user?.uid || null;
    clearUserSubscriptions();
    state.user = user;
    state.idToken = user ? await user.getIdToken() : null;
    state.player.selectedServer = readRememberedServer(user?.uid);
    updateAuthHeader();

    if (user) {
      await ensureUserBootstrap(user);
      subscribeUserCollections(user);
      subscribeCatalogAndNotifications();
    } else {
      state.isAdmin = false;
      state.profiles = [];
      state.favorites.clear();
      state.customLists = [];
      state.customSources = [];
      state.watchHistory.clear();
      state.membership = { active: false, planId: "free", planName: "Plan Gratuito", priceArs: 0, expiresAt: null };
      if (state.player.selectedServer === "omega") state.player.selectedServer = "zeus";
      applyThemeCustomization();
    }
    const onPlayerRoute = window.location.pathname.startsWith("/ver/");
    if (!onPlayerRoute || prevUid !== (user?.uid || null)) {
      renderRoute();
    } else {
      updateServerButtonsUi();
    }
  });
}

function clearUserSubscriptions() {
  for (const unsub of state.unsubs) {
    try {
      unsub();
    } catch {
      // ignore
    }
  }
  state.unsubs = [];
}

async function ensureUserBootstrap(user) {
  try {
    const userRef = doc(state.db, "users", user.uid);
    const snap = await getDoc(userRef);
    const bootstrapAdmin =
      (user.email || "").toLowerCase() === BOOTSTRAP_ADMIN_EMAIL && user.emailVerified;
    if (!snap.exists()) {
      await setDoc(userRef, {
        userId: user.uid,
        displayName: user.displayName || "Otaku",
        email: user.email || "sin-email@animeverse.com.ar",
        photoUrl: user.photoURL || "",
        role: bootstrapAdmin ? "admin" : "user",
        activeProfileId: "principal",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
    }
    const profRef = doc(state.db, "users", user.uid, "profiles", "principal");
    const profSnap = await getDoc(profRef);
    if (!profSnap.exists()) {
      await setDoc(profRef, {
        name: (user.displayName || "Principal").slice(0, 30),
        avatarKey: "cyber_girl",
        maturityLevel: "teen",
        preferredAudio: "Español Latino",
        subtitlesOn: true,
        autoPlayNext: true,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
    }
  } catch (err) {
    console.warn("Bootstrap user doc notice:", err?.message);
  }
}

function subscribeUserCollections(user) {
  const uid = user.uid;

  // User account doc
  state.unsubs.push(
    onSnapshot(doc(state.db, "users", uid), (snap) => {
      if (snap.exists()) {
        const d = snap.data();
        state.activeProfileId = d.activeProfileId || "principal";
        const bootstrapAdmin =
          (user.email || "").toLowerCase() === BOOTSTRAP_ADMIN_EMAIL && user.emailVerified;
        state.isAdmin = bootstrapAdmin || d.role === "admin";
        subscribeProfileData(uid, state.activeProfileId);
        updateAuthHeader();
      }
    })
  );

  // Admin collection check
  state.unsubs.push(
    onSnapshot(
      doc(state.db, "admins", uid),
      (snap) => {
        if (snap.exists()) {
          state.isAdmin = true;
          updateAuthHeader();
        }
      },
      () => {}
    )
  );

  // Profiles list
  state.unsubs.push(
    onSnapshot(collection(state.db, "users", uid, "profiles"), (qs) => {
      state.profiles = qs.docs.map((d) => ({ id: d.id, ...d.data() }));
      updateAuthHeader();
      if (window.location.pathname === "/perfiles") renderRoute();
    })
  );

  // Membership subscription
  state.unsubs.push(
    onSnapshot(doc(state.db, "users", uid, "membership", "plus"), (snap) => {
      if (snap.exists()) {
        const d = snap.data();
        const expMs = d.expiresAt?.toMillis ? d.expiresAt.toMillis() : null;
        const valid = d.active === true && (!expMs || expMs > Date.now());
        state.membership = {
          active: valid,
          planId: d.planId || "free",
          planName: d.planName || "Plan Gratuito",
          priceArs: d.priceArs || 0,
          expiresAt: expMs
        };
      } else {
        state.membership = { active: false, planId: "free", planName: "Plan Gratuito", priceArs: 0, expiresAt: null };
      }
      if (!state.membership.active && state.player.selectedServer === "omega") {
        state.player.selectedServer = "zeus";
        saveRememberedServer(uid, "zeus");
      }
      applyThemeCustomization();
      updateAuthHeader();
      if (["/membresia", "/"].includes(window.location.pathname) || window.location.pathname.startsWith("/ver/")) {
        renderRoute();
      }
    })
  );

  // App Customization preferences
  state.unsubs.push(
    onSnapshot(doc(state.db, "users", uid, "preferences", "customization"), (snap) => {
      if (snap.exists()) {
        state.customization = { ...state.customization, ...snap.data() };
        applyThemeCustomization();
      }
    })
  );

  // Synced Playback continuity preferences
  state.unsubs.push(
    onSnapshot(doc(state.db, "users", uid, "preferences", "playback"), (snap) => {
      if (snap.exists() && !state.player.playbackPrefsSynced) {
        const d = snap.data();
        state.player.playbackPrefsSynced = true;
        if (d.lastServer && (d.lastServer !== "omega" || state.membership.active)) {
          state.player.selectedServer = d.lastServer;
          saveRememberedServer(uid, d.lastServer);
        }
        if (typeof d.playbackSpeed === "number") {
          state.player.playbackSpeed = Math.min(2.0, Math.max(0.5, d.playbackSpeed));
        }
        if (typeof d.subtitlesOn === "boolean") {
          state.player.subtitlesOn = d.subtitlesOn;
        }
        if (d.preferredAudio) {
          state.player.preferredAudio = d.preferredAudio;
        }
        if (d.preferredQuality) {
          state.player.preferredQuality = d.preferredQuality;
        }
        const vid = $("#animeVideo");
        if (vid) vid.playbackRate = state.player.playbackSpeed;
        updateServerButtonsUi();
      }
    }, () => {})
  );

  subscribeProfileData(uid, state.activeProfileId);
}

let profileDataUnsubs = [];
function subscribeProfileData(uid, profileId) {
  profileDataUnsubs.forEach((u) => {
    try {
      u();
    } catch {}
  });
  profileDataUnsubs = [];
  if (!uid || !profileId) return;

  profileDataUnsubs.push(
    onSnapshot(collection(state.db, "users", uid, "profiles", profileId, "favorites"), (qs) => {
      state.favorites.clear();
      qs.docs.forEach((d) => state.favorites.set(d.id, { id: d.id, ...d.data() }));
      if (["/", "/biblioteca"].includes(window.location.pathname) || window.location.pathname.startsWith("/anime/")) {
        renderRoute();
      }
    })
  );

  profileDataUnsubs.push(
    onSnapshot(collection(state.db, "users", uid, "profiles", profileId, "lists"), (qs) => {
      state.customLists = qs.docs.map((d) => ({ id: d.id, ...d.data() }));
      if (window.location.pathname === "/biblioteca") renderRoute();
    })
  );

  profileDataUnsubs.push(
    onSnapshot(
      query(
        collection(state.db, "users", uid, "profiles", profileId, "watchHistory"),
        orderBy("updatedAt", "desc")
      ),
      (qs) => {
        state.watchHistory.clear();
        qs.docs.forEach((d) => state.watchHistory.set(d.id, { id: d.id, ...d.data() }));
        if (window.location.pathname === "/" || window.location.pathname === "/biblioteca") {
          renderRoute();
        }
      },
      () => {}
    )
  );
}

function subscribeCatalogAndNotifications() {
  state.unsubs.push(
    onSnapshot(
      collection(state.db, "animes"),
      (qs) => {
        state.remoteAnimes = qs.docs.map((d) => {
          const data = d.data();
          const featuredMatch = state.featuredCatalog.find((f) => f.id === d.id);
          const playable = Boolean(
            data.hasPlayableSource ||
            featuredMatch?.hasPlayableSource ||
            (Array.isArray(data.episodes) && data.episodes.some((ep) => Array.isArray(ep?.urls) && ep.urls.length > 0))
          );
          return { id: d.id, ...data, hasPlayableSource: playable };
        });
        if (!window.location.pathname.startsWith("/ver/")) {
          renderRoute();
        }
      },
      () => {}
    )
  );
  // Custom authorized user sources synced with Android
  const uid = state.user?.uid;
  if (uid) {
    state.unsubs.push(
      onSnapshot(
        collection(state.db, "users", uid, "customSources"),
        (qs) => {
          state.customSources = qs.docs.map((d) => ({ id: d.id, ...d.data() }));
          if (!window.location.pathname.startsWith("/ver/")) {
            renderRoute();
          }
        },
        () => {}
      )
    );
  }
}

function updateAuthHeader() {
  const openAuthBtn = $("#openAuthBtn");
  const userChip = $("#userChip");
  const navAdmin = $("#navAdminBtn");
  const navPlus = $("#navMembershipBtn");
  const avatarImg = $("#userAvatarImg");
  const profileName = $("#userProfileName");

  if (state.user) {
    openAuthBtn?.classList.add("hidden");
    userChip?.classList.remove("hidden");
    const activeProf = state.profiles.find((p) => p.id === state.activeProfileId);
    if (profileName) profileName.textContent = activeProf?.name || state.user.displayName || "Otaku";
    if (avatarImg) {
      avatarImg.src =
        activeProf?.avatarKey === "fox_spirit"
          ? "/assets/img_avatar_kitsune.jpg"
          : "/assets/img_avatar_cyber.jpg";
    }
    if (navAdmin) navAdmin.classList.toggle("hidden", !state.isAdmin);
    if (navPlus) navPlus.textContent = state.membership.active ? "Plus Activo ★" : "Plus $2.000";
  } else {
    openAuthBtn?.classList.remove("hidden");
    userChip?.classList.add("hidden");
    navAdmin?.classList.add("hidden");
    if (navPlus) navPlus.textContent = "Plus $2.000";
  }
}

// --- Catalog Loading ---
async function loadFeaturedCatalog() {
  try {
    const resp = await fetch("/api/catalog/featured");
    if (resp.ok) {
      const data = await resp.json();
      if (Array.isArray(data.items) && data.items.length > 0) {
        state.featuredCatalog = data.items;
        return;
      }
    }
  } catch (err) {
    console.error("Failed loading featured catalog:", err);
  }
  if (!state.featuredCatalog.length) {
    state.featuredCatalog = [...CLIENT_FALLBACK_CATALOG];
  }
}

async function runCatalogSearch(qText) {
  const cleanQ = String(qText || "").trim();
  const url = `/api/catalog/search?q=${encodeURIComponent(cleanQ)}&genre=${encodeURIComponent(
    state.selectedGenre === "Todos" ? "" : state.selectedGenre
  )}&category=${encodeURIComponent(state.selectedCategory)}`;
  try {
    const resp = await fetch(url);
    if (resp.ok) {
      const data = await resp.json();
      state.searchResults = data.items || [];
      return;
    }
  } catch (err) {
    console.warn("Search API fallback:", err);
  }
  state.searchResults = getAllAnimesMerged().filter((a) => {
    const mQ =
      !cleanQ ||
      a.title.toLowerCase().includes(cleanQ.toLowerCase()) ||
      (a.franchiseTag || "").toLowerCase().includes(cleanQ.toLowerCase());
    const mG =
      state.selectedGenre === "Todos" ||
      (a.genres || []).some((g) => g.toLowerCase() === state.selectedGenre.toLowerCase());
    return mQ && mG && matchesCategory(a, state.selectedCategory);
  });
}

function hasCustomSourceForAnime(animeId) {
  return state.customSources.some((cs) => cs.animeId === animeId && cs.videoUrl);
}

// --- UI Card Builders ---
function renderAnimeCard(anime) {
  const playable = Boolean(anime.hasPlayableSource || hasCustomSourceForAnime(anime.id));
  const availLabel = playable
    ? `<span class="badge-avail">Integrado</span>`
    : `<span class="badge-avail catalog">Sin fuente</span>`;

  return `
    <article class="anime-card" data-open-anime="${esc(anime.id)}" tabindex="0" role="button" aria-label="${esc(anime.title)}">
      <div class="poster-wrap">
        <img src="${esc(anime.coverUrl || "/assets/img_hero_animeverse.jpg")}" alt="${esc(anime.title)}" loading="lazy" />
        <span class="badge-rating">★ ${Number(anime.rating || 8.0).toFixed(1)}</span>
        ${availLabel}
      </div>
      <div class="card-body">
        <h3 class="card-title">${esc(anime.title)}</h3>
        <div class="card-meta">${esc(anime.year || "")} · ${esc((anime.genres || []).slice(0, 2).join(", "))}</div>
      </div>
    </article>
  `;
}

// --- Views ---
function renderHome() {
  const all = getAllAnimesMerged();
  const hero = all.find((a) => a.id === "open_sintel") || all.find((a) => a.hasPlayableSource) || all[0];
  const historyList = Array.from(state.watchHistory.values()).slice(0, 6);
  const popular = [...all].sort((a, b) => (a.popularityRank || 999) - (b.popularityRank || 999)).slice(0, 12);
  const premieres = all.filter((a) => a.premiere || (a.year || 0) >= 2024).slice(0, 8);
  const recommended = all.filter((a) => (a.rating || 0) >= 8.2).slice(0, 8);
  const favItems = Array.from(state.favorites.values());

  return `
    <section class="hero-banner" style="background-image: url('${esc(hero?.bannerUrl || "/assets/img_hero_animeverse.jpg")}');">
      <div class="hero-overlay">
        <div class="row-gap" style="margin-bottom: 10px;">
          <img src="/assets/ic_animeverse_logo.jpg" alt="AnimeVerse Logo" class="brand-logo" />
          <span class="hero-tag" style="margin-bottom: 0;">${state.membership.active ? "★ ANIMEVERSE PLUS · OMEGA ACTIVO" : "ANIMEVERSE · WEB + ANDROID SINCRONIZADO"}</span>
        </div>
        <h1>${esc(hero?.title || "ANIMEVERSE")}</h1>
        <p>${esc(hero?.synopsis || "Plataforma de streaming de anime con reproductor integrado (MP4, M3U8, MPD), catálogo oficial y servidores inteligentes ZEUS, DARK y OMEGA.")}</p>
        <div class="row-gap">
          <button class="btn btn-primary" data-play-anime="${esc(hero?.id || "open_sintel")}" data-season="1" data-episode="1">▶ Ver Anime</button>
          <a class="btn btn-amber" href="/api/download/apk" data-apk-download="true">⬇ Descargar APK</a>
          <button class="btn btn-outline" data-link="/catalogo">Explorar catálogo</button>
          <button class="btn btn-outline" data-quick-search="Dragon Ball">🐉 Dragon Ball</button>
          <button class="btn btn-outline" data-quick-search="Los Simpson">🍩 Los Simpson</button>
        </div>
      </div>
    </section>

    <section class="panel" style="border-color: ${state.membership.active ? "var(--amber)" : "var(--border)"}; background: linear-gradient(135deg, rgba(157,78,221,0.16), rgba(0,229,255,0.08));">
      <div class="row-gap" style="justify-content: space-between;">
        <div style="max-width: 720px;">
          <span class="hero-tag" style="background: rgba(255,184,0,0.2); color: var(--amber);">👑 SERVIDOR OMEGA ${state.membership.active ? "★ ACTIVO" : "🔒 EXCLUSIVO PLUS"}</span>
          <h2 style="margin: 4px 0 6px;">Membresía AnimeVerse Plus — $2.000 ARS / mes</h2>
          <p class="muted small" style="margin: 0;">
            Accedé al servidor <strong>OMEGA</strong> (máxima calidad disponible, prioridad de conexión y recuperación automática) y personalizá temas e interfaz en Web y Android.
          </p>
        </div>
        <div class="row-gap">
          <button class="btn btn-amber" data-link="/membresia">${state.membership.active ? "Gestionar Plus ★" : "Activar OMEGA"}</button>
          <button class="btn btn-outline" data-link="/descargar-apk">Instalar App Android</button>
        </div>
      </div>
    </section>

    ${
      historyList.length > 0
        ? `
      <div class="section-head">
        <div class="section-title"><span class="section-bar"></span>Continuar viendo</div>
        <a href="/biblioteca" class="muted small" data-link="/biblioteca">Ver historial →</a>
      </div>
      <div class="anime-grid">
        ${historyList
          .map(
            (h) => `
          <article class="anime-card" data-play-anime="${esc(h.animeId)}" data-season="${h.seasonNumber}" data-episode="${h.episodeNumber}">
            <div class="poster-wrap">
              <img src="${esc(h.coverUrl || "/assets/img_hero_animeverse.jpg")}" alt="${esc(h.animeTitle)}" />
              <span class="badge-rating">T${h.seasonNumber} E${h.episodeNumber}</span>
              <span class="badge-avail">${formatSeconds((h.positionMs || 0) / 1000)}</span>
            </div>
            <div class="card-body">
              <h3 class="card-title">${esc(h.animeTitle)}</h3>
              <div class="card-meta">${esc(h.episodeTitle)}</div>
            </div>
          </article>
        `
          )
          .join("")}
      </div>`
        : ""
    }

    ${
      favItems.length > 0
        ? `
      <div class="section-head">
        <div class="section-title"><span class="section-bar"></span>Tus favoritos</div>
        <a href="/biblioteca" class="muted small" data-link="/biblioteca">Abrir biblioteca →</a>
      </div>
      <div class="anime-grid">
        ${favItems
          .slice(0, 6)
          .map((f) => {
            const catalogEntry = findAnimeById(f.animeId);
            return renderAnimeCard({
              id: f.animeId,
              title: f.title,
              coverUrl: f.coverUrl,
              rating: f.score,
              year: f.year,
              genres: f.genres || [],
              hasPlayableSource: Boolean(catalogEntry?.hasPlayableSource)
            });
          })
          .join("")}
      </div>`
        : ""
    }

    ${
      state.customization.showGenresStrip !== false
        ? `
      <div class="section-head"><div class="section-title"><span class="section-bar"></span>Explorar por género</div></div>
      <div class="chip-row">
        ${GENRES.map(
          (g) => `<button class="chip ${state.selectedGenre === g ? "active" : ""}" data-home-genre="${esc(g)}">${esc(g)}</button>`
        ).join("")}
      </div>`
        : ""
    }

    <div class="section-head">
      <div class="section-title"><span class="section-bar"></span>Animes populares</div>
      <a href="/catalogo" class="muted small" data-link="/catalogo">Explorar todo →</a>
    </div>
    <div class="anime-grid">${popular.map(renderAnimeCard).join("")}</div>

    <div class="section-head">
      <div class="section-title"><span class="section-bar"></span>Novedades y últimos episodios</div>
    </div>
    <div class="anime-grid">${premieres.map(renderAnimeCard).join("")}</div>

    <div class="section-head">
      <div class="section-title"><span class="section-bar"></span>Recomendados para vos</div>
    </div>
    <div class="anime-grid">${recommended.map(renderAnimeCard).join("")}</div>
  `;
}

function renderCatalog() {
  const baseList = state.searchResults !== null ? state.searchResults : getAllAnimesMerged();
  let filtered = baseList.filter((a) => {
    const gOk =
      state.selectedGenre === "Todos" ||
      (a.genres || []).some((g) => g.toLowerCase() === state.selectedGenre.toLowerCase());
    const cOk = matchesCategory(a, state.selectedCategory);
    return gOk && cOk;
  });

  if (state.sortBy === "rating") filtered = [...filtered].sort((a, b) => (b.rating || 0) - (a.rating || 0));
  else if (state.sortBy === "year") filtered = [...filtered].sort((a, b) => (b.year || 0) - (a.year || 0));
  else if (state.sortBy === "title") filtered = [...filtered].sort((a, b) => (a.title || "").localeCompare(b.title || ""));
  else filtered = [...filtered].sort((a, b) => (a.popularityRank || 999) - (b.popularityRank || 999));

  const totalFiltered = filtered.length;
  const visibleItems = filtered.slice(0, state.catalogPageSize);
  const hasMore = visibleItems.length < totalFiltered;

  return `
    <div class="panel">
      <div class="row-gap" style="justify-content: space-between;">
        <div>
          <h1 style="margin:0;">Catálogo ANIMEVERSE (${totalFiltered})</h1>
          <p class="muted small" style="margin:6px 0 0;">Populares · Recientes · Clásicos · Películas · Temporadas · AniList · Jikan · TVMaze · Licencias Abiertas</p>
        </div>
        <select id="catalogSortSelect" aria-label="Ordenar catálogo">
          <option value="popular" ${state.sortBy === "popular" ? "selected" : ""}>Más populares</option>
          <option value="rating" ${state.sortBy === "rating" ? "selected" : ""}>Mejor puntuación</option>
          <option value="year" ${state.sortBy === "year" ? "selected" : ""}>Más recientes</option>
          <option value="title" ${state.sortBy === "title" ? "selected" : ""}>Nombre A-Z</option>
        </select>
      </div>

      <div class="chip-row" style="margin-top:14px;">
        ${CATEGORIES.map(
          (c) => `<button class="chip ${state.selectedCategory === c ? "active" : ""}" data-cat-filter="${esc(c)}">${esc(c)}</button>`
        ).join("")}
      </div>
      <div class="chip-row">
        ${GENRES.map(
          (g) => `<button class="chip ${state.selectedGenre === g ? "active" : ""}" data-genre-filter="${esc(g)}">${esc(g)}</button>`
        ).join("")}
      </div>
    </div>

    ${
      visibleItems.length > 0
        ? `<div class="anime-grid">${visibleItems.map(renderAnimeCard).join("")}</div>
           ${
             hasMore
               ? `<div style="text-align:center; margin-top:20px;">
                    <button class="btn btn-outline" id="loadMoreCatalogBtn">Cargar más (${totalFiltered - visibleItems.length} restantes)</button>
                  </div>`
               : ""
           }`
        : `<div class="panel" style="text-align:center;">
             <h3>No encontramos títulos con esos filtros</h3>
             <p class="muted">Prueba buscando otra franquicia o reiniciando los filtros.</p>
             <button class="btn btn-outline" id="resetCatalogFiltersBtn">Mostrar todo el catálogo</button>
           </div>`
    }
  `;
}

function renderAnimeDetail(animeId) {
  const anime = findAnimeById(animeId);
  if (!anime) {
    return `<div class="panel"><h2>Título no encontrado</h2><button class="btn btn-primary" data-link="/catalogo">Volver al catálogo</button></div>`;
  }
  ensureCloudEpisodesLoaded(anime.id);
  const episodes = getEpisodesForAnime(anime);
  const isFav = state.favorites.has(anime.id);
  const isPlayable = Boolean(
    anime.hasPlayableSource ||
    hasCustomSourceForAnime(anime.id) ||
    episodes.some((ep) => Array.isArray(ep.urls) && ep.urls.length > 0)
  );

  return `
    <section class="hero-banner" style="background-image: url('${esc(anime.bannerUrl || anime.coverUrl || "/assets/img_hero_animeverse.jpg")}');">
      <div class="hero-overlay">
        <span class="hero-tag">${esc(normalizeStatusLabel(anime.status))} · ${esc(anime.year || "")} · ★ ${Number(anime.rating || 8.0).toFixed(1)} · ${esc(anime.seasonsCount || 1)} temp.</span>
        <h1>${esc(anime.title)}</h1>
        <p>${esc(anime.synopsis || "Sin sinopsis disponible.")}</p>
        <div class="row-gap">
          <button class="btn ${isPlayable ? "btn-primary" : "btn-outline"}" data-play-anime="${esc(anime.id)}" data-season="${episodes[0]?.seasonNumber || 1}" data-episode="${episodes[0]?.episodeNumber || 1}">
            ${isPlayable ? "▶ Ver Episodio 1" : "🔍 Verificar fuentes en reproductor"}
          </button>
          <button class="btn ${isFav ? "btn-amber" : "btn-outline"}" id="toggleFavoriteBtn" data-anime-id="${esc(anime.id)}">
            ${isFav ? "♥ En Favoritos" : "♡ Agregar a Favoritos"}
          </button>
          <button class="btn btn-outline" id="addToListPromptBtn" data-anime-id="${esc(anime.id)}">+ Agregar a Lista</button>
        </div>
      </div>
    </section>

    <div class="panel">
      <h3 style="margin-top:0;">Disponibilidad en AnimeVerse</h3>
      <p class="muted small">
        ${
          isPlayable
            ? "Episodios disponibles directamente en el reproductor integrado con servidores ⚡ ZEUS, 🌑 DARK y 👑 OMEGA."
            : `${MSG_EPISODE_UNAVAILABLE_IN_PLAYER}. Los servidores inteligentes verifican automáticamente nuevas fuentes autorizadas dentro de AnimeVerse.`
        }
      </p>
      <div class="chip-row" style="margin-bottom:0;">
        ${(anime.genres || []).map((g) => `<span class="chip">${esc(g)}</span>`).join("")}
      </div>
    </div>

    <div class="panel">
      <div class="section-head" style="margin-top:0;">
        <div class="section-title"><span class="section-bar"></span>Episodios (${episodes.length})</div>
      </div>
      <div class="stack">
        ${episodes
          .map((ep) => {
            const epPlayable = isPlayable || (Array.isArray(ep.urls) && ep.urls.length > 0);
            return `
          <div class="ep-row" data-play-anime="${esc(anime.id)}" data-season="${ep.seasonNumber}" data-episode="${ep.episodeNumber}">
            <div class="ep-num">T${ep.seasonNumber}·${ep.episodeNumber}</div>
            <div class="flex-1">
              <strong>${esc(ep.title)}</strong>
              <div class="muted small">Temporada ${ep.seasonNumber} · Episodio ${ep.episodeNumber} · ${formatSeconds(ep.durationSeconds)} · ${epPlayable ? "Integrado" : "Sin fuente"}</div>
            </div>
            <button class="btn ${epPlayable ? "btn-primary" : "btn-outline"} btn-sm">${epPlayable ? "▶ Reproducir" : "Verificar"}</button>
          </div>
        `;
          })
          .join("")}
      </div>
    </div>
  `;
}

function getRelatedAnimes(anime) {
  if (!anime) return [];
  const targetGenres = new Set((anime.genres || []).map((g) => String(g).toLowerCase()));
  return getAllAnimesMerged()
    .filter((a) => a.id !== anime.id)
    .sort((a, b) => {
      const aScore =
        (anime.franchiseTag && a.franchiseTag === anime.franchiseTag ? 10 : 0) +
        (a.genres || []).filter((g) => targetGenres.has(String(g).toLowerCase())).length * 2 +
        (a.hasPlayableSource ? 2 : 0);
      const bScore =
        (anime.franchiseTag && b.franchiseTag === anime.franchiseTag ? 10 : 0) +
        (b.genres || []).filter((g) => targetGenres.has(String(g).toLowerCase())).length * 2 +
        (b.hasPlayableSource ? 2 : 0);
      return bScore - aScore;
    })
    .slice(0, 8);
}

function renderPlayerView(animeId, seasonNumber, episodeNumber) {
  const anime = findAnimeById(animeId) || {
    id: animeId,
    title: animeId,
    coverUrl: "/assets/img_hero_animeverse.jpg",
    episodes: []
  };
  const episodes = getEpisodesForAnime(anime);
  const currentEp =
    episodes.find((e) => e.seasonNumber === seasonNumber && e.episodeNumber === episodeNumber) ||
    episodes[0] || {
      seasonNumber,
      episodeNumber,
      title: `Episodio ${episodeNumber}`,
      durationSeconds: 1440,
      synopsis: anime.synopsis || ""
    };
  const currentIdx = episodes.findIndex(
    (e) => e.seasonNumber === seasonNumber && e.episodeNumber === episodeNumber
  );
  const prevEp = currentIdx > 0 ? episodes[currentIdx - 1] : null;
  const nextEp = currentIdx >= 0 && currentIdx + 1 < episodes.length ? episodes[currentIdx + 1] : null;
  const related = getRelatedAnimes(anime);

  const p = state.player;
  const statusClass =
    p.status === "connected"
      ? "connected"
      : p.status === "backup"
      ? "backup"
      : p.status === "error"
      ? "error"
      : "connecting";

  const activeServer = p.selectedServer;
  const omegaLocked = !state.membership.active;

  return `
    <div class="row-gap" style="justify-content: space-between; margin-bottom: 12px;">
      <div>
        <a href="/anime/${esc(anime.id)}" class="muted small" data-link="/anime/${esc(anime.id)}">← Volver a ${esc(anime.title)}</a>
        <h2 style="margin: 4px 0 0;">${esc(anime.title)} — T${seasonNumber} · E${episodeNumber}: ${esc(currentEp.title)}</h2>
      </div>
      <div class="row-gap">
        ${
          prevEp
            ? `<button class="btn btn-outline btn-sm" id="prevEpBtn" data-play-anime="${esc(anime.id)}" data-season="${prevEp.seasonNumber}" data-episode="${prevEp.episodeNumber}">⏮ Anterior</button>`
            : ""
        }
        ${
          nextEp
            ? `<button class="btn btn-primary btn-sm" id="nextEpBtn" data-play-anime="${esc(anime.id)}" data-season="${nextEp.seasonNumber}" data-episode="${nextEp.episodeNumber}">Siguiente (E${nextEp.episodeNumber}) ⏭</button>`
            : ""
        }
      </div>
    </div>

    <div class="player-layout">
      <div>
        <div class="video-shell" id="videoShell">
          <video id="animeVideo" playsinline preload="metadata" poster="${esc(anime.bannerUrl || anime.coverUrl || "")}"></video>
          <div id="playerSpinner" class="player-spinner ${p.isBuffering ? "" : "hidden"}"></div>

          <div id="playerOverlay" class="player-overlay">
            <div class="player-top-bar">
              <div class="player-top-title">${esc(anime.title)} · T${seasonNumber} E${episodeNumber} — ${esc(currentEp.title)}</div>
              <div class="controls-group">
                <span class="chip" id="playerFormatBadge" style="padding:3px 9px; font-size:0.74rem;">${esc(p.activeFormat || "Stream")}</span>
                <button class="hud-btn" id="diagnosticsToggleBtn" title="Diagnóstico técnico">⚙ Info</button>
                <button class="hud-btn" id="fullscreenBtn" title="Pantalla completa">⛶</button>
              </div>
            </div>

            <div class="player-center-controls">
              <button class="hud-btn" id="prevEpHudBtn" ${prevEp ? `data-play-anime="${esc(anime.id)}" data-season="${prevEp.seasonNumber}" data-episode="${prevEp.episodeNumber}"` : "disabled"} title="Episodio anterior">⏮</button>
              <button class="hud-btn" id="rewind10Btn" title="Retroceder 10 segundos">-10s</button>
              <button class="hud-btn hud-btn-play" id="playPauseBtn" title="Reproducir / Pausar">▶</button>
              <button class="hud-btn" id="forward10Btn" title="Adelantar 10 segundos">+10s</button>
              <button class="hud-btn" id="nextEpHudBtn" ${nextEp ? `data-play-anime="${esc(anime.id)}" data-season="${nextEp.seasonNumber}" data-episode="${nextEp.episodeNumber}"` : "disabled"} title="Siguiente episodio">⏭</button>
            </div>

            <div class="player-bottom-controls">
              <div class="progress-row">
                <span id="playerCurrentTime">0:00</span>
                <div class="progress-container">
                  <div class="buffer-track"><div id="bufferBar" class="buffer-bar"></div></div>
                  <input type="range" id="seekRange" class="seek-range" min="0" max="1000" value="0" aria-label="Progreso de reproducción" />
                </div>
                <span id="playerDurationTime">0:00</span>
              </div>

              <div class="controls-bar">
                <div class="controls-group">
                  <button class="hud-btn" id="muteBtn" title="Silenciar / Activar sonido">🔊</button>
                  <input type="range" id="volumeRange" class="vol-range" min="0" max="1" step="0.05" value="1" aria-label="Volumen" />
                </div>

                <div class="controls-group">
                  <div class="player-menu-wrap">
                    <button class="hud-btn" id="audioMenuBtn">Audio</button>
                    <div id="audioMenuPopover" class="player-menu-popover hidden"></div>
                  </div>
                  <button class="hud-btn" id="subtitlesBtn">${p.subtitlesOn ? "SUB ON" : "SUB OFF"}</button>
                  <div class="player-menu-wrap">
                    <button class="hud-btn" id="speedMenuBtn">${p.playbackSpeed}x</button>
                    <div id="speedMenuPopover" class="player-menu-popover hidden"></div>
                  </div>
                  <div class="player-menu-wrap">
                    <button class="hud-btn" id="qualityMenuBtn">${esc(p.preferredQuality || "Auto")}</button>
                    <div id="qualityMenuPopover" class="player-menu-popover hidden"></div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div id="videoPlaceholder" class="video-placeholder ${p.status === "connected" || p.status === "backup" ? "hidden" : ""}">
            <h3 id="placeholderTitle">${p.status === "connecting" ? "Buscando fuente autorizada..." : esc(MSG_EPISODE_UNAVAILABLE_IN_PLAYER)}</h3>
            <p class="muted small" id="placeholderSub">
              ${
                p.status === "error"
                  ? "Verificamos los servidores ZEUS, DARK y fuentes autorizadas sin salir de AnimeVerse."
                  : "Verificando salud y compatibilidad del stream en nuestros servidores."
              }
            </p>
            <div class="row-gap ${p.status === "error" ? "" : "hidden"}" id="playerErrorActions" style="margin-top:12px;">
              <button class="btn btn-primary btn-sm" id="retryPlaybackBtn">Reintentar</button>
              <button class="btn btn-outline btn-sm" id="switchFallbackServerBtn">Probar otro servidor</button>
            </div>
          </div>
        </div>

        <div class="server-panel">
          <div class="server-panel-head">
            <strong>Servidores Inteligentes AnimeVerse</strong>
            <span id="serverStatusPill" class="status-pill ${statusClass}">${esc(p.statusMessage)}</span>
          </div>
          <div class="server-buttons">
            <button class="server-btn ${activeServer === "zeus" ? "active" : ""}" data-select-server="zeus" id="serverBtnZeus">
              <span>⚡ ZEUS</span>
              <small>Estándar · Adaptativo</small>
            </button>
            <button class="server-btn ${activeServer === "dark" ? "active" : ""}" data-select-server="dark" id="serverBtnDark">
              <span>🌑 DARK</span>
              <small>Alternativo · Auto-failover</small>
            </button>
            <button class="server-btn omega ${activeServer === "omega" ? "active" : ""}" data-select-server="omega" id="serverBtnOmega">
              <span>👑 OMEGA ${omegaLocked ? "🔒" : "★"}</span>
              <small>${omegaLocked ? "Solo Plus $2.000 ARS" : "Máxima Calidad · Prioridad"}</small>
            </button>
          </div>
          <div id="playerDiagnosticsBox" class="diagnostics-box hidden">
            <strong>Diagnóstico técnico</strong>
            <div id="diagnosticsSummary" class="muted small" style="margin-top:4px;"></div>
            <ul id="diagnosticsLogs" class="diagnostics-logs"></ul>
          </div>
        </div>

        <div class="panel" style="margin-top:14px;">
          <span class="hero-tag">${esc(anime.title)} · Temporada ${seasonNumber} · Episodio ${episodeNumber}</span>
          <h3 style="margin:6px 0;">${esc(currentEp.title)}</h3>
          <p class="muted small" style="margin:0;">${esc(currentEp.synopsis || anime.synopsis || "Sin descripción disponible.")}</p>
        </div>
      </div>

      <aside class="episode-queue">
        <h3 style="margin:0 0 12px;">Episodios (${episodes.length})</h3>
        ${episodes
          .map(
            (ep) => `
          <div class="ep-row ${ep.seasonNumber === seasonNumber && ep.episodeNumber === episodeNumber ? "active" : ""}"
               data-play-anime="${esc(anime.id)}" data-season="${ep.seasonNumber}" data-episode="${ep.episodeNumber}">
            <div class="ep-num">${ep.episodeNumber}</div>
            <div class="flex-1">
              <div style="font-weight:600; font-size:0.9rem;">${esc(ep.title)}</div>
              <div class="muted small">T${ep.seasonNumber} · ${formatSeconds(ep.durationSeconds)}</div>
            </div>
          </div>
        `
          )
          .join("")}
      </aside>
    </div>

    ${
      related.length > 0
        ? `
      <div class="section-head">
        <div class="section-title"><span class="section-bar"></span>Recomendaciones relacionadas</div>
      </div>
      <div class="related-grid">${related.map(renderAnimeCard).join("")}</div>
    `
        : ""
    }
  `;
}

function renderLibrary() {
  if (!state.user) {
    return `
      <div class="panel" style="text-align:center; padding: 40px 20px;">
        <img src="/assets/img_empty_watchlist.jpg" alt="Biblioteca" style="width:160px; border-radius:18px; margin-bottom:16px;" />
        <h2>Iniciá sesión para sincronizar tu biblioteca</h2>
        <p class="muted">Tus favoritos, listas personalizadas y minuto exacto de reproducción se sincronizan entre Android y animeverse.com.ar.</p>
        <button class="btn btn-primary" id="libraryAuthBtn">Entrar con Google o Correo</button>
      </div>
    `;
  }

  const favs = Array.from(state.favorites.values());
  const history = Array.from(state.watchHistory.values());

  return `
    <div class="section-head">
      <div class="section-title"><span class="section-bar"></span>Mis Favoritos (${favs.length})</div>
    </div>
    ${
      favs.length > 0
        ? `<div class="anime-grid">${favs
            .map((f) => {
              const catalogEntry = findAnimeById(f.animeId);
              return renderAnimeCard({
                id: f.animeId,
                title: f.title,
                coverUrl: f.coverUrl,
                rating: f.score,
                year: f.year,
                genres: f.genres || [],
                hasPlayableSource: Boolean(catalogEntry?.hasPlayableSource)
              });
            })
            .join("")}</div>`
        : `<div class="panel muted">Todavía no agregaste animes a favoritos.</div>`
    }

    <div class="section-head">
      <div class="section-title"><span class="section-bar"></span>Mis Listas Personalizadas (${state.customLists.length})</div>
      <button class="btn btn-outline btn-sm" id="createListPromptBtn">+ Nueva lista</button>
    </div>
    <div class="stack">
      ${
        state.customLists.length > 0
          ? state.customLists
              .map(
                (l) => `
              <div class="panel row-gap" style="justify-content: space-between; margin-bottom: 0;">
                <div>
                  <strong>${esc(l.name)}</strong>
                  <div class="muted small">${esc(l.description || "Lista personal")} · ${(l.animeIds || []).length} títulos</div>
                </div>
                <button class="btn btn-outline btn-sm" data-delete-list="${esc(l.id)}">Eliminar</button>
              </div>
            `
              )
              .join("")
          : `<div class="panel muted">Creá listas como "Para maratonear" o "Clásicos".</div>`
      }
    </div>

    <div class="section-head">
      <div class="section-title"><span class="section-bar"></span>Historial de reproducción (${history.length})</div>
    </div>
    <div class="stack">
      ${
        history.length > 0
          ? history
              .map(
                (h) => `
              <div class="ep-row" data-play-anime="${esc(h.animeId)}" data-season="${h.seasonNumber}" data-episode="${h.episodeNumber}">
                <div class="ep-num">E${h.episodeNumber}</div>
                <div class="flex-1">
                  <strong>${esc(h.animeTitle)} — ${esc(h.episodeTitle)}</strong>
                  <div class="muted small">Temporada ${h.seasonNumber} · Detenido en ${formatSeconds((h.positionMs || 0) / 1000)}</div>
                </div>
                <button class="btn btn-primary btn-sm">Continuar</button>
              </div>
            `
              )
              .join("")
          : `<div class="panel muted">Aún no reprodujiste ningún episodio.</div>`
      }
    </div>
  `;
}

function renderProfiles() {
  if (!state.user) {
    return `<div class="panel"><h2>Perfiles de Cuenta</h2><p class="muted">Iniciá sesión para gestionar los perfiles sincronizados con Android.</p><button class="btn btn-primary" id="libraryAuthBtn">Iniciar sesión</button></div>`;
  }

  return `
    <div class="panel">
      <div class="row-gap" style="justify-content: space-between;">
        <div>
          <h2 style="margin:0;">Perfiles de ${esc(state.user.displayName || state.user.email)}</h2>
          <p class="muted small">Cada perfil guarda su propio historial y lista de favoritos.</p>
        </div>
        <div class="row-gap">
          <button class="btn btn-outline btn-sm" id="createProfileBtn">+ Nuevo perfil</button>
          <button class="btn btn-outline btn-sm" id="signOutBtn">Cerrar sesión</button>
        </div>
      </div>
    </div>

    <div class="anime-grid">
      ${state.profiles
        .map(
          (p) => `
        <div class="panel" style="text-align:center; border-color:${p.id === state.activeProfileId ? "var(--secondary)" : "var(--border)"};">
          <img src="${p.avatarKey === "fox_spirit" ? "/assets/img_avatar_kitsune.jpg" : "/assets/img_avatar_cyber.jpg"}"
               alt="${esc(p.name)}" style="width:76px; height:76px; border-radius:50%; object-fit:cover; margin-bottom:10px;" />
          <h3 style="margin:0 0 6px;">${esc(p.name)}</h3>
          <div class="muted small" style="margin-bottom:12px;">Audio: ${esc(p.preferredAudio || "Español Latino")}</div>
          <button class="btn ${p.id === state.activeProfileId ? "btn-primary" : "btn-outline"} btn-sm full-width"
                  data-switch-profile="${esc(p.id)}">
            ${p.id === state.activeProfileId ? "✓ Activo" : "Usar perfil"}
          </button>
        </div>
      `
        )
        .join("")}
    </div>
  `;
}

function renderMembership() {
  const active = state.membership.active;
  const c = state.customization;
  const themes = [
    ["cyber_violet", "Cyber Violet"],
    ["super_saiyan", "Super Saiyajin"],
    ["crimson_eclipse", "Eclipse Carmesí"],
    ["emerald_matrix", "Matrix Esmeralda"],
    ["sakura_neon", "Sakura Neón"]
  ];
  const bgs = [
    ["void", "Vacío Estelar"],
    ["nebula", "Nebulosa Cyber"],
    ["amoled", "Negro Puro AMOLED"]
  ];

  return `
    <div class="panel" style="border-color: ${active ? "var(--amber)" : "var(--border)"};">
      <div class="row-gap" style="justify-content: space-between;">
        <div>
          <span class="hero-tag">${active ? "★ MEMBRESÍA ACTIVA" : "PLAN PLUS MENSUAL"}</span>
          <h1 style="margin:6px 0;">AnimeVerse Plus — $2.000 ARS / mes</h1>
          <p class="muted">Desbloquea el exclusivo <strong>Servidor 👑 OMEGA</strong> (máxima calidad y prioridad de reproducción) y personalización completa sincronizada entre Web y Android.</p>
          ${active && state.membership.expiresAt ? `<p class="small" style="color:var(--green);">Vigente hasta: ${new Date(state.membership.expiresAt).toLocaleDateString("es-AR")}</p>` : ""}
        </div>
        <div>
          ${
            !state.user
              ? `<button class="btn btn-amber" id="libraryAuthBtn">Inicia sesión para suscribirte</button>`
              : active
              ? `<button class="btn btn-outline" id="cancelMembershipBtn">Cancelar membresía</button>`
              : `<button class="btn btn-amber" id="activateMembershipBtn">Activar Plus ($2.000 ARS/mes)</button>`
          }
        </div>
      </div>
    </div>

    <div class="panel">
      <h2 style="margin-top:0;">Personalización de Interfaz ${active ? "★ Desbloqueada" : "🔒 Exclusivo Plus"}</h2>
      <div class="stack">
        <label>Tema Neón</label>
        <div class="chip-row">
          ${themes
            .map(
              ([key, label]) =>
                `<button class="chip ${c.themeKey === key ? "active" : ""}" data-pref-theme="${key}" ${active ? "" : "disabled"}>${label}</button>`
            )
            .join("")}
        </div>

        <label>Fondo</label>
        <div class="chip-row">
          ${bgs
            .map(
              ([key, label]) =>
                `<button class="chip ${c.backgroundStyle === key ? "active" : ""}" data-pref-bg="${key}" ${active ? "" : "disabled"}>${label}</button>`
            )
            .join("")}
        </div>

        <label for="customBadgeInput">Insignia personalizada de cabecera</label>
        <div class="row-gap">
          <input id="customBadgeInput" type="text" maxlength="30" value="${esc(c.customBadge || "STREAMING NEXUS")}" ${active ? "" : "disabled"} />
          <button class="btn btn-primary btn-sm" id="saveCustomizationBtn" ${active ? "" : "disabled"}>Guardar estilo en la nube</button>
        </div>
      </div>
    </div>
  `;
}

async function runWebAdminDiagnostics() {
  if (!state.user || !state.isAdmin) return;
  state.adminDiagnostics = { loading: true, error: null, data: state.adminDiagnostics.data };
  if (window.location.pathname === "/admin") renderRoute();
  try {
    const token = await state.user.getIdToken(true);
    const resp = await fetch("/api/admin/diagnostics", {
      headers: { Authorization: `Bearer ${token}` }
    });
    const payload = await resp.json();
    if (!resp.ok) {
      throw new Error(payload?.message || `HTTP ${resp.status}`);
    }
    state.adminDiagnostics = { loading: false, error: null, data: payload };
  } catch (err) {
    state.adminDiagnostics = {
      loading: false,
      error: err?.message || "No se pudo ejecutar el diagnóstico",
      data: state.adminDiagnostics.data
    };
  }
  if (window.location.pathname === "/admin") renderRoute();
}

function renderDiagBadge(status) {
  const s = String(status || "").toLowerCase();
  if (s === "online" || s === "ok" || s === "connected" || s === "true") {
    return `<span class="diag-badge ok">En línea</span>`;
  }
  if (s === "degraded" || s === "backup") {
    return `<span class="diag-badge degraded">Degradado</span>`;
  }
  return `<span class="diag-badge err">${esc(status || "Error")}</span>`;
}

function renderAdmin() {
  if (!state.isAdmin) {
    return `<div class="panel"><h2>Acceso restringido</h2><p class="muted">Solo administradores autorizados pueden acceder al panel y diagnóstico del sistema.</p></div>`;
  }

  const diag = state.adminDiagnostics;
  const d = diag.data;
  if (!d && !diag.loading && !diag.error) {
    setTimeout(() => runWebAdminDiagnostics(), 0);
  }

  const serversList = d ? [d.servers?.zeus, d.servers?.dark, d.servers?.omega].filter(Boolean) : [];
  const p = state.player;

  return `
    <div class="panel">
      <div class="row-gap" style="justify-content: space-between;">
        <div>
          <h1 style="margin:0;">Diagnóstico del Sistema ANIMEVERSE</h1>
          <p class="muted small" style="margin:4px 0 0;">
            ${
              d?.checkedAt
                ? `Última comprobación: ${new Date(d.checkedAt).toLocaleString("es-AR")}`
                : "Estado en vivo de servidores, base de datos, APIs externas y reproductor"
            }
          </p>
        </div>
        <button class="btn btn-primary btn-sm" id="refreshDiagnosticsBtn" ${diag.loading ? "disabled" : ""}>
          ${diag.loading ? "Verificando..." : "↻ Ejecutar diagnóstico"}
        </button>
      </div>

      ${diag.error ? `<p class="error-text" style="margin-top:10px;">Error: ${esc(diag.error)}</p>` : ""}

      <div class="diag-grid">
        ${serversList
          .map(
            (srv) => `
          <div class="diag-card">
            <div class="diag-head">
              <strong>Servidor ${esc(srv.server)}</strong>
              ${renderDiagBadge(srv.status)}
            </div>
            <div class="muted small">Fuentes activas: ${srv.activeCount}/${srv.checkedCount} · Latencia: ${srv.latencyMs} ms</div>
            ${srv.membershipEnforced ? `<div class="muted small">Control Plus: Verificado en servidor</div>` : ""}
          </div>
        `
          )
          .join("")}

        ${
          d?.database
            ? `
          <div class="diag-card">
            <div class="diag-head">
              <strong>Base de datos Firestore</strong>
              ${renderDiagBadge(d.database.status)}
            </div>
            <div class="muted small">HTTP ${d.database.httpStatus} · Latencia: ${d.database.latencyMs} ms</div>
            <div class="muted small">DB: ${esc(String(d.database.databaseId || "").slice(0, 26))}…</div>
          </div>
        `
            : ""
        }

        <div class="diag-card">
          <div class="diag-head">
            <strong>Reproductor Web</strong>
            ${renderDiagBadge(p.status === "error" ? "error" : "online")}
          </div>
          <div class="muted small">Estado: ${esc(p.statusMessage || p.status || "Listo")}</div>
          <div class="muted small">Soporte: MP4, HLS (.m3u8), DASH (.mpd), WebVTT/SRT</div>
        </div>
      </div>

      ${
        d?.apis?.length
          ? `
        <h3 style="margin:18px 0 8px;">APIs Externas</h3>
        <div class="diag-grid">
          ${d.apis
            .map(
              (api) => `
            <div class="diag-card">
              <div class="diag-head">
                <strong>${esc(api.name)}</strong>
                ${renderDiagBadge(api.ok ? "online" : "error")}
              </div>
              <div class="muted small">HTTP ${api.status || 0} · ${api.latencyMs} ms ${api.error ? `· ${esc(api.error)}` : ""}</div>
            </div>
          `
            )
            .join("")}
        </div>
      `
          : ""
      }

      <div class="diag-card" style="margin-top:12px;">
        <strong>Últimos errores recientes (${d?.recentErrors?.length || 0})</strong>
        ${
          d?.recentErrors?.length
            ? `<ul class="diag-error-list">${d.recentErrors
                .map((e) => `<li>[${esc(e.at)}] ${esc(e.source)}: ${esc(e.message)}</li>`)
                .join("")}</ul>`
            : `<p class="muted small" style="margin:6px 0 0;">Sin errores recientes registrados en el servidor.</p>`
        }
      </div>
    </div>

    <div class="panel">
      <h2 style="margin-top:0;">Publicar en Catálogo Maestro</h2>
      <p class="muted small">Publicá nuevos títulos y fuentes integradas compartidas en tiempo real con Android y animeverse.com.ar.</p>
      <form id="adminPublishForm" class="stack">
        <input type="text" id="admTitle" placeholder="Título del anime" required />
        <textarea id="admSynopsis" rows="3" placeholder="Sinopsis" required></textarea>
        <input type="url" id="admCover" placeholder="URL de portada (https://...)" required />
        <input type="url" id="admVideoUrl" placeholder="URL de episodio 1 (MP4/HLS https://...)" required />
        <div class="row-gap">
          <input type="number" id="admYear" value="2025" min="1900" max="2100" required />
          <input type="text" id="admGenres" value="Acción, Aventura" placeholder="Géneros separados por coma" required />
        </div>
        <button type="submit" class="btn btn-primary">Publicar anime y episodio 1</button>
      </form>
    </div>
  `;
}

function renderApkDownloadPage() {
  return `
    <div class="panel">
      <div class="row-gap" style="margin-bottom: 12px;">
        <img src="/assets/ic_animeverse_logo.jpg" alt="AnimeVerse APK" class="brand-logo" />
        <div>
          <h1 style="margin:0;">AnimeVerse para Android (APK)</h1>
          <p class="muted small" style="margin:4px 0 0;">Sincronizado en tiempo real con animeverse.com.ar · Firebase Auth & Firestore</p>
        </div>
      </div>
      <p class="muted">
        Instalando la aplicación Android oficial accedés al reproductor Media3 ExoPlayer nativo, modos offline/PIP, perfiles múltiples y tu membresía AnimeVerse Plus ($2.000 ARS/mes) en el mismo instante.
      </p>
      <div class="row-gap mt-16">
        ${
          state.apkAvailable
            ? `<a class="btn btn-amber" href="/api/download/apk">⬇ Descargar AnimeVerse.apk</a>`
            : `<span class="chip">APK disponible al compilar desde Android Studio / CI</span>`
        }
        <button class="btn btn-primary" data-link="/">▶ Ver Anime en la Web</button>
      </div>
    </div>
  `;
}

function renderRoute() {
  const main = $("#mainContent");
  if (!main) return;
  const pathname = window.location.pathname || "/";
  const parts = pathname.split("/").filter(Boolean);

  if (parts[0] === "ver" && parts[1]) {
    const animeId = parts[1];
    const season = Number(parts[2] || 1);
    const episode = Number(parts[3] || 1);
    const routeKey = `${animeId}_${season}_${episode}`;
    if (state.player.mountedRouteKey === routeKey && $("#animeVideo")) {
      updateServerButtonsUi();
      return;
    }
    state.player.mountedRouteKey = routeKey;
    main.innerHTML = renderPlayerView(animeId, season, episode);
    attachPlayerOverlayEvents();
    startPlaybackSession(animeId, season, episode);
    return;
  }

  state.player.mountedRouteKey = null;

  if (pathname === "/" || pathname === "") {
    main.innerHTML = renderHome();
  } else if (pathname === "/catalogo") {
    main.innerHTML = renderCatalog();
  } else if (parts[0] === "anime" && parts[1]) {
    main.innerHTML = renderAnimeDetail(parts[1]);
  } else if (pathname === "/biblioteca") {
    main.innerHTML = renderLibrary();
  } else if (pathname === "/perfiles") {
    main.innerHTML = renderProfiles();
  } else if (pathname === "/membresia") {
    main.innerHTML = renderMembership();
  } else if (pathname === "/descargar-apk") {
    main.innerHTML = renderApkDownloadPage();
  } else if (pathname === "/admin") {
    main.innerHTML = renderAdmin();
  } else {
    main.innerHTML = `<div class="panel"><h2>404 — Ruta no encontrada</h2><button class="btn btn-primary" data-link="/">Ir al inicio</button></div>`;
  }
}

// --- Smart Servers & Integrated Video Player ---
function appendPlayerDiagnostic(msg) {
  const line = `[${new Date().toLocaleTimeString("es-AR", { hour12: false })}] ${msg}`;
  state.player.diagnostics = [...state.player.diagnostics, line].slice(-30);
  refreshDiagnosticsUi();
}

function refreshDiagnosticsUi() {
  const summaryEl = $("#diagnosticsSummary");
  const logsEl = $("#diagnosticsLogs");
  if (summaryEl) {
    summaryEl.textContent = `Servidor: ${state.player.selectedServer.toUpperCase()} · Formato: ${state.player.activeFormat} · Estado: ${state.player.status} · Velocidad: ${state.player.playbackSpeed}x`;
  }
  if (logsEl) {
    logsEl.innerHTML = state.player.diagnostics.map((l) => `<li>${esc(l)}</li>`).join("");
  }
}

function detectWebFormat(url) {
  const clean = String(url || "").toLowerCase().split("?")[0];
  if (clean.endsWith(".m3u8")) return "HLS";
  if (clean.endsWith(".mpd")) return "DASH";
  if (clean.endsWith(".webm")) return "WebM";
  if (clean.endsWith(".mp4") || clean.endsWith(".m4v")) return "MP4";
  return "Stream";
}

function cleanupPlayerMedia() {
  state.player.loadGeneration = (state.player.loadGeneration || 0) + 1;
  if (state.player.saveTimer) {
    clearInterval(state.player.saveTimer);
    state.player.saveTimer = null;
  }
  if (state.player.stallTimer) {
    clearInterval(state.player.stallTimer);
    state.player.stallTimer = null;
  }
  if (state.player.hudTimer) {
    clearTimeout(state.player.hudTimer);
    state.player.hudTimer = null;
  }
  if (state.player.initialLoadTimer) {
    clearTimeout(state.player.initialLoadTimer);
    state.player.initialLoadTimer = null;
  }
  if (state.player.hlsInstance) {
    try {
      state.player.hlsInstance.destroy();
    } catch {}
    state.player.hlsInstance = null;
  }
  if (state.player.dashInstance) {
    try {
      state.player.dashInstance.reset();
    } catch {}
    state.player.dashInstance = null;
  }
  const vid = $("#animeVideo");
  if (vid) {
    vid.onerror = null;
    vid.onloadedmetadata = null;
    vid.oncanplay = null;
    vid.onended = null;
    vid.pause();
    vid.removeAttribute("src");
    vid.load();
  }
}

function wakePlayerHud() {
  const overlay = $("#playerOverlay");
  if (!overlay) return;
  overlay.classList.remove("hud-hidden");
  clearTimeout(state.player.hudTimer);
  const video = $("#animeVideo");
  const shouldAutoHide =
    video &&
    !video.paused &&
    !video.ended &&
    !state.player.isBuffering &&
    !state.player.openMenu &&
    state.player.status !== "error";
  if (shouldAutoHide) {
    state.player.hudTimer = setTimeout(() => {
      const ov = $("#playerOverlay");
      if (ov && !state.player.openMenu && !$("#animeVideo")?.paused) {
        ov.classList.add("hud-hidden");
      }
    }, 3500);
  }
}

function setPlayerBuffering(buffering) {
  state.player.isBuffering = buffering;
  const spinner = $("#playerSpinner");
  if (spinner) spinner.classList.toggle("hidden", !buffering);
  if (buffering && state.player.status === "connected") {
    setPlayerStatus("connecting", "Cargando buffer...");
  }
}

function attachSubtitlesToVideo(video) {
  if (!video) return;
  Array.from(video.querySelectorAll("track")).forEach((t) => t.remove());
  const subs = state.player.sources?.subtitleUrls || {};
  const entries = Object.entries(subs);
  const anime = findAnimeById(state.player.animeId);
  const episodeId = `${state.player.animeId}_s${state.player.seasonNumber}_e${state.player.episodeNumber}`;

  const tracksToAdd =
    entries.length > 0
      ? entries.map(([lang, rawUrl]) => {
          if (rawUrl.startsWith("animeverse://")) {
            return [
              lang,
              `/api/subtitles/sample/${encodeURIComponent(episodeId)}.vtt?lang=${encodeURIComponent(
                lang
              )}&title=${encodeURIComponent(anime?.title || episodeId)}`
            ];
          }
          if (/^https?:\/\//i.test(rawUrl)) {
            return [lang, `/api/subtitles/fetch?url=${encodeURIComponent(rawUrl)}`];
          }
          return [lang, rawUrl];
        })
      : [
          [
            "Español",
            `/api/subtitles/sample/${encodeURIComponent(episodeId)}.vtt?lang=es&title=${encodeURIComponent(
              anime?.title || episodeId
            )}`
          ]
        ];

  tracksToAdd.forEach(([label, src], idx) => {
    const tr = document.createElement("track");
    tr.kind = "subtitles";
    tr.label = label;
    tr.srclang = label.toLowerCase().includes("ing") ? "en" : "es";
    tr.src = src;
    if (idx === 0 && state.player.subtitlesOn) tr.default = true;
    video.appendChild(tr);
  });

  setTimeout(() => {
    const textTracks = video.textTracks;
    for (let i = 0; i < textTracks.length; i++) {
      textTracks[i].mode = state.player.subtitlesOn && i === 0 ? "showing" : "disabled";
    }
  }, 150);
}

function closeAllPlayerPopovers() {
  state.player.openMenu = null;
  $("#audioMenuPopover")?.classList.add("hidden");
  $("#speedMenuPopover")?.classList.add("hidden");
  $("#qualityMenuPopover")?.classList.add("hidden");
}

function togglePlayerMenu(menuName) {
  const wasOpen = state.player.openMenu === menuName;
  closeAllPlayerPopovers();
  if (wasOpen) {
    wakePlayerHud();
    return;
  }
  state.player.openMenu = menuName;
  wakePlayerHud();

  if (menuName === "speed") {
    const pop = $("#speedMenuPopover");
    if (!pop) return;
    const speeds = [0.5, 0.75, 1, 1.25, 1.5, 2];
    pop.innerHTML = speeds
      .map(
        (s) =>
          `<button class="player-menu-item ${Math.abs(state.player.playbackSpeed - s) < 0.01 ? "active" : ""}" data-set-speed="${s}">${
            s === 1 ? "1x (Normal)" : `${s}x`
          }</button>`
      )
      .join("");
    pop.classList.remove("hidden");
  } else if (menuName === "quality") {
    const pop = $("#qualityMenuPopover");
    if (!pop) return;
    const opts = state.player.qualityOptions.length
      ? state.player.qualityOptions
      : [{ label: "Auto", index: -1 }];
    pop.innerHTML = opts
      .map(
        (q) =>
          `<button class="player-menu-item ${state.player.preferredQuality === q.label ? "active" : ""}" data-set-quality-index="${q.index}" data-set-quality-label="${esc(q.label)}">${esc(q.label)}</button>`
      )
      .join("");
    pop.classList.remove("hidden");
  } else if (menuName === "audio") {
    const pop = $("#audioMenuPopover");
    if (!pop) return;
    const anime = findAnimeById(state.player.animeId);
    const tracks = state.player.audioTracks.length
      ? state.player.audioTracks
      : (anime?.languages || ["Español Latino", "Japonés"]).map((l, i) => ({ label: l, index: i }));
    pop.innerHTML = tracks
      .map(
        (t) =>
          `<button class="player-menu-item ${state.player.preferredAudio === t.label ? "active" : ""}" data-set-audio-index="${t.index}" data-set-audio-label="${esc(t.label)}">${esc(t.label)}</button>`
      )
      .join("");
    pop.classList.remove("hidden");
  }
}

function attachPlayerOverlayEvents() {
  const shell = $("#videoShell");
  const video = $("#animeVideo");
  const seekRange = $("#seekRange");
  const volRange = $("#volumeRange");
  if (!shell || !video) return;

  shell.addEventListener("mousemove", wakePlayerHud);
  shell.addEventListener("touchstart", (e) => {
    if (e.target === video) {
      const ov = $("#playerOverlay");
      if (ov?.classList.contains("hud-hidden")) wakePlayerHud();
      else ov?.classList.add("hud-hidden");
    } else {
      wakePlayerHud();
    }
  }, { passive: true });
  video.addEventListener("click", () => {
    const ov = $("#playerOverlay");
    if (ov?.classList.contains("hud-hidden")) wakePlayerHud();
    else {
      if (video.paused) video.play().catch(() => {});
      else video.pause();
      wakePlayerHud();
    }
  });

  $("#playPauseBtn")?.addEventListener("click", () => {
    if (video.paused) video.play().catch(() => {});
    else video.pause();
    wakePlayerHud();
  });

  $("#rewind10Btn")?.addEventListener("click", () => {
    const inc = Number(state.customization.seekIncrementSeconds || 10);
    video.currentTime = Math.max(0, (video.currentTime || 0) - inc);
    wakePlayerHud();
  });

  $("#forward10Btn")?.addEventListener("click", () => {
    const inc = Number(state.customization.seekIncrementSeconds || 10);
    const dur = Number.isFinite(video.duration) ? video.duration : Infinity;
    video.currentTime = Math.min(dur, (video.currentTime || 0) + inc);
    wakePlayerHud();
  });

  $("#muteBtn")?.addEventListener("click", () => {
    video.muted = !video.muted;
    $("#muteBtn").textContent = video.muted || video.volume === 0 ? "🔇" : "🔊";
    wakePlayerHud();
  });

  volRange?.addEventListener("input", () => {
    video.volume = Number(volRange.value);
    video.muted = video.volume === 0;
    $("#muteBtn").textContent = video.muted ? "🔇" : "🔊";
    wakePlayerHud();
  });

  seekRange?.addEventListener("input", () => {
    if (Number.isFinite(video.duration) && video.duration > 0) {
      video.currentTime = (Number(seekRange.value) / 1000) * video.duration;
    }
    wakePlayerHud();
  });

  $("#subtitlesBtn")?.addEventListener("click", () => {
    state.player.subtitlesOn = !state.player.subtitlesOn;
    $("#subtitlesBtn").textContent = state.player.subtitlesOn ? "SUB ON" : "SUB OFF";
    const tracks = video.textTracks;
    for (let i = 0; i < tracks.length; i++) {
      tracks[i].mode = state.player.subtitlesOn && i === 0 ? "showing" : "disabled";
    }
    syncPlaybackPreferencesToCloud(video);
    wakePlayerHud();
  });

  $("#speedMenuBtn")?.addEventListener("click", (e) => {
    e.stopPropagation();
    togglePlayerMenu("speed");
  });
  $("#qualityMenuBtn")?.addEventListener("click", (e) => {
    e.stopPropagation();
    togglePlayerMenu("quality");
  });
  $("#audioMenuBtn")?.addEventListener("click", (e) => {
    e.stopPropagation();
    togglePlayerMenu("audio");
  });

  $("#fullscreenBtn")?.addEventListener("click", async () => {
    try {
      if (document.fullscreenElement) {
        await document.exitFullscreen();
        shell.classList.remove("pseudo-fullscreen");
      } else if (shell.requestFullscreen) {
        await shell.requestFullscreen();
      } else {
        shell.classList.toggle("pseudo-fullscreen");
      }
    } catch {
      shell.classList.toggle("pseudo-fullscreen");
    }
    wakePlayerHud();
  });

  $("#diagnosticsToggleBtn")?.addEventListener("click", () => {
    const box = $("#playerDiagnosticsBox");
    box?.classList.toggle("hidden");
    refreshDiagnosticsUi();
    wakePlayerHud();
  });

  $("#retryPlaybackBtn")?.addEventListener("click", () => {
    state.player.activeUrlIndex = 0;
    state.player.retryAttemptOnUrl = 0;
    state.player.stallRetryCount = 0;
    state.player.triedServers = null;
    fetchAndAttachServerSources(true);
  });

  $("#switchFallbackServerBtn")?.addEventListener("click", () => {
    const nextServer = state.player.selectedServer === "zeus" ? "dark" : "zeus";
    selectPlaybackServer(nextServer);
  });

  video.addEventListener("play", () => {
    $("#playPauseBtn").textContent = "⏸";
    setPlayerBuffering(false);
    wakePlayerHud();
  });
  video.addEventListener("pause", () => {
    $("#playPauseBtn").textContent = "▶";
    persistWatchProgress(video, false);
    wakePlayerHud();
  });
  video.addEventListener("waiting", () => setPlayerBuffering(true));
  video.addEventListener("playing", () => {
    setPlayerBuffering(false);
    setPlayerStatus("connected", `${state.player.selectedServer.toUpperCase()} · Conectado`);
  });
  video.addEventListener("timeupdate", () => {
    const dur = Number.isFinite(video.duration) ? video.duration : 0;
    const cur = video.currentTime || 0;
    if ($("#playerCurrentTime")) $("#playerCurrentTime").textContent = formatSeconds(cur);
    if ($("#playerDurationTime")) $("#playerDurationTime").textContent = formatSeconds(dur);
    if (seekRange && dur > 0) seekRange.value = String(Math.round((cur / dur) * 1000));
    if ($("#bufferBar") && dur > 0 && video.buffered.length > 0) {
      const bufEnd = video.buffered.end(video.buffered.length - 1);
      $("#bufferBar").style.width = `${Math.min(100, Math.round((bufEnd / dur) * 100))}%`;
    }
  });
}

async function startPlaybackSession(animeId, seasonNumber, episodeNumber) {
  cleanupPlayerMedia();
  const p = state.player;
  p.animeId = animeId;
  p.seasonNumber = seasonNumber;
  p.episodeNumber = episodeNumber;
  p.activeUrlIndex = 0;
  p.retryAttemptOnUrl = 0;
  p.stallRetryCount = 0;
  p.triedServers = null;
  p.diagnostics = [];

  if (p.selectedServer === "omega" && !state.membership.active) {
    p.selectedServer = "zeus";
  }

  // Resume timestamp from Firestore watchHistory
  const historyDocId = `${animeId}_s${seasonNumber}_e${episodeNumber}`;
  const hist = state.watchHistory.get(historyDocId);
  if (hist && !hist.completed && hist.positionMs > 4000) {
    p.pendingSeekSeconds = Math.floor(hist.positionMs / 1000);
  } else {
    p.pendingSeekSeconds = 0;
  }

  await fetchAndAttachServerSources(false);
}

async function fetchAndAttachServerSources(forceRefresh = false) {
  const p = state.player;
  const sessionGen = p.loadGeneration;
  const anime = findAnimeById(p.animeId);
  setPlayerStatus("connecting", `Buscando fuentes autorizadas en ${p.selectedServer.toUpperCase()}...`);
  appendPlayerDiagnostic(`Resolviendo fuentes para ${p.animeId} T${p.seasonNumber}E${p.episodeNumber} (${p.selectedServer})`);

  const headers = {};
  if (state.user) {
    state.idToken = await state.user.getIdToken();
    headers.Authorization = `Bearer ${state.idToken}`;
  }

  const apiUrl = `/api/sources/resolve?animeId=${encodeURIComponent(p.animeId)}&season=${p.seasonNumber}&episode=${
    p.episodeNumber
  }&title=${encodeURIComponent(anime?.title || "")}&server=${encodeURIComponent(p.selectedServer)}${
    forceRefresh ? "&refresh=1" : ""
  }`;

  try {
    const resp = await fetch(apiUrl, { headers });
    const data = await resp.json();
    if (p.loadGeneration !== sessionGen) return;

    if (resp.status === 403 && data.error === "MEMBERSHIP_REQUIRED") {
      p.selectedServer = "zeus";
      saveRememberedServer(state.user?.uid, "zeus");
      openModal("omegaModal");
      return fetchAndAttachServerSources(forceRefresh);
    }

    p.sources = data;
    if (!data.available) {
      appendPlayerDiagnostic("Sin fuentes autorizadas disponibles");
      setPlayerStatus("error", MSG_EPISODE_UNAVAILABLE_IN_PLAYER);
      return;
    }

    playCurrentServerCandidate();
  } catch (err) {
    appendPlayerDiagnostic(`Error consultando fuentes: ${err?.message || "red"}`);
    setPlayerStatus("error", MSG_EPISODE_UNAVAILABLE_IN_PLAYER);
  }
}

function getUrlsForSelectedServer() {
  const p = state.player;
  if (!p.sources) return [];
  if (p.selectedServer === "omega") return p.sources.omega || [];
  if (p.selectedServer === "dark") return p.sources.dark || [];
  return p.sources.zeus || [];
}

function playCurrentServerCandidate() {
  const video = $("#animeVideo");
  const placeholder = $("#videoPlaceholder");
  if (!video) return;

  const p = state.player;
  const urls = getUrlsForSelectedServer();
  const url = urls[p.activeUrlIndex];

  if (!url) {
    // Auto-failover ZEUS -> DARK, DARK -> ZEUS, or OMEGA -> ZEUS
    if (p.selectedServer === "zeus" && (p.sources?.dark || []).length > 0 && !p.triedServers?.has("dark")) {
      p.triedServers = p.triedServers || new Set(["zeus"]);
      p.triedServers.add("dark");
      p.selectedServer = "dark";
      p.activeUrlIndex = 0;
      p.retryAttemptOnUrl = 0;
      setPlayerStatus("backup", "ZEUS sin respuesta · Conmutado a DARK");
      appendPlayerDiagnostic("Failover automático ZEUS -> DARK");
      updateServerButtonsUi();
      return playCurrentServerCandidate();
    }
    if (p.selectedServer === "dark" && (p.sources?.zeus || []).length > 0 && !p.triedServers?.has("zeus")) {
      p.triedServers = p.triedServers || new Set(["dark"]);
      p.triedServers.add("zeus");
      p.selectedServer = "zeus";
      p.activeUrlIndex = 0;
      p.retryAttemptOnUrl = 0;
      setPlayerStatus("backup", "DARK sin respuesta · Conmutado a ZEUS");
      appendPlayerDiagnostic("Failover automático DARK -> ZEUS");
      updateServerButtonsUi();
      return playCurrentServerCandidate();
    }
    if (p.selectedServer === "omega" && (p.sources?.zeus || []).length > 0) {
      p.triedServers = new Set(["omega", "zeus"]);
      p.selectedServer = "zeus";
      p.activeUrlIndex = 0;
      p.retryAttemptOnUrl = 0;
      setPlayerStatus("backup", "Recuperación automática · Conmutado a ZEUS");
      appendPlayerDiagnostic("Failover automático OMEGA -> ZEUS");
      updateServerButtonsUi();
      return playCurrentServerCandidate();
    }
    p.triedServers = null;
    setPlayerBuffering(false);
    setPlayerStatus("error", MSG_EPISODE_UNAVAILABLE_IN_PLAYER);
    if (placeholder) placeholder.classList.remove("hidden");
    $("#playerErrorActions")?.classList.remove("hidden");
    return;
  }

  p.triedServers = p.triedServers || new Set([p.selectedServer]);
  cleanupPlayerMedia();
  const gen = p.loadGeneration;
  video.removeAttribute("crossorigin");

  if (placeholder) placeholder.classList.add("hidden");
  $("#playerErrorActions")?.classList.add("hidden");
  setPlayerBuffering(true);

  p.activeFormat = detectWebFormat(url);
  if ($("#playerFormatBadge")) $("#playerFormatBadge").textContent = p.activeFormat;
  appendPlayerDiagnostic(`Cargando ${p.activeFormat} (#${p.activeUrlIndex + 1}) en ${p.selectedServer.toUpperCase()}`);

  const label =
    p.selectedServer === "omega"
      ? "👑 OMEGA · Máxima calidad"
      : p.selectedServer === "dark"
      ? "🌑 DARK · Alternativo activo"
      : "⚡ ZEUS · Estándar conectado";
  setPlayerStatus("connecting", `${label} (cargando...)`);

  let settled = false;
  const onReadySeekAndPlay = () => {
    if (p.loadGeneration !== gen || settled) return;
    settled = true;
    clearTimeout(p.initialLoadTimer);
    p.initialLoadTimer = null;
    setPlayerBuffering(false);
    video.playbackRate = p.playbackSpeed || 1;
    if (p.pendingSeekSeconds > 0 && Number.isFinite(video.duration) && p.pendingSeekSeconds < video.duration - 2) {
      video.currentTime = p.pendingSeekSeconds;
      p.pendingSeekSeconds = 0;
    }
    setPlayerStatus("connected", label);
    const playPromise = video.play();
    if (playPromise && typeof playPromise.catch === "function") {
      playPromise.catch((err) => {
        if (p.loadGeneration !== gen) return;
        if (err?.name === "NotAllowedError") {
          setPlayerBuffering(false);
          setPlayerStatus("connected", `${label} · Tocá ▶`);
          wakePlayerHud();
        }
      });
    }
    wakePlayerHud();
  };

  p.initialLoadTimer = setTimeout(() => {
    if (p.loadGeneration === gen && !settled) {
      handleVideoError("LOAD_TIMEOUT", gen);
    }
  }, 15000);

  video.onerror = () => {
    const code = video.error?.code ? `_${video.error.code}` : "";
    handleVideoError(`MEDIA_ELEMENT_ERROR${code}`, gen);
  };
  video.onended = () => {
    if (p.loadGeneration !== gen) return;
    persistWatchProgress(video, true);
    const anime = findAnimeById(p.animeId);
    const eps = getEpisodesForAnime(anime);
    const curIdx = eps.findIndex((e) => e.seasonNumber === p.seasonNumber && e.episodeNumber === p.episodeNumber);
    if (curIdx >= 0 && curIdx + 1 < eps.length) {
      const next = eps[curIdx + 1];
      navigate(`/ver/${p.animeId}/${next.seasonNumber}/${next.episodeNumber}`);
    }
  };

  attachSubtitlesToVideo(video);
  p.qualityOptions = [{ label: "Auto", index: -1 }];
  p.audioTracks = [];

  const lowerUrl = url.toLowerCase();
  if (lowerUrl.includes(".m3u8")) {
    if (window.Hls && window.Hls.isSupported()) {
      const hls = new window.Hls({
        capLevelToPlayerSize: p.selectedServer !== "omega",
        startLevel: p.selectedServer === "omega" ? -1 : 0
      });
      p.hlsInstance = hls;
      hls.loadSource(url);
      hls.attachMedia(video);
      hls.on(window.Hls.Events.MANIFEST_PARSED, () => {
        if (p.loadGeneration !== gen) return;
        if (hls.levels?.length) {
          p.qualityOptions = [
            { label: "Auto", index: -1 },
            ...hls.levels.map((lv, idx) => ({ label: lv.height ? `${lv.height}p` : `Nivel ${idx + 1}`, index: idx }))
          ];
        }
        if (hls.audioTracks?.length) {
          p.audioTracks = hls.audioTracks.map((t, idx) => ({ label: t.name || t.lang || `Audio ${idx + 1}`, index: idx }));
        }
        if (p.selectedServer === "omega" && hls.levels?.length > 1) {
          hls.currentLevel = hls.levels.length - 1;
        }
        onReadySeekAndPlay();
      });
      hls.on(window.Hls.Events.ERROR, (_evt, data) => {
        if (data?.fatal) handleVideoError(data.details || "HLS_FATAL", gen);
      });
    } else if (video.canPlayType("application/vnd.apple.mpegurl")) {
      video.src = url;
      video.onloadedmetadata = onReadySeekAndPlay;
      video.oncanplay = onReadySeekAndPlay;
      if (video.readyState >= 1) onReadySeekAndPlay();
    } else {
      handleVideoError("HLS_UNSUPPORTED", gen);
      return;
    }
  } else if (lowerUrl.includes(".mpd")) {
    if (window.dashjs) {
      const dash = window.dashjs.MediaPlayer().create();
      p.dashInstance = dash;
      dash.initialize(video, url, true);
      dash.on(window.dashjs.MediaPlayer.events.STREAM_INITIALIZED, () => {
        if (p.loadGeneration !== gen) return;
        const bitrates = dash.getBitrateInfoListFor("video") || [];
        p.qualityOptions = [
          { label: "Auto", index: -1 },
          ...bitrates.map((b, idx) => ({ label: b.height ? `${b.height}p` : `${Math.round((b.bitrate || 0) / 1000)}kbps`, index: idx }))
        ];
        const aTracks = dash.getTracksFor("audio") || [];
        if (aTracks.length) {
          p.audioTracks = aTracks.map((t, idx) => ({ label: t.lang || `Audio ${idx + 1}`, index: idx }));
        }
        onReadySeekAndPlay();
      });
      dash.on(window.dashjs.MediaPlayer.events.ERROR, (err) => {
        handleVideoError(err?.error?.message || "DASH_ERROR", gen);
      });
    } else {
      handleVideoError("DASH_UNSUPPORTED", gen);
      return;
    }
  } else {
    video.src = url;
    video.onloadedmetadata = onReadySeekAndPlay;
    video.oncanplay = onReadySeekAndPlay;
    if (video.readyState >= 1) onReadySeekAndPlay();
  }

  // Stall watchdog + progress continuity timer
  p.lastObservedTime = -1;
  p.stalledMs = 0;
  p.stallTimer = setInterval(() => {
    if (p.loadGeneration !== gen) return;
    if (!video || video.paused || video.ended || p.status === "error") {
      p.stalledMs = 0;
      return;
    }
    const curT = video.currentTime || 0;
    if (Math.abs(curT - p.lastObservedTime) < 0.05) {
      p.stalledMs += 1000;
      if (p.stalledMs >= 12000) {
        p.stalledMs = 0;
        if (p.stallRetryCount < 1) {
          p.stallRetryCount += 1;
          appendPlayerDiagnostic("Watchdog: buffer estancado >12s, reintentando...");
          p.pendingSeekSeconds = curT;
          playCurrentServerCandidate();
        } else {
          p.stallRetryCount = 0;
          handleVideoError("STALL_TIMEOUT", gen);
        }
      }
    } else {
      p.stalledMs = 0;
      p.stallRetryCount = 0;
    }
    p.lastObservedTime = curT;
  }, 1000);

  p.saveTimer = setInterval(() => {
    if (p.loadGeneration !== gen) return;
    if (!video.paused && !video.ended) {
      persistWatchProgress(video, false);
      syncPlaybackPreferencesToCloud(video);
    }
  }, 5000);
}

function handleVideoError(reason = "PLAYBACK_ERROR", sourceGen = state.player.loadGeneration) {
  const p = state.player;
  if (sourceGen !== p.loadGeneration) return;
  clearTimeout(p.initialLoadTimer);
  p.initialLoadTimer = null;
  appendPlayerDiagnostic(`Fallo en stream (${reason})`);

  // Automatic 1-time retry on transient load/network errors before moving to next URL
  const isTransient = !String(reason).includes("UNSUPPORTED");
  if (isTransient && (p.retryAttemptOnUrl || 0) < 1 && getUrlsForSelectedServer()[p.activeUrlIndex]) {
    p.retryAttemptOnUrl = (p.retryAttemptOnUrl || 0) + 1;
    setPlayerStatus("backup", "Reintentando conexión automáticamente...");
    appendPlayerDiagnostic("Reintento automático #1 en la misma fuente...");
    setTimeout(() => {
      if (p.loadGeneration === sourceGen) playCurrentServerCandidate();
    }, 600);
    return;
  }

  p.retryAttemptOnUrl = 0;
  p.activeUrlIndex += 1;
  const urls = getUrlsForSelectedServer();
  if (p.activeUrlIndex < urls.length) {
    setPlayerStatus("backup", "Probando fuente alternativa...");
  }
  playCurrentServerCandidate();
}

async function selectPlaybackServer(server) {
  const p = state.player;
  const video = $("#animeVideo");
  if (video && Number.isFinite(video.currentTime) && video.currentTime > 1) {
    p.pendingSeekSeconds = video.currentTime;
  }

  if (server === "omega") {
    if (!state.user) {
      openModal("authModal");
      return;
    }
    // Strict server-side membership check before switching to OMEGA
    try {
      const token = await state.user.getIdToken(true);
      const resp = await fetch("/api/membership/status", {
        headers: { Authorization: `Bearer ${token}` }
      });
      const status = await resp.json();
      if (!resp.ok || status.active !== true) {
        state.membership.active = false;
        openModal("omegaModal");
        return;
      }
      state.membership = { ...state.membership, ...status };
    } catch {
      openModal("omegaModal");
      return;
    }
  }

  p.selectedServer = server;
  p.activeUrlIndex = 0;
  p.retryAttemptOnUrl = 0;
  p.stallRetryCount = 0;
  p.triedServers = null;
  saveRememberedServer(state.user?.uid, server);
  syncPlaybackPreferencesToCloud(video);
  updateServerButtonsUi();
  await fetchAndAttachServerSources();
}

function updateServerButtonsUi() {
  const s = state.player.selectedServer;
  $("#serverBtnZeus")?.classList.toggle("active", s === "zeus");
  $("#serverBtnDark")?.classList.toggle("active", s === "dark");
  $("#serverBtnOmega")?.classList.toggle("active", s === "omega");
}

function setPlayerStatus(status, message) {
  state.player.status = status;
  state.player.statusMessage = message;
  const pill = $("#serverStatusPill");
  if (pill) {
    pill.textContent = message;
    pill.className = `status-pill ${status === "connected" ? "connected" : status === "backup" ? "backup" : status === "error" ? "error" : "connecting"}`;
  }
  const placeholderTitle = $("#placeholderTitle");
  if (placeholderTitle && (status === "error" || status === "connecting")) {
    placeholderTitle.textContent = status === "error" ? MSG_EPISODE_UNAVAILABLE_IN_PLAYER : message;
  }
  refreshDiagnosticsUi();
}

async function syncPlaybackPreferencesToCloud(video) {
  if (!state.user || !state.player.animeId) return;
  const anime = findAnimeById(state.player.animeId);
  const posMs = video && Number.isFinite(video.currentTime) ? Math.max(0, Math.floor(video.currentTime * 1000)) : 0;
  try {
    const prefRef = doc(state.db, "users", state.user.uid, "preferences", "playback");
    const existing = await getDoc(prefRef);
    const payload = {
      lastAnimeId: String(state.player.animeId).slice(0, 128),
      lastAnimeTitle: String(anime?.title || state.player.animeId).slice(0, 200),
      lastSeasonNumber: Math.max(1, Math.min(100, Number(state.player.seasonNumber || 1))),
      lastEpisodeNumber: Math.max(1, Math.min(10000, Number(state.player.episodeNumber || 1))),
      lastPositionMs: Math.min(86400000, posMs),
      lastServer: ["zeus", "dark", "omega"].includes(state.player.selectedServer) ? state.player.selectedServer : "zeus",
      preferredAudio: String(state.player.preferredAudio || "Español Latino").slice(0, 40),
      subtitlesOn: Boolean(state.player.subtitlesOn),
      playbackSpeed: Math.min(3.0, Math.max(0.25, Number(state.player.playbackSpeed || 1))),
      preferredQuality: String(state.player.preferredQuality || "Auto").slice(0, 30),
      updatedAt: serverTimestamp()
    };
    if (existing.exists()) {
      await updateDoc(prefRef, payload);
    } else {
      await setDoc(prefRef, { ...payload, createdAt: serverTimestamp() });
    }
  } catch {
    // Non-fatal sync
  }
}

async function persistWatchProgress(video, completed) {
  if (!state.user || !state.player.animeId) return;
  const uid = state.user.uid;
  const profId = state.activeProfileId || "principal";
  const anime = findAnimeById(state.player.animeId);
  const episodes = getEpisodesForAnime(anime);
  const ep = episodes.find(
    (e) => e.seasonNumber === state.player.seasonNumber && e.episodeNumber === state.player.episodeNumber
  );
  const historyId = `${state.player.animeId}_s${state.player.seasonNumber}_e${state.player.episodeNumber}`;
  const ref = doc(state.db, "users", uid, "profiles", profId, "watchHistory", historyId);

  const posMs = Math.max(0, Math.floor((video?.currentTime || 0) * 1000));
  const durMs = Math.max(posMs, Math.floor((video?.duration || ep?.durationSeconds || 1440) * 1000));

  try {
    const existing = state.watchHistory.get(historyId);
    if (existing) {
      await updateDoc(ref, {
        animeTitle: (anime?.title || state.player.animeId).slice(0, 200),
        coverUrl: (anime?.coverUrl || "").slice(0, 1000),
        seasonNumber: state.player.seasonNumber,
        episodeNumber: state.player.episodeNumber,
        episodeId: ep?.id || `s${state.player.seasonNumber}_e${state.player.episodeNumber}`,
        episodeTitle: (ep?.title || `Episodio ${state.player.episodeNumber}`).slice(0, 200),
        positionMs: posMs,
        durationMs: durMs,
        completed: Boolean(completed),
        audioLanguage: state.player.preferredAudio || "Español Latino",
        subtitlesOn: Boolean(state.player.subtitlesOn),
        updatedAt: serverTimestamp()
      });
    } else {
      await setDoc(ref, {
        animeId: state.player.animeId,
        animeTitle: (anime?.title || state.player.animeId).slice(0, 200),
        coverUrl: (anime?.coverUrl || "").slice(0, 1000),
        seasonNumber: state.player.seasonNumber,
        episodeNumber: state.player.episodeNumber,
        episodeId: ep?.id || `s${state.player.seasonNumber}_e${state.player.episodeNumber}`,
        episodeTitle: (ep?.title || `Episodio ${state.player.episodeNumber}`).slice(0, 200),
        positionMs: posMs,
        durationMs: durMs,
        completed: Boolean(completed),
        audioLanguage: state.player.preferredAudio || "Español Latino",
        subtitlesOn: Boolean(state.player.subtitlesOn),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
    }
  } catch {
    // Non-fatal telemetry write
  }
}

// --- User Mutations ---
async function toggleFavorite(animeId) {
  if (!state.user) return openModal("authModal");
  const anime = findAnimeById(animeId);
  if (!anime) return;
  const ref = doc(state.db, "users", state.user.uid, "profiles", state.activeProfileId, "favorites", animeId);
  try {
    if (state.favorites.has(animeId)) {
      await deleteDoc(ref);
      showToast("Quitado de favoritos");
    } else {
      await setDoc(ref, {
        animeId,
        title: String(anime.title || animeId).slice(0, 200),
        coverUrl: String(anime.coverUrl || "").slice(0, 1000),
        score: Number(anime.rating || 8.0),
        year: Math.min(2100, Math.max(1900, Math.round(Number(anime.year || 2024)))),
        genres: (anime.genres || ["Anime"]).slice(0, 10),
        totalEpisodes: Math.max(0, Math.round(Number(anime.episodesCount || 1))),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      showToast("Agregado a favoritos ♥");
    }
  } catch (err) {
    showToast(err?.message || "No se pudo actualizar favoritos");
  }
}

async function createCustomList(name) {
  if (!state.user || !name) return;
  try {
    const listId = `list_${Date.now()}`;
    await setDoc(doc(state.db, "users", state.user.uid, "profiles", state.activeProfileId, "lists", listId), {
      name: name.slice(0, 40),
      description: "Lista creada desde AnimeVerse Web",
      animeIds: [],
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    showToast(`Lista "${name}" creada`);
  } catch (err) {
    showToast(err?.message || "No se pudo crear la lista");
  }
}

async function addAnimeToFirstOrNewList(animeId) {
  if (!state.user) return openModal("authModal");
  try {
    let target = state.customLists[0];
    if (!target) {
      await createCustomList("Mi Lista");
      showToast("Lista creada. Tocá nuevamente para añadir.");
      return;
    }
    const ref = doc(state.db, "users", state.user.uid, "profiles", state.activeProfileId, "lists", target.id);
    const nextIds = Array.from(new Set([...(target.animeIds || []), animeId])).slice(0, 100);
    await updateDoc(ref, {
      name: target.name,
      description: target.description || "",
      animeIds: nextIds,
      updatedAt: serverTimestamp()
    });
    showToast(`Agregado a "${target.name}"`);
  } catch (err) {
    showToast(err?.message || "Error al actualizar tu lista");
  }
}

async function activateOrCancelMembership(activate) {
  if (!state.user) return openModal("authModal");
  try {
    const token = await state.user.getIdToken(true);
    const endpoint = activate ? "/api/membership/activate" : "/api/membership/cancel";
    const resp = await fetch(endpoint, {
      method: "POST",
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        paymentLabel: activate ? "AnimeVerse Plus Web ($2.000 ARS/mes)" : "Plan Gratuito"
      })
    });
    const data = await resp.json();
    if (!resp.ok) {
      showToast(data.message || "Error actualizando membresía");
      return;
    }
    state.membership = {
      active: Boolean(data.active),
      planId: data.planId,
      planName: data.planName,
      priceArs: data.priceArs,
      expiresAt: data.expiresAt ? Date.parse(data.expiresAt) : null
    };
    showToast(activate ? "¡AnimeVerse Plus activado! Servidor OMEGA desbloqueado 👑" : "Membresía cancelada");
    renderRoute();
  } catch (err) {
    showToast(err?.message || "Error de conexión con el servidor");
  }
}

async function saveCustomizationToCloud() {
  if (!state.user || !state.membership.active) {
    openModal("omegaModal");
    return;
  }
  try {
    const ref = doc(state.db, "users", state.user.uid, "preferences", "customization");
    const existing = await getDoc(ref);
    const payload = {
      themeKey: state.customization.themeKey || "cyber_violet",
      backgroundStyle: state.customization.backgroundStyle || "void",
      cardShapeStyle: state.customization.cardShapeStyle || "rounded",
      gridColumnsMode: state.customization.gridColumnsMode || "auto",
      neonGlowEnabled: Boolean(state.customization.neonGlowEnabled),
      seekIncrementSeconds: Number(state.customization.seekIncrementSeconds || 10),
      customBadge: String($("#customBadgeInput")?.value || "STREAMING NEXUS").slice(0, 30),
      showWeeklyPick: Boolean(state.customization.showWeeklyPick),
      showGenresStrip: Boolean(state.customization.showGenresStrip),
      updatedAt: serverTimestamp()
    };
    if (existing.exists()) {
      await updateDoc(ref, payload);
    } else {
      await setDoc(ref, { ...payload, createdAt: serverTimestamp() });
    }
    applyThemeCustomization();
    showToast("Estilo guardado y sincronizado con Android ★");
  } catch (err) {
    showToast(err?.message || "No se pudo guardar la personalización");
  }
}

// --- Event Delegation ---
function bindGlobalEvents() {
  // SPA Links
  document.addEventListener("click", (e) => {
    const linkEl = e.target.closest("[data-link]");
    if (linkEl) {
      e.preventDefault();
      navigate(linkEl.getAttribute("data-link"));
      return;
    }

    const closeModalId = e.target.closest("[data-close-modal]")?.getAttribute("data-close-modal");
    if (closeModalId) {
      closeModal(closeModalId);
      return;
    }

    const playEl = e.target.closest("[data-play-anime]");
    if (playEl) {
      const id = playEl.getAttribute("data-play-anime");
      const s = playEl.getAttribute("data-season") || "1";
      const ep = playEl.getAttribute("data-episode") || "1";
      navigate(`/ver/${id}/${s}/${ep}`);
      return;
    }

    const animeEl = e.target.closest("[data-open-anime]");
    if (animeEl) {
      navigate(`/anime/${animeEl.getAttribute("data-open-anime")}`);
      return;
    }

    const quickSearch = e.target.closest("[data-quick-search]")?.getAttribute("data-quick-search");
    if (quickSearch) {
      $("#navSearchInput").value = quickSearch;
      runCatalogSearch(quickSearch).then(() => navigate("/catalogo"));
      return;
    }

    const homeGenre = e.target.closest("[data-home-genre]")?.getAttribute("data-home-genre");
    if (homeGenre) {
      state.selectedGenre = homeGenre;
      state.searchResults = null;
      navigate("/catalogo");
      return;
    }

    const genreFilter = e.target.closest("[data-genre-filter]")?.getAttribute("data-genre-filter");
    if (genreFilter) {
      state.selectedGenre = genreFilter;
      renderRoute();
      return;
    }

    const catFilter = e.target.closest("[data-cat-filter]")?.getAttribute("data-cat-filter");
    if (catFilter) {
      state.selectedCategory = catFilter;
      renderRoute();
      return;
    }

    const speedBtn = e.target.closest("[data-set-speed]");
    if (speedBtn) {
      const spd = Number(speedBtn.getAttribute("data-set-speed") || 1);
      state.player.playbackSpeed = spd;
      const vid = $("#animeVideo");
      if (vid) vid.playbackRate = spd;
      if ($("#speedMenuBtn")) $("#speedMenuBtn").textContent = `${spd}x`;
      closeAllPlayerPopovers();
      syncPlaybackPreferencesToCloud(vid);
      wakePlayerHud();
      return;
    }

    const qBtn = e.target.closest("[data-set-quality-index]");
    if (qBtn) {
      const qIdx = Number(qBtn.getAttribute("data-set-quality-index"));
      const qLabel = qBtn.getAttribute("data-set-quality-label") || "Auto";
      state.player.preferredQuality = qLabel;
      if ($("#qualityMenuBtn")) $("#qualityMenuBtn").textContent = qLabel;
      if (state.player.hlsInstance) {
        state.player.hlsInstance.currentLevel = qIdx;
      } else if (state.player.dashInstance) {
        if (qIdx < 0) {
          state.player.dashInstance.updateSettings({ streaming: { abr: { autoSwitchBitrate: { video: true } } } });
        } else {
          state.player.dashInstance.updateSettings({ streaming: { abr: { autoSwitchBitrate: { video: false } } } });
          state.player.dashInstance.setQualityFor("video", qIdx);
        }
      }
      closeAllPlayerPopovers();
      syncPlaybackPreferencesToCloud($("#animeVideo"));
      wakePlayerHud();
      return;
    }

    const aBtn = e.target.closest("[data-set-audio-index]");
    if (aBtn) {
      const aIdx = Number(aBtn.getAttribute("data-set-audio-index"));
      const aLabel = aBtn.getAttribute("data-set-audio-label") || "Español Latino";
      state.player.preferredAudio = aLabel;
      if (state.player.hlsInstance && state.player.hlsInstance.audioTracks?.length > aIdx) {
        state.player.hlsInstance.audioTrack = aIdx;
      } else if (state.player.dashInstance) {
        const tracks = state.player.dashInstance.getTracksFor("audio") || [];
        if (tracks[aIdx]) state.player.dashInstance.setCurrentTrack(tracks[aIdx]);
      }
      closeAllPlayerPopovers();
      syncPlaybackPreferencesToCloud($("#animeVideo"));
      wakePlayerHud();
      return;
    }

    if (!e.target.closest(".player-menu-wrap") && state.player.openMenu) {
      closeAllPlayerPopovers();
    }

    const serverSelect = e.target.closest("[data-select-server]")?.getAttribute("data-select-server");
    if (serverSelect) {
      selectPlaybackServer(serverSelect);
      return;
    }

    if (e.target.id === "toggleFavoriteBtn") {
      toggleFavorite(e.target.getAttribute("data-anime-id"));
      return;
    }

    if (e.target.id === "addToListPromptBtn") {
      addAnimeToFirstOrNewList(e.target.getAttribute("data-anime-id"));
      return;
    }

    if (e.target.id === "resetCatalogFiltersBtn") {
      state.selectedGenre = "Todos";
      state.selectedCategory = "Todo";
      state.searchResults = null;
      state.catalogPageSize = 24;
      renderRoute();
      return;
    }

    if (e.target.id === "loadMoreCatalogBtn") {
      state.catalogPageSize += 24;
      renderRoute();
      return;
    }

    if (e.target.id === "refreshDiagnosticsBtn") {
      runWebAdminDiagnostics();
      return;
    }

    if (e.target.id === "libraryAuthBtn") {
      openModal("authModal");
      return;
    }

    if (e.target.id === "createListPromptBtn") {
      const name = window.prompt("Nombre de tu nueva lista:");
      if (name && name.trim()) createCustomList(name.trim());
      return;
    }

    const delListId = e.target.closest("[data-delete-list]")?.getAttribute("data-delete-list");
    if (delListId && state.user) {
      deleteDoc(doc(state.db, "users", state.user.uid, "profiles", state.activeProfileId, "lists", delListId)).then(() =>
        showToast("Lista eliminada")
      );
      return;
    }

    if (e.target.id === "createProfileBtn" && state.user) {
      const name = window.prompt("Nombre del perfil:");
      if (name && name.trim()) {
        const pid = `prof_${Date.now()}`;
        setDoc(doc(state.db, "users", state.user.uid, "profiles", pid), {
          name: name.trim().slice(0, 30),
          avatarKey: "fox_spirit",
          maturityLevel: "teen",
          preferredAudio: "Español Latino",
          subtitlesOn: true,
          autoPlayNext: true,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        }).then(() => showToast("Perfil creado"));
      }
      return;
    }

    const switchPid = e.target.closest("[data-switch-profile]")?.getAttribute("data-switch-profile");
    if (switchPid && state.user) {
      updateDoc(doc(state.db, "users", state.user.uid), {
        activeProfileId: switchPid,
        updatedAt: serverTimestamp()
      }).then(() => showToast("Perfil cambiado"));
      return;
    }

    if (e.target.id === "signOutBtn" && state.auth) {
      signOut(state.auth).then(() => {
        showToast("Sesión cerrada");
        navigate("/");
      });
      return;
    }

    if (e.target.id === "activateMembershipBtn") {
      activateOrCancelMembership(true);
      return;
    }

    if (e.target.id === "cancelMembershipBtn") {
      activateOrCancelMembership(false);
      return;
    }

    const prefTheme = e.target.closest("[data-pref-theme]")?.getAttribute("data-pref-theme");
    if (prefTheme && state.membership.active) {
      state.customization.themeKey = prefTheme;
      applyThemeCustomization();
      renderRoute();
      return;
    }

    const prefBg = e.target.closest("[data-pref-bg]")?.getAttribute("data-pref-bg");
    if (prefBg && state.membership.active) {
      state.customization.backgroundStyle = prefBg;
      applyThemeCustomization();
      renderRoute();
      return;
    }

    if (e.target.id === "saveCustomizationBtn") {
      saveCustomizationToCloud();
      return;
    }
  });

  document.addEventListener("change", (e) => {
    if (e.target.id === "catalogSortSelect") {
      state.sortBy = e.target.value;
      renderRoute();
    }
  });

  document.addEventListener("submit", async (e) => {
    if (e.target.id === "adminPublishForm" && state.user && state.isAdmin) {
      e.preventDefault();
      const animeId = `adm_${Date.now()}`;
      const title = $("#admTitle").value.trim();
      const synopsis = $("#admSynopsis").value.trim();
      const coverUrl = $("#admCover").value.trim();
      const videoUrl = $("#admVideoUrl").value.trim();
      const year = Number($("#admYear").value || 2025);
      const genres = $("#admGenres")
        .value.split(",")
        .map((s) => s.trim())
        .filter(Boolean);

      await setDoc(doc(state.db, "animes", animeId), {
        title,
        synopsis,
        coverUrl,
        bannerUrl: coverUrl,
        genres: genres.length ? genres : ["Acción"],
        year,
        status: "Airing",
        seasonsCount: 1,
        episodesCount: 1,
        rating: 8.8,
        popularityRank: 1,
        languages: ["Español Latino", "Japonés"],
        featured: true,
        weeklyPick: true,
        premiere: true,
        createdBy: state.user.uid,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });

      await setDoc(doc(state.db, "animes", animeId, "episodes", "s1_e1"), {
        animeId,
        seasonNumber: 1,
        episodeNumber: 1,
        title: `${title} — Episodio 1`,
        synopsis,
        thumbnailUrl: coverUrl,
        durationSeconds: 1440,
        videoUrl,
        languages: ["Español Latino"],
        audioUrls: { "Español Latino": videoUrl },
        subtitleUrls: {},
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });

      showToast("Anime y episodio publicados en Firestore ★");
      navigate(`/anime/${animeId}`);
    }
  });

  // Search form
  $("#navSearchForm")?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const q = $("#navSearchInput")?.value?.trim() || "";
    state.searchQuery = q;
    await runCatalogSearch(q);
    navigate("/catalogo");
  });

  // Header controls
  $("#openAuthBtn")?.addEventListener("click", () => openModal("authModal"));
  $("#userChip")?.addEventListener("click", () => navigate("/perfiles"));
  $("#goMembershipFromModalBtn")?.addEventListener("click", () => {
    closeModal("omegaModal");
    navigate("/membresia");
  });

  // Auth modal flows
  $("#googleSignInBtn")?.addEventListener("click", async () => {
    const errEl = $("#authErrorMsg");
    errEl?.classList.add("hidden");
    try {
      const provider = new GoogleAuthProvider();
      await signInWithPopup(state.auth, provider);
      closeModal("authModal");
      showToast("¡Bienvenido a ANIMEVERSE!");
    } catch (err) {
      if (errEl) {
        errEl.textContent = err.message || "Error al iniciar con Google";
        errEl.classList.remove("hidden");
      }
    }
  });

  $("#emailAuthForm")?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const errEl = $("#authErrorMsg");
    errEl?.classList.add("hidden");
    try {
      await signInWithEmailAndPassword(state.auth, $("#authEmail").value.trim(), $("#authPassword").value);
      closeModal("authModal");
      showToast("Sesión iniciada");
    } catch (err) {
      if (errEl) {
        errEl.textContent = err.message || "Credenciales inválidas";
        errEl.classList.remove("hidden");
      }
    }
  });

  $("#registerEmailBtn")?.addEventListener("click", async () => {
    const errEl = $("#authErrorMsg");
    errEl?.classList.add("hidden");
    try {
      await createUserWithEmailAndPassword(state.auth, $("#authEmail").value.trim(), $("#authPassword").value);
      closeModal("authModal");
      showToast("Cuenta creada en ANIMEVERSE");
    } catch (err) {
      if (errEl) {
        errEl.textContent = err.message || "No se pudo crear la cuenta";
        errEl.classList.remove("hidden");
      }
    }
  });

  window.addEventListener("popstate", () => {
    state.player.mountedRouteKey = null;
    cleanupPlayerMedia();
    state.route = window.location.pathname || "/";
    updateNavActive();
    renderRoute();
  });
}

// --- Boot ---
async function boot() {
  bindGlobalEvents();
  updateNavActive();
  await Promise.all([loadFeaturedCatalog(), initFirebase()]);
  renderRoute();
}

boot();
