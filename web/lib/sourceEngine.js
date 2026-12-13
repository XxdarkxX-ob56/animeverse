export const FIREBASE_CONFIG = {
  apiKey: process.env.FIREBASE_WEB_API_KEY || "AIzaSyDhVQXFihSDiSnD_7dOI5KUmvbaT1tM0og",
  authDomain: "gen-lang-client-0744388091.firebaseapp.com",
  projectId: "gen-lang-client-0744388091",
  storageBucket: "gen-lang-client-0744388091.firebasestorage.app",
  messagingSenderId: "835373803245",
  appId: "1:835373803245:web:animeversecomar01",
  databaseId: "ai-studio-android-animever-d9450649-efb0-468c-b7da-dab0969ffa0a"
};

export const BOOTSTRAP_ADMIN_EMAIL = "aybaragustin510@gmail.com";

export const MSG_EPISODE_UNAVAILABLE_IN_PLAYER =
  "Este episodio todavía no está disponible en nuestro reproductor";
export const MSG_CONTENT_NOT_YET_AVAILABLE = MSG_EPISODE_UNAVAILABLE_IN_PLAYER;
export const MSG_REQUIRES_OFFICIAL_PLATFORM = MSG_EPISODE_UNAVAILABLE_IN_PLAYER;

const EXTERNAL_PLATFORM_HOSTS = new Map([
  ["crunchyroll.com", "Crunchyroll"],
  ["netflix.com", "Netflix"],
  ["primevideo.com", "Amazon Prime Video"],
  ["amazon.com", "Amazon Prime Video"],
  ["disneyplus.com", "Disney+"],
  ["max.com", "Max"],
  ["hbomax.com", "Max"],
  ["hulu.com", "Hulu"],
  ["hidive.com", "HIDIVE"],
  ["funimation.com", "Funimation"],
  ["starplus.com", "Star+"],
  ["paramountplus.com", "Paramount+"],
  ["tv.apple.com", "Apple TV+"],
  ["pluto.tv", "Pluto TV"],
  ["vix.com", "ViX"],
  ["anilist.co", "AniList"],
  ["myanimelist.net", "MyAnimeList"],
  ["tvmaze.com", "TVMaze"]
]);

const DIRECT_EXTS = [".mp4", ".m3u8", ".mpd", ".webm", ".mkv", ".mov", ".m4v", ".ts", ".ogg"];

const AUTHORIZED_CDN_HOSTS = [
  "archive.org",
  "upload.wikimedia.org",
  "download.blender.org",
  "media.w3.org",
  "devstreaming-cdn.apple.com",
  "test-streams.mux.dev",
  "demo.unified-streaming.com",
  "cdn.theoplayer.com",
  "dash.akamaized.net",
  "storage.googleapis.com",
  "firebasestorage.googleapis.com"
];

export const OPEN_STREAMS = {
  MUX_HLS: "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
  APPLE_MULTI_HLS: "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
  APPLE_16X9_HLS: "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9/bipbop_16x9_variant.m3u8",
  TOS_HLS: "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
  TOS_DASH: "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.mpd",
  ED_HLS: "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8",
  BBB_DASH: "https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd",
  SINTEL_MP4: "https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4",
  SINTEL_HD_MP4: "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4",
  TEARS_MP4: "https://archive.org/download/Tears-of-Steel/tears_of_steel_720p_512kb.mp4",
  ELEPHANTS_MP4: "https://archive.org/download/ElephantsDream/ed_hd_512kb.mp4",
  BUNNY_MP4: "https://archive.org/download/BigBuckBunny_328/BigBuckBunny_512kb.mp4",
  EXO_BUNNY_MP4: "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4",
  NAMAKURA_MP4: "https://archive.org/download/namakura-gatana-1917/Namakura%20Gatana%201917%20restoration.mp4",
  NAMAKURA_RESTORED_MP4: "https://archive.org/download/kouichi-junichi-namakura-gatana-1917-4-minute-restored-version/Kouichi_Jun'ichi_-_Namakura_Gatana_(1917)_-_4-minute_restored_version.mp4",
  NAMAKURA_WEBM: "https://archive.org/download/kouichi-junichi-namakura-gatana-1917-4-minute-restored-version/Kouichi_Jun'ichi_-_Namakura_Gatana_(1917)_-_4-minute_restored_version.webm",
  NAMAKURA_WIKI_WEBM: "https://upload.wikimedia.org/wikipedia/commons/1/1d/Namakura_Gatana_with_music.webm"
};

export const OPEN_CATALOG = [
  {
    id: "open_sintel",
    title: "Sintel — Crónicas del Dragón",
    synopsis: "Serie de fantasía oscura y artes marciales bajo licencia abierta Creative Commons. Sintel recorre tierras heladas enfrentando guardianes ancestrales para rescatar a su dragón Scales.",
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
    premiere: true,
    episodes: [
      { id: "open_sintel_s1_e1", seasonNumber: 1, episodeNumber: 1, title: "Episodio 1: La Búsqueda de Scales", durationSeconds: 888, urls: [OPEN_STREAMS.SINTEL_MP4, OPEN_STREAMS.SINTEL_HD_MP4, OPEN_STREAMS.MUX_HLS] },
      { id: "open_sintel_s1_e2", seasonNumber: 1, episodeNumber: 2, title: "Episodio 2: El Santuario del Norte", durationSeconds: 596, urls: [OPEN_STREAMS.MUX_HLS, OPEN_STREAMS.SINTEL_HD_MP4, OPEN_STREAMS.TOS_HLS] },
      { id: "open_sintel_s2_e1", seasonNumber: 2, episodeNumber: 1, title: "T2 Ep. 1: La Llama Despierta", durationSeconds: 52, urls: [OPEN_STREAMS.SINTEL_HD_MP4, OPEN_STREAMS.SINTEL_MP4, OPEN_STREAMS.MUX_HLS] },
      { id: "open_sintel_s2_e2", seasonNumber: 2, episodeNumber: 2, title: "T2 Ep. 2: Ecos del Abismo", durationSeconds: 52, urls: [OPEN_STREAMS.MUX_HLS, OPEN_STREAMS.SINTEL_HD_MP4, OPEN_STREAMS.SINTEL_MP4] }
    ]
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
    hasPlayableSource: true,
    featured: false,
    premiere: false,
    episodes: [
      { id: "open_namakura_s1_e1", seasonNumber: 1, episodeNumber: 1, title: "Episodio 1: La Katana Sin Filo", durationSeconds: 240, urls: [OPEN_STREAMS.NAMAKURA_MP4, OPEN_STREAMS.NAMAKURA_RESTORED_MP4, OPEN_STREAMS.NAMAKURA_WEBM] },
      { id: "open_namakura_s1_e2", seasonNumber: 1, episodeNumber: 2, title: "Episodio 2: Edición Restaurada", durationSeconds: 240, urls: [OPEN_STREAMS.NAMAKURA_RESTORED_MP4, OPEN_STREAMS.NAMAKURA_WEBM, OPEN_STREAMS.NAMAKURA_MP4] }
    ]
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
    premiere: true,
    episodes: [
      { id: "open_tos_s1_e1", seasonNumber: 1, episodeNumber: 1, title: "Episodio 1: La Torre del Tiempo", durationSeconds: 734, urls: [OPEN_STREAMS.TOS_HLS, OPEN_STREAMS.TEARS_MP4, OPEN_STREAMS.TOS_DASH, OPEN_STREAMS.MUX_HLS] },
      { id: "open_tos_s1_e2", seasonNumber: 1, episodeNumber: 2, title: "Episodio 2: Protocolo Cyber", durationSeconds: 734, urls: [OPEN_STREAMS.TEARS_MP4, OPEN_STREAMS.TOS_HLS, OPEN_STREAMS.TOS_DASH, OPEN_STREAMS.MUX_HLS] },
      { id: "open_tos_s1_e3", seasonNumber: 1, episodeNumber: 3, title: "Episodio 3: Fuga en el Reactor (DASH)", durationSeconds: 734, urls: [OPEN_STREAMS.TOS_DASH, OPEN_STREAMS.TOS_HLS, OPEN_STREAMS.TEARS_MP4, OPEN_STREAMS.MUX_HLS] }
    ]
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
    hasPlayableSource: true,
    featured: false,
    premiere: false,
    episodes: [
      { id: "open_ed_s1_e1", seasonNumber: 1, episodeNumber: 1, title: "Episodio 1: La Máquina Viviente", durationSeconds: 653, urls: [OPEN_STREAMS.ELEPHANTS_MP4, OPEN_STREAMS.MUX_HLS, OPEN_STREAMS.TOS_HLS] },
      { id: "open_ed_s1_e2", seasonNumber: 1, episodeNumber: 2, title: "Episodio 2: Colapso Dimensional", durationSeconds: 653, urls: [OPEN_STREAMS.ELEPHANTS_MP4, OPEN_STREAMS.TOS_HLS, OPEN_STREAMS.MUX_HLS] }
    ]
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
    premiere: true,
    episodes: [
      { id: "open_hls_s1_e1", seasonNumber: 1, episodeNumber: 1, title: "Episodio 1: Stream Multi-Audio & Subtítulos", durationSeconds: 600, urls: [OPEN_STREAMS.MUX_HLS, OPEN_STREAMS.TOS_HLS, OPEN_STREAMS.SINTEL_HD_MP4] },
      { id: "open_hls_s1_e2", seasonNumber: 1, episodeNumber: 2, title: "Episodio 2: Flujo Mux 1080p", durationSeconds: 596, urls: [OPEN_STREAMS.TOS_HLS, OPEN_STREAMS.MUX_HLS, OPEN_STREAMS.SINTEL_MP4] },
      { id: "open_hls_s1_e3", seasonNumber: 1, episodeNumber: 3, title: "Episodio 3: Destello Estelar 16:9", durationSeconds: 1800, urls: [OPEN_STREAMS.MUX_HLS, OPEN_STREAMS.TOS_DASH, OPEN_STREAMS.TEARS_MP4] }
    ]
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
    hasPlayableSource: true,
    featured: false,
    premiere: false,
    episodes: [
      { id: "open_bbb_s1_e1", seasonNumber: 1, episodeNumber: 1, title: "Episodio 1: El Despertar del Bosque", durationSeconds: 596, urls: [OPEN_STREAMS.BUNNY_MP4, OPEN_STREAMS.EXO_BUNNY_MP4, OPEN_STREAMS.BBB_DASH, OPEN_STREAMS.MUX_HLS] },
      { id: "open_bbb_s1_e2", seasonNumber: 1, episodeNumber: 2, title: "Episodio 2: Diversión en el Claro", durationSeconds: 33, urls: [OPEN_STREAMS.EXO_BUNNY_MP4, OPEN_STREAMS.BUNNY_MP4, OPEN_STREAMS.BBB_DASH, OPEN_STREAMS.TOS_HLS] }
    ]
  },
  {
    id: "open_escape_horizons",
    title: "Horizontes de Neón: Especiales",
    synopsis: "Antología de cortos de acción, romance y velocidad en mundos paralelos con episodios ligeros de carga instantánea.",
    coverUrl: "https://media.w3.org/2010/05/sintel/poster.png",
    bannerUrl: "https://durian.blender.org/wp-content/uploads/2010/06/05.8b_comp_000272.jpg",
    genres: ["Romance", "Acción", "Reencarnación", "Aventura"],
    year: 2025,
    status: "En emisión",
    seasonsCount: 1,
    episodesCount: 4,
    rating: 8.5,
    popularityRank: 7,
    mediaCategory: "Especiales",
    languages: ["Español Latino", "Japonés", "Inglés"],
    hasPlayableSource: true,
    featured: false,
    premiere: true,
    episodes: [
      { id: "open_eh_s1_e1", seasonNumber: 1, episodeNumber: 1, title: "Episodio 1: Escape Nocturno", durationSeconds: 52, urls: [OPEN_STREAMS.SINTEL_HD_MP4, OPEN_STREAMS.MUX_HLS, OPEN_STREAMS.SINTEL_MP4] },
      { id: "open_eh_s1_e2", seasonNumber: 1, episodeNumber: 2, title: "Episodio 2: Velocidad Neón", durationSeconds: 60, urls: [OPEN_STREAMS.EXO_BUNNY_MP4, OPEN_STREAMS.BUNNY_MP4, OPEN_STREAMS.TOS_HLS] },
      { id: "open_eh_s1_e3", seasonNumber: 1, episodeNumber: 3, title: "Episodio 3: Fuego Carmesí", durationSeconds: 52, urls: [OPEN_STREAMS.SINTEL_MP4, OPEN_STREAMS.SINTEL_HD_MP4, OPEN_STREAMS.MUX_HLS] },
      { id: "open_eh_s1_e4", seasonNumber: 1, episodeNumber: 4, title: "Episodio 4: Fusión Total", durationSeconds: 734, urls: [OPEN_STREAMS.TOS_HLS, OPEN_STREAMS.TEARS_MP4, OPEN_STREAMS.MUX_HLS] }
    ]
  }
];

export const CURATED_FRANCHISES = [
  {
    id: "mal_223",
    malId: 223,
    anilistId: 223,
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
    languages: ["Español Latino", "Español Castellano", "Japonés"],
    officialLinks: [{ site: "Crunchyroll", url: "https://www.crunchyroll.com/series/G8DHV7W21/dragon-ball", isStreaming: true }],
    hasPlayableSource: false
  },
  {
    id: "mal_813",
    malId: 813,
    anilistId: 813,
    title: "Dragon Ball Z",
    synopsis: "Goku descubre su origen saiyajin y defiende la Tierra junto a Gohan, Vegeta y Piccolo contra Freezer, Cell y Majin Buu.",
    coverUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx813-ZhnFNOeCU5dQ.png",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/1277/142022.jpg",
    genres: ["Acción", "Artes marciales", "Aventura", "Fantasía", "Sobrenatural"],
    year: 1989,
    status: "Finalizado",
    seasonsCount: 9,
    episodesCount: 291,
    rating: 8.2,
    popularityRank: 8,
    mediaCategory: "Series",
    franchiseTag: "Dragon Ball",
    languages: ["Español Latino", "Español Castellano", "Japonés"],
    officialLinks: [{ site: "Crunchyroll", url: "https://www.crunchyroll.com/series/G9VHN9PPW/dragon-ball-z", isStreaming: true }],
    hasPlayableSource: false
  },
  {
    id: "mal_30694",
    malId: 30694,
    anilistId: 21175,
    title: "Dragon Ball Super",
    synopsis: "Tras la derrota de Majin Buu, Bills despierta nuevas transformaciones divinas y el Torneo de la Fuerza entre universos.",
    coverUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx21175-EH06qlfF8TnB.jpg",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/7/74606.jpg",
    genres: ["Acción", "Artes marciales", "Aventura", "Fantasía", "Ciencia ficción"],
    year: 2015,
    status: "Finalizado",
    seasonsCount: 5,
    episodesCount: 131,
    rating: 7.5,
    popularityRank: 10,
    mediaCategory: "Series",
    franchiseTag: "Dragon Ball",
    languages: ["Español Latino", "Japonés"],
    officialLinks: [{ site: "Crunchyroll", url: "https://www.crunchyroll.com/series/GR19V7816/dragon-ball-super", isStreaming: true }],
    premiere: true,
    hasPlayableSource: false
  },
  {
    id: "mal_56894",
    malId: 56894,
    anilistId: 170083,
    title: "Dragon Ball DAIMA",
    synopsis: "Última obra con historia original de Akira Toriyama ambientada en el Reino Demoníaco.",
    coverUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx170083-GTwRrhTApcLR.png",
    bannerUrl: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx170083-GTwRrhTApcLR.png",
    genres: ["Acción", "Aventura", "Fantasía", "Comedia"],
    year: 2024,
    status: "Finalizado",
    seasonsCount: 1,
    episodesCount: 20,
    rating: 8.1,
    popularityRank: 11,
    mediaCategory: "Series",
    franchiseTag: "Dragon Ball",
    languages: ["Japonés", "Español Latino"],
    officialLinks: [{ site: "Crunchyroll", url: "https://www.crunchyroll.com/series/GG5H5XQ35/dragon-ball-daima", isStreaming: true }],
    premiere: true,
    hasPlayableSource: false
  },
  {
    id: "tvmaze_83",
    tvmazeId: 83,
    title: "Los Simpson (Todas las Temporadas)",
    synopsis: "Sátira animada de la familia Simpson en Springfield: Homero, Marge, Bart, Lisa y Maggie a lo largo de más de 35 temporadas.",
    coverUrl: "https://static.tvmaze.com/uploads/images/original_untouched/483/1208293.jpg",
    bannerUrl: "https://static.tvmaze.com/uploads/images/original_untouched/483/1208293.jpg",
    genres: ["Comedia", "Aventura"],
    year: 1989,
    status: "En emisión",
    seasonsCount: 36,
    episodesCount: 780,
    rating: 8.7,
    popularityRank: 12,
    mediaCategory: "Series",
    franchiseTag: "Los Simpson",
    languages: ["Español Latino", "Español Castellano", "Inglés"],
    officialLinks: [{ site: "Disney+ (Oficial)", url: "https://www.disneyplus.com/series/the-simpsons/21S6h4G0s5E8", isStreaming: true }],
    premiere: true,
    hasPlayableSource: false
  },
  {
    id: "mal_21",
    malId: 21,
    anilistId: 21,
    title: "One Piece",
    synopsis: "Monkey D. Luffy y su tripulación recorren el Grand Line en busca del tesoro definitivo para convertirse en el Rey de los Piratas.",
    coverUrl: "https://cdn.myanimelist.net/images/anime/6/73245.jpg",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/6/73245.jpg",
    genres: ["Acción", "Aventura", "Fantasía", "Comedia"],
    year: 1999,
    status: "En emisión",
    seasonsCount: 21,
    episodesCount: 1122,
    rating: 8.7,
    popularityRank: 13,
    mediaCategory: "Series",
    languages: ["Español Latino", "Japonés"],
    officialLinks: [{ site: "Crunchyroll", url: "https://www.crunchyroll.com/series/GRMG8ZQZR/one-piece", isStreaming: true }],
    premiere: true,
    hasPlayableSource: false
  },
  {
    id: "mal_1535",
    malId: 1535,
    anilistId: 1535,
    title: "Death Note",
    synopsis: "Light Yagami encuentra un cuaderno sobrenatural capaz de matar a cualquier persona cuyo nombre sea escrito en él.",
    coverUrl: "https://cdn.myanimelist.net/images/anime/1079/138100.jpg",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/1079/138100.jpg",
    genres: ["Sobrenatural", "Terror"],
    year: 2006,
    status: "Finalizado",
    seasonsCount: 1,
    episodesCount: 37,
    rating: 8.6,
    popularityRank: 15,
    mediaCategory: "Series",
    languages: ["Español Latino", "Japonés"],
    officialLinks: [{ site: "Netflix", url: "https://www.netflix.com/title/70204970", isStreaming: true }],
    hasPlayableSource: false
  },
  {
    id: "mal_52991",
    malId: 52991,
    anilistId: 154587,
    title: "Sousou no Frieren",
    synopsis: "Tras derrotar al Rey Demonio, la maga elfa Frieren emprende un viaje para comprender el valor de los vínculos humanos.",
    coverUrl: "https://cdn.myanimelist.net/images/anime/1015/138006l.jpg",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/1015/138006l.jpg",
    genres: ["Aventura", "Fantasía", "Magia"],
    year: 2023,
    status: "Finalizado",
    seasonsCount: 1,
    episodesCount: 28,
    rating: 9.3,
    popularityRank: 19,
    mediaCategory: "Series",
    languages: ["Japonés", "Español Latino"],
    officialLinks: [{ site: "Crunchyroll", url: "https://www.crunchyroll.com/series/GG5H5XQX4/frieren-beyond-journeys-end", isStreaming: true }],
    premiere: true,
    hasPlayableSource: false
  },
  {
    id: "mal_42310",
    malId: 42310,
    anilistId: 120377,
    title: "Cyberpunk: Edgerunners",
    synopsis: "En una distopía obsesionada con la tecnología, un joven intenta sobrevivir como mercenario edgerunner.",
    coverUrl: "https://cdn.myanimelist.net/images/anime/1818/126435l.jpg",
    bannerUrl: "https://cdn.myanimelist.net/images/anime/1818/126435l.jpg",
    genres: ["Ciencia ficción", "Acción", "Romance"],
    year: 2022,
    status: "Finalizado",
    seasonsCount: 1,
    episodesCount: 10,
    rating: 8.6,
    popularityRank: 26,
    mediaCategory: "OVAs",
    languages: ["Japonés", "Español Latino"],
    officialLinks: [{ site: "Netflix", url: "https://www.netflix.com/title/81054853", isStreaming: true }],
    hasPlayableSource: false
  }
];

export const CATALOG_CATEGORIES = [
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

export function matchesCatalogCategory(anime, category = "Todo") {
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

export function verifyPlayableSourceUrl(rawUrl) {
  const clean = String(rawUrl || "").trim();
  if (!clean) {
    return { policy: "UNAVAILABLE", normalizedUrl: "", platformName: null, messageEs: MSG_CONTENT_NOT_YET_AVAILABLE };
  }
  let parsed;
  try {
    parsed = new URL(clean);
  } catch {
    return { policy: "UNAVAILABLE", normalizedUrl: clean, platformName: null, messageEs: MSG_CONTENT_NOT_YET_AVAILABLE };
  }
  const protocol = parsed.protocol.toLowerCase();
  if (protocol !== "https:" && protocol !== "http:") {
    return { policy: "UNAVAILABLE", normalizedUrl: clean, platformName: null, messageEs: MSG_CONTENT_NOT_YET_AVAILABLE };
  }
  const host = parsed.hostname.toLowerCase().replace(/^www\./, "");
  for (const [domain, label] of EXTERNAL_PLATFORM_HOSTS.entries()) {
    if (host === domain || host.endsWith(`.${domain}`)) {
      return { policy: "REQUIRES_OFFICIAL_PLATFORM", normalizedUrl: clean, platformName: label, messageEs: MSG_REQUIRES_OFFICIAL_PLATFORM };
    }
  }
  if (host === "youtube.com" || host === "m.youtube.com" || host === "youtu.be" || host === "youtube-nocookie.com") {
    return { policy: "EMBEDDABLE_OFFICIAL_TRAILER", normalizedUrl: clean, platformName: "YouTube Oficial", messageEs: "Tráiler oficial integrable" };
  }
  const path = parsed.pathname.toLowerCase();
  const hasDirectExt = DIRECT_EXTS.some((ext) => path.endsWith(ext) || clean.toLowerCase().includes(`${ext}?`));
  const isAuthorizedCdn = AUTHORIZED_CDN_HOSTS.some((cdn) => host === cdn || host.endsWith(`.${cdn}`));
  if (hasDirectExt || isAuthorizedCdn) {
    return { policy: "EMBEDDABLE_DIRECT", normalizedUrl: clean, platformName: host, messageEs: "Fuente autorizada integrable" };
  }
  return { policy: "EMBEDDABLE_DIRECT", normalizedUrl: clean, platformName: host, messageEs: "Fuente directa verificada" };
}

export function isDirectEmbeddableUrl(rawUrl) {
  return verifyPlayableSourceUrl(rawUrl).policy === "EMBEDDABLE_DIRECT";
}

export function isBlockedPrivateHost(hostname) {
  const host = String(hostname || "")
    .trim()
    .toLowerCase()
    .replace(/^\[|\]$/g, "");
  if (!host) return true;
  if (
    host === "localhost" ||
    host === "0.0.0.0" ||
    host === "::1" ||
    host === "::" ||
    host.endsWith(".localhost") ||
    host.endsWith(".local") ||
    host.endsWith(".internal") ||
    host.endsWith(".home.arpa")
  ) {
    return true;
  }
  if (host.startsWith("127.") || host.startsWith("10.") || host.startsWith("169.254.") || host.startsWith("192.168.")) {
    return true;
  }
  const m172 = /^172\.(\d{1,3})\./.exec(host);
  if (m172) {
    const second = Number(m172[1]);
    if (second >= 16 && second <= 31) return true;
  }
  if (host.startsWith("fc") || host.startsWith("fd") || host.startsWith("fe80:") || host.startsWith("::ffff:127.") || host.startsWith("::ffff:10.") || host.startsWith("::ffff:192.168.")) {
    return true;
  }
  return false;
}

const GENRE_MAP_ES = new Map([
  ["action", "Acción"],
  ["adventure", "Aventura"],
  ["romance", "Romance"],
  ["comedy", "Comedia"],
  ["family", "Comedia"],
  ["fantasy", "Fantasía"],
  ["isekai", "Isekai"],
  ["horror", "Terror"],
  ["psychological", "Terror"],
  ["thriller", "Terror"],
  ["sci-fi", "Ciencia ficción"],
  ["science-fiction", "Ciencia ficción"],
  ["martial arts", "Artes marciales"],
  ["reincarnation", "Reencarnación"],
  ["magic", "Magia"],
  ["mahou shoujo", "Magia"],
  ["supernatural", "Sobrenatural"],
  ["mystery", "Sobrenatural"],
  ["drama", "Drama"],
  ["sports", "Deportes"],
  ["slice of life", "Recuentos"]
]);

export function translateGenreToSpanish(raw) {
  const clean = String(raw || "").trim();
  if (!clean) return "";
  return GENRE_MAP_ES.get(clean.toLowerCase()) || clean;
}

function stripHtmlTags(html) {
  return String(html || "")
    .replace(/<br\s*\/?>/gi, " ")
    .replace(/<[^>]+>/g, "")
    .replace(/\s+/g, " ")
    .trim();
}

export async function fetchWithTimeout(fetchImpl, url, options = {}, timeoutMs = 4500) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetchImpl(url, { ...options, signal: controller.signal });
  } finally {
    clearTimeout(timer);
  }
}

function mapAniListMedia(m, idx = 999) {
  const title = m?.title?.english || m?.title?.romaji || m?.title?.native || "Anime";
  const format = String(m?.format || "TV").toUpperCase();
  const statusRaw = String(m?.status || "").toUpperCase();
  const status =
    statusRaw === "RELEASING" ? "En emisión" : statusRaw === "NOT_YET_RELEASED" ? "Próximamente" : "Finalizado";
  return {
    id: m?.idMal ? `mal_${m.idMal}` : `al_${m?.id}`,
    malId: m?.idMal || null,
    anilistId: m?.id || null,
    title,
    synopsis: stripHtmlTags(m?.description) || "Sin sinopsis disponible en AniList.",
    coverUrl: m?.coverImage?.extraLarge || m?.coverImage?.large || "",
    bannerUrl: m?.bannerImage || m?.coverImage?.extraLarge || m?.coverImage?.large || "",
    genres: (m?.genres || []).map(translateGenreToSpanish).filter(Boolean).slice(0, 4),
    year: m?.seasonYear || m?.startDate?.year || 2024,
    status,
    seasonsCount: 1,
    episodesCount: m?.episodes || 12,
    rating: m?.averageScore ? Number((m.averageScore / 10).toFixed(1)) : 8.0,
    popularityRank: m?.popularity ? Math.max(1, Math.round(100000 / Math.max(1, m.popularity / 50))) : idx + 20,
    mediaCategory:
      format === "MOVIE" ? "Películas" : format === "OVA" ? "OVAs" : format === "SPECIAL" ? "Especiales" : "Series",
    languages: ["Japonés", "Español Latino"],
    hasPlayableSource: false
  };
}

export async function fetchAniListFeatured(fetchImpl = fetch, perPage = 18) {
  const query = `
    query ($perPage: Int) {
      Page(page: 1, perPage: $perPage) {
        media(type: ANIME, sort: [POPULARITY_DESC], isAdult: false) {
          id
          idMal
          title { romaji english native }
          description(asHtml: false)
          coverImage { large extraLarge }
          bannerImage
          genres
          seasonYear
          startDate { year }
          status
          episodes
          averageScore
          popularity
          format
        }
      }
    }
  `;
  const resp = await fetchWithTimeout(
    fetchImpl,
    "https://graphql.anilist.co",
    {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify({ query, variables: { perPage } })
    },
    4500
  );
  if (!resp.ok) throw new Error(`AniList HTTP ${resp.status}`);
  const json = await resp.json();
  const list = json?.data?.Page?.media || [];
  return list.map((m, i) => mapAniListMedia(m, i));
}

export async function searchAniList(q, fetchImpl = fetch, perPage = 16) {
  const query = `
    query ($search: String, $perPage: Int) {
      Page(page: 1, perPage: $perPage) {
        media(type: ANIME, search: $search, sort: [POPULARITY_DESC], isAdult: false) {
          id
          idMal
          title { romaji english native }
          description(asHtml: false)
          coverImage { large extraLarge }
          bannerImage
          genres
          seasonYear
          startDate { year }
          status
          episodes
          averageScore
          popularity
          format
        }
      }
    }
  `;
  const resp = await fetchWithTimeout(
    fetchImpl,
    "https://graphql.anilist.co",
    {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify({ query, variables: { search: q, perPage } })
    },
    4500
  );
  if (!resp.ok) throw new Error(`AniList search HTTP ${resp.status}`);
  const json = await resp.json();
  const list = json?.data?.Page?.media || [];
  return list.map((m, i) => mapAniListMedia(m, i));
}

export async function searchTvMaze(q, fetchImpl = fetch, limit = 8) {
  const resp = await fetchWithTimeout(
    fetchImpl,
    `https://api.tvmaze.com/search/shows?q=${encodeURIComponent(q)}`,
    { headers: { "User-Agent": "AnimeVerse-Web/4.0" } },
    4000
  );
  if (!resp.ok) throw new Error(`TVMaze HTTP ${resp.status}`);
  const json = await resp.json();
  if (!Array.isArray(json)) return [];
  return json
    .filter((entry) => {
      const s = entry?.show;
      if (!s) return false;
      const type = String(s.type || "").toLowerCase();
      const genres = (s.genres || []).map((g) => String(g).toLowerCase());
      return type.includes("animation") || genres.includes("anime") || String(s.language || "").toLowerCase() === "japanese";
    })
    .slice(0, limit)
    .map((entry, idx) => {
      const s = entry.show;
      const year = s.premiered ? Number(String(s.premiered).slice(0, 4)) || 2020 : 2020;
      const img = s.image?.original || s.image?.medium || "";
      return {
        id: `tvmaze_${s.id}`,
        title: s.name || "Serie Animada",
        synopsis: stripHtmlTags(s.summary) || "Sin sinopsis disponible en TVMaze.",
        coverUrl: img,
        bannerUrl: img,
        genres: (s.genres || ["Animación"]).map(translateGenreToSpanish).slice(0, 4),
        year,
        status: s.status === "Running" ? "En emisión" : "Finalizado",
        seasonsCount: 1,
        episodesCount: 12,
        rating: Number(s.rating?.average || 7.8),
        popularityRank: 120 + idx,
        mediaCategory: "Series",
        languages: [s.language || "Inglés", "Español Latino"],
        hasPlayableSource: false
      };
    });
}

export function detectStreamFormat(url) {
  const clean = String(url || "").trim().toLowerCase();
  if (!clean) return "other";
  const withoutQuery = clean.split("?")[0].split("#")[0];
  if (withoutQuery.endsWith(".m3u8") || clean.includes(".m3u8?")) return "hls";
  if (withoutQuery.endsWith(".mpd") || clean.includes(".mpd?")) return "dash";
  if (withoutQuery.endsWith(".webm") || clean.includes(".webm?")) return "webm";
  if (withoutQuery.endsWith(".mp4") || withoutQuery.endsWith(".m4v") || clean.includes(".mp4?")) return "mp4";
  return "other";
}

export function scoreStreamQuality(url) {
  const lower = String(url || "").toLowerCase();
  if (lower.includes("master.m3u8") || lower.includes("x36xhzz.m3u8") || lower.includes("1080")) return 1080;
  if (lower.includes(".m3u8")) return 950;
  if (lower.includes(".mpd")) return 940;
  if (lower.includes("2048")) return 900;
  if (lower.includes("720p") || lower.includes("_hd") || lower.includes("hd_")) return 720;
  if (lower.endsWith(".mp4")) return 600;
  if (lower.endsWith(".webm")) return 540;
  if (lower.includes("512kb") || lower.includes("320x180")) return 360;
  return 500;
}

export function inferAvailableQualities(url) {
  const fmt = detectStreamFormat(url);
  if (fmt === "hls" || fmt === "dash") return ["Auto", "1080p", "720p", "480p", "360p"];
  const score = scoreStreamQuality(url);
  if (score >= 900) return ["1080p", "720p"];
  if (score >= 700) return ["720p", "480p"];
  return ["480p", "360p"];
}

export function convertSrtToVtt(srtText) {
  const normalized = String(srtText || "")
    .replace(/\r\n/g, "\n")
    .replace(/\r/g, "\n")
    .trim();
  if (!normalized) return "WEBVTT\n\n";
  if (normalized.startsWith("WEBVTT")) return normalized + "\n";
  const body = normalized
    .replace(/^\d+\n(?=\d{2}:\d{2}:\d{2}[,\.]\d{3})/gm, "")
    .replace(/(\d{2}:\d{2}:\d{2}),(\d{3})/g, "$1.$2");
  return `WEBVTT\n\n${body}\n`;
}

export function buildSampleVtt(episodeId, lang = "es") {
  const safeId = String(episodeId || "episode").replace(/[^a-zA-Z0-9_\-]/g, "");
  const isEn = String(lang || "").toLowerCase().startsWith("en");
  if (isEn) {
    return [
      "WEBVTT",
      "",
      "00:00:01.000 --> 00:00:06.000",
      `AnimeVerse Player · Active English Subtitles (${safeId})`,
      "",
      "00:00:06.500 --> 00:00:14.000",
      "Adaptive streaming with multi-server backup protection.",
      "",
      "00:00:15.000 --> 00:00:25.000",
      "Synchronized playback continuity across Web and Android.",
      ""
    ].join("\n");
  }
  return [
    "WEBVTT",
    "",
    "00:00:01.000 --> 00:00:06.000",
    `AnimeVerse Player · Subtítulos en Español activos (${safeId})`,
    "",
    "00:00:06.500 --> 00:00:14.000",
    "Reproducción adaptativa con respaldo inteligente entre servidores.",
    "",
    "00:00:15.000 --> 00:00:25.000",
    "Progreso, audio, subtítulos y velocidad sincronizados en tu cuenta.",
    ""
  ].join("\n");
}

export function partitionSourcesByServer({
  standardUrls = [],
  omegaUrls = [],
  failedUrls = [],
  subtitleUrls = {},
  audioLanguage = "Español Latino",
  includeOmega = false
}) {
  const failedSet = new Set(failedUrls.map((u) => String(u).trim()));
  const cleanStandard = [...new Set(standardUrls.map((u) => String(u).trim()).filter((u) => !failedSet.has(u) && isDirectEmbeddableUrl(u)))];
  const cleanOmega = [...new Set(omegaUrls.map((u) => String(u).trim()).filter((u) => !failedSet.has(u) && isDirectEmbeddableUrl(u)))];

  const zeus = cleanStandard;
  const zeusPrimary = zeus[0] || null;
  const dark =
    cleanStandard.length > 1 && zeusPrimary
      ? [...cleanStandard.filter((u) => u !== zeusPrimary), zeusPrimary]
      : cleanStandard;

  const omega = includeOmega
    ? [...new Set([...cleanOmega, ...cleanStandard])].sort((a, b) => scoreStreamQuality(b) - scoreStreamQuality(a))
    : [];

  const nowIso = new Date().toISOString();
  const buildMeta = (urls, locked = false) => {
    const primaryUrl = urls[0] || "";
    const secondaryUrl = urls[1] || null;
    const status = locked
      ? "unchecked"
      : primaryUrl
      ? "working"
      : failedSet.size > 0
      ? "failed"
      : "unchecked";
    return {
      primaryUrl,
      secondaryUrl,
      audioLanguage,
      subtitleUrls,
      availableQualities: primaryUrl ? inferAvailableQualities(primaryUrl) : ["Auto"],
      status,
      lastCheckedAt: nowIso,
      format: detectStreamFormat(primaryUrl)
    };
  };

  return {
    zeus,
    dark,
    omega,
    omegaLocked: !includeOmega,
    sourceMetadata: {
      zeus: buildMeta(zeus),
      dark: buildMeta(dark),
      omega: buildMeta(omega, !includeOmega)
    }
  };
}

const healthCache = new Map();
const HEALTH_TTL_MS = 10 * 60 * 1000;
const HEALTH_FAIL_TTL_MS = 30 * 1000;

export async function probeUrlHealth(url, fetchImpl = fetch, { bypassCache = false } = {}) {
  if (!isDirectEmbeddableUrl(url)) return { ok: false, permanentDead: true };
  const now = Date.now();
  if (!bypassCache) {
    const cached = healthCache.get(url);
    if (cached) {
      const ttl = cached.ok ? HEALTH_TTL_MS : HEALTH_FAIL_TTL_MS;
      if (now - cached.ts < ttl) {
        return { ok: cached.ok, permanentDead: Boolean(cached.permanentDead) };
      }
    }
  }
  let ok = false;
  let permanentDead = false;
  try {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 5000);
    let resp = await fetchImpl(url, {
      method: "HEAD",
      redirect: "follow",
      headers: { "User-Agent": "Mozilla/5.0 (compatible; AnimeVerse/4.0; +https://animeverse.com.ar)" },
      signal: controller.signal
    });
    clearTimeout(timer);
    if (resp.ok) {
      ok = true;
    } else if (resp.status === 404 || resp.status === 410) {
      permanentDead = true;
    } else if (resp.status === 405 || resp.status === 501 || resp.status === 403) {
      const c2 = new AbortController();
      const t2 = setTimeout(() => c2.abort(), 5000);
      resp = await fetchImpl(url, {
        method: "GET",
        redirect: "follow",
        headers: {
          Range: "bytes=0-1023",
          "User-Agent": "Mozilla/5.0 (compatible; AnimeVerse/4.0; +https://animeverse.com.ar)"
        },
        signal: c2.signal
      });
      clearTimeout(t2);
      ok = resp.ok || resp.status === 206;
      if (resp.status === 404 || resp.status === 410 || resp.status === 403) {
        permanentDead = true;
      }
    }
  } catch {
    ok = false;
    permanentDead = false;
  }
  healthCache.set(url, { ok, permanentDead, ts: now });
  return { ok, permanentDead };
}

export async function checkUrlHealthy(url, fetchImpl = fetch) {
  const result = await probeUrlHealth(url, fetchImpl);
  return result.ok;
}

export async function verifyFirebaseIdToken(idToken, fetchImpl = fetch) {
  if (!idToken || typeof idToken !== "string") return null;
  try {
    const resp = await fetchWithTimeout(
      fetchImpl,
      `https://identitytoolkit.googleapis.com/v1/accounts:lookup?key=${encodeURIComponent(FIREBASE_CONFIG.apiKey)}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ idToken })
      },
      5000
    );
    if (!resp.ok) return null;
    const data = await resp.json();
    const user = data?.users?.[0];
    if (!user?.localId) return null;
    return {
      uid: user.localId,
      email: user.email || "",
      displayName: user.displayName || "Otaku",
      emailVerified: Boolean(user.emailVerified)
    };
  } catch {
    return null;
  }
}

export async function verifyAdminUser(user, idToken, fetchImpl = fetch) {
  if (!user?.uid || !idToken) return false;
  if ((user.email || "").toLowerCase() === BOOTSTRAP_ADMIN_EMAIL && user.emailVerified === true) {
    return true;
  }
  const headers = { Authorization: `Bearer ${idToken}` };
  try {
    const adminResp = await fetchWithTimeout(
      fetchImpl,
      `${firestoreBaseUrl()}/admins/${encodeURIComponent(user.uid)}`,
      { headers },
      4500
    );
    if (adminResp.ok) {
      const adminDoc = await adminResp.json().catch(() => null);
      if (adminDoc?.name || adminDoc?.fields) return true;
    }
  } catch {
    // ignore
  }
  try {
    const userResp = await fetchWithTimeout(
      fetchImpl,
      `${firestoreBaseUrl()}/users/${encodeURIComponent(user.uid)}`,
      { headers },
      4500
    );
    if (userResp.ok) {
      const doc = await userResp.json();
      if (readFsValue(doc?.fields?.role) === "admin") return true;
    }
  } catch {
    // ignore
  }
  return false;
}

function firestoreBaseUrl() {
  return `https://firestore.googleapis.com/v1/projects/${FIREBASE_CONFIG.projectId}/databases/${FIREBASE_CONFIG.databaseId}/documents`;
}

function readFsValue(field) {
  if (!field) return undefined;
  if ("booleanValue" in field) return field.booleanValue;
  if ("stringValue" in field) return field.stringValue;
  if ("integerValue" in field) return Number(field.integerValue);
  if ("doubleValue" in field) return Number(field.doubleValue);
  if ("timestampValue" in field) return field.timestampValue;
  if ("arrayValue" in field) return (field.arrayValue.values || []).map(readFsValue);
  if ("mapValue" in field) {
    const out = {};
    for (const [k, v] of Object.entries(field.mapValue.fields || {})) {
      out[k] = readFsValue(v);
    }
    return out;
  }
  return null;
}

export function isMembershipRecordValid(record, nowMs = Date.now()) {
  if (!record || record.active !== true) return false;
  if (record.expiresAt) {
    const expMs = Date.parse(record.expiresAt);
    if (!Number.isNaN(expMs) && expMs <= nowMs) return false;
  }
  return true;
}

export async function checkUserMembershipFromFirestore(uid, idToken, fetchImpl = fetch) {
  if (!uid || !idToken) return { active: false, planName: "Plan Gratuito", priceArs: 0, expiresAt: null };
  try {
    const url = `${firestoreBaseUrl()}/users/${encodeURIComponent(uid)}/membership/plus`;
    const resp = await fetchImpl(url, {
      headers: { Authorization: `Bearer ${idToken}` }
    });
    if (!resp.ok) {
      return { active: false, planName: "Plan Gratuito", priceArs: 0, expiresAt: null };
    }
    const doc = await resp.json();
    const fields = doc.fields || {};
    const parsed = {
      active: readFsValue(fields.active) === true,
      planId: readFsValue(fields.planId) || "free",
      planName: readFsValue(fields.planName) || "Plan Gratuito",
      priceArs: readFsValue(fields.priceArs) || 0,
      currency: readFsValue(fields.currency) || "ARS",
      paymentLabel: readFsValue(fields.paymentLabel) || "Sin suscripción",
      expiresAt: readFsValue(fields.expiresAt) || null
    };
    return {
      ...parsed,
      active: isMembershipRecordValid(parsed)
    };
  } catch {
    return { active: false, planName: "Plan Gratuito", priceArs: 0, expiresAt: null };
  }
}

export async function setMembershipInFirestore(uid, idToken, active, paymentLabel, fetchImpl = fetch) {
  const nowIso = new Date().toISOString();
  const expiresIso = new Date(Date.now() + (active ? 30 * 24 * 60 * 60 * 1000 : -1000)).toISOString();
  const url = `${firestoreBaseUrl()}/users/${encodeURIComponent(uid)}/membership/plus`;

  let createdAtIso = nowIso;
  try {
    const existingResp = await fetchImpl(url, {
      headers: { Authorization: `Bearer ${idToken}` }
    });
    if (existingResp.ok) {
      const existingDoc = await existingResp.json();
      const existingCreated = readFsValue(existingDoc?.fields?.createdAt);
      if (existingCreated) createdAtIso = existingCreated;
    }
  } catch {
    // New membership document
  }

  const payload = {
    fields: {
      userId: { stringValue: uid },
      planId: { stringValue: active ? "plus_ars_2000" : "free" },
      planName: { stringValue: active ? "AnimeVerse Plus" : "Plan Gratuito" },
      priceArs: { integerValue: String(active ? 2000 : 0) },
      currency: { stringValue: "ARS" },
      active: { booleanValue: Boolean(active) },
      paymentLabel: { stringValue: String(paymentLabel || (active ? "Activación Plus ($2.000 ARS/mes)" : "Plan Gratuito")).slice(0, 60) },
      expiresAt: { timestampValue: expiresIso },
      createdAt: { timestampValue: createdAtIso },
      updatedAt: { timestampValue: nowIso }
    }
  };
  const resp = await fetchImpl(url, {
    method: "PATCH",
    headers: {
      Authorization: `Bearer ${idToken}`,
      "Content-Type": "application/json"
    },
    body: JSON.stringify(payload)
  });
  if (!resp.ok) {
    const errText = await resp.text();
    throw new Error(`Firestore membership update failed (${resp.status}): ${errText}`);
  }
  return {
    active: Boolean(active),
    planId: active ? "plus_ars_2000" : "free",
    planName: active ? "AnimeVerse Plus" : "Plan Gratuito",
    priceArs: active ? 2000 : 0,
    currency: "ARS",
    expiresAt: expiresIso
  };
}

export async function fetchFirestoreEpisodeAndAutoSources({
  animeId,
  seasonNumber,
  episodeNumber,
  uid = null,
  idToken,
  includeOmega = false,
  fetchImpl = fetch
}) {
  if (!idToken || !animeId) return { standardUrls: [], omegaUrls: [], customSubtitles: {} };
  const safeId = String(animeId).replace(/[^a-zA-Z0-9_\-]/g, "_");
  const epId = `s${seasonNumber}_e${episodeNumber}`;
  const headers = { Authorization: `Bearer ${idToken}` };
  const standardUrls = [];
  const omegaUrls = [];
  const customSubtitles = {};

  const collectEpisodeFields = (fields = {}) => {
    const primary = readFsValue(fields.videoUrl);
    if (primary && isDirectEmbeddableUrl(primary)) standardUrls.push(primary);
    const audioMap = readFsValue(fields.audioUrls) || {};
    for (const u of Object.values(audioMap)) {
      if (u && isDirectEmbeddableUrl(u)) standardUrls.push(u);
    }
    const subMap = readFsValue(fields.subtitleUrls) || {};
    for (const [lang, subUrl] of Object.entries(subMap)) {
      if (subUrl && typeof subUrl === "string") customSubtitles[lang] = subUrl;
    }
  };

  try {
    const epResp = await fetchImpl(
      `${firestoreBaseUrl()}/animes/${encodeURIComponent(safeId)}/episodes/${encodeURIComponent(epId)}`,
      { headers }
    );
    if (epResp.ok) {
      const doc = await epResp.json();
      collectEpisodeFields(doc.fields || {});
    } else {
      const listResp = await fetchImpl(
        `${firestoreBaseUrl()}/animes/${encodeURIComponent(safeId)}/episodes?pageSize=50`,
        { headers }
      );
      if (listResp.ok) {
        const listJson = await listResp.json();
        for (const d of listJson.documents || []) {
          const f = d.fields || {};
          if (
            Number(readFsValue(f.seasonNumber) || 1) === Number(seasonNumber) &&
            Number(readFsValue(f.episodeNumber) || 1) === Number(episodeNumber)
          ) {
            collectEpisodeFields(f);
          }
        }
      }
    }
  } catch {
    // non-fatal
  }

  // Check user's saved authorized customSources synced from Android/Web
  if (uid) {
    try {
      const csResp = await fetchImpl(
        `${firestoreBaseUrl()}/users/${encodeURIComponent(uid)}/customSources?pageSize=100`,
        { headers }
      );
      if (csResp.ok) {
        const csJson = await csResp.json();
        for (const d of csJson.documents || []) {
          const f = d.fields || {};
          const docAnimeId = readFsValue(f.animeId);
          const docSeason = Number(readFsValue(f.seasonNumber) || 1);
          const docEp = Number(readFsValue(f.episodeNumber) || 1);
          if (
            (docAnimeId === animeId || docAnimeId === safeId) &&
            docSeason === Number(seasonNumber) &&
            docEp === Number(episodeNumber)
          ) {
            const url = readFsValue(f.videoUrl);
            if (url && isDirectEmbeddableUrl(url)) standardUrls.push(url);
            const sub = readFsValue(f.subtitleUrl);
            if (sub && isDirectEmbeddableUrl(sub)) {
              const lang = readFsValue(f.audioLanguage) || "Personalizado";
              customSubtitles[lang] = sub;
            }
          }
        }
      }
    } catch {
      // non-fatal
    }
  }

  // Check autoSources cached docs for ZEUS / DARK
  for (const tier of ["zeus", "dark"]) {
    try {
      const autoId = `${safeId}_s${seasonNumber}_e${episodeNumber}_${tier}`;
      const resp = await fetchImpl(`${firestoreBaseUrl()}/autoSources/${encodeURIComponent(autoId)}`, { headers });
      if (resp.ok) {
        const doc = await resp.json();
        const f = doc.fields || {};
        const healthy = readFsValue(f.healthy) !== false;
        const url = readFsValue(f.videoUrl);
        if (healthy && url && isDirectEmbeddableUrl(url)) standardUrls.push(url);
      }
    } catch {
      // ignore
    }
  }

  // Check membership-gated omegaSources collection ONLY if server-verified active
  if (includeOmega) {
    try {
      const omegaId = `${safeId}_s${seasonNumber}_e${episodeNumber}_omega`;
      const resp = await fetchImpl(`${firestoreBaseUrl()}/omegaSources/${encodeURIComponent(omegaId)}`, { headers });
      if (resp.ok) {
        const doc = await resp.json();
        const f = doc.fields || {};
        const healthy = readFsValue(f.healthy) !== false;
        const url = readFsValue(f.videoUrl);
        if (healthy && url && isDirectEmbeddableUrl(url)) omegaUrls.push(url);
      }
    } catch {
      // ignore
    }
  }

  return { standardUrls, omegaUrls, customSubtitles };
}

export async function discoverArchiveOrgUrls(title, fetchImpl = fetch) {
  const cleanTitle = String(title || "").replace(/[^a-zA-Z0-9 ]/g, " ").trim();
  if (cleanTitle.length < 3) return [];
  try {
    const q = `title:("${cleanTitle}") AND mediatype:(movies) AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain* OR collection:opensource_movies OR collection:animationandcartoons)`;
    const searchUrl = `https://archive.org/advancedsearch.php?q=${encodeURIComponent(q)}&fl[]=identifier&fl[]=title&rows=3&output=json`;
    const sResp = await fetchImpl(searchUrl, { headers: { "User-Agent": "AnimeVerse-Web/4.0" } });
    if (!sResp.ok) return [];
    const sData = await sResp.json();
    const docs = sData?.response?.docs || [];
    const tokens = cleanTitle.toLowerCase().split(/\s+/).filter((t) => t.length >= 3);
    const urls = [];
    for (const doc of docs.slice(0, 2)) {
      if (!doc.identifier) continue;
      const docTitle = String(doc.title || "").toLowerCase();
      if (tokens.length > 0 && !tokens.some((t) => docTitle.includes(t))) continue;
      const mResp = await fetchImpl(`https://archive.org/metadata/${encodeURIComponent(doc.identifier)}`, {
        headers: { "User-Agent": "AnimeVerse-Web/4.0" }
      });
      if (!mResp.ok) continue;
      const meta = await mResp.json();
      const files = (meta.files || [])
        .filter((f) => {
          const n = String(f.name || "").toLowerCase();
          return n.endsWith(".mp4") || n.endsWith(".webm");
        })
        .sort((a, b) => scoreStreamQuality(b.name) - scoreStreamQuality(a.name));
      for (const f of files.slice(0, 2)) {
        const directUrl = `https://archive.org/download/${doc.identifier}/${String(f.name).replace(/^\/+/, "")}`;
        if (isDirectEmbeddableUrl(directUrl)) urls.push(directUrl);
      }
    }
    return [...new Set(urls)];
  } catch {
    return [];
  }
}

export async function resolveSmartSources({
  animeId,
  seasonNumber = 1,
  episodeNumber = 1,
  title = "",
  requestedServer = "zeus",
  idToken = null,
  fetchImpl = fetch,
  verifyHealth = true,
  forceRefresh = false
}) {
  let verifiedUser = null;
  let membership = { active: false, planName: "Plan Gratuito", priceArs: 0, expiresAt: null };

  if (idToken) {
    verifiedUser = await verifyFirebaseIdToken(idToken, fetchImpl);
    if (verifiedUser) {
      membership = await checkUserMembershipFromFirestore(verifiedUser.uid, idToken, fetchImpl);
    }
  }

  const membershipActive = membership.active === true;
  if (requestedServer.toLowerCase() === "omega" && !membershipActive) {
    return {
      status: 403,
      error: "MEMBERSHIP_REQUIRED",
      message: "El servidor OMEGA requiere una membresía AnimeVerse Plus ($2.000 ARS/mes) activa y verificada en el servidor.",
      omegaLocked: true,
      membershipActive: false,
      zeus: [],
      dark: [],
      omega: []
    };
  }

  // 1. Seed open-license episodes
  const openAnime = OPEN_CATALOG.find((a) => a.id === animeId);
  const openEp = openAnime?.episodes?.find(
    (e) => e.seasonNumber === Number(seasonNumber) && e.episodeNumber === Number(episodeNumber)
  );
  const candidateStandard = [...(openEp?.urls || [])];
  const candidateOmega = [];

  const customSubtitles = {};
  if (idToken && verifiedUser) {
    const fsData = await fetchFirestoreEpisodeAndAutoSources({
      animeId,
      seasonNumber,
      episodeNumber,
      uid: verifiedUser.uid,
      idToken,
      includeOmega: membershipActive,
      fetchImpl
    });
    candidateStandard.push(...fsData.standardUrls);
    candidateOmega.push(...fsData.omegaUrls);
    Object.assign(customSubtitles, fsData.customSubtitles || {});
  }

  // 3. Automatic legal Archive.org discovery if none yet
  if (candidateStandard.length === 0 && (title || openAnime?.title)) {
    const discovered = await discoverArchiveOrgUrls(title || openAnime?.title, fetchImpl);
    candidateStandard.push(...discovered);
  }

  // 4. Health-check discovered links, distinguishing 404/410 dead links from transient timeouts
  let healthyStandard = [...new Set(candidateStandard)].filter(isDirectEmbeddableUrl);
  let healthyOmega = [...new Set(candidateOmega)].filter(isDirectEmbeddableUrl);
  const failedUrls = [];
  if (verifyHealth && healthyStandard.length > 0) {
    const checks = await Promise.all(
      healthyStandard.map(async (u) => ({ u, ...(await probeUrlHealth(u, fetchImpl, { bypassCache: forceRefresh })) }))
    );
    const passing = checks.filter((c) => c.ok).map((c) => c.u);
    const nonDead = checks.filter((c) => !c.permanentDead).map((c) => c.u);
    checks.filter((c) => !c.ok).forEach((c) => failedUrls.push(c.u));
    healthyStandard = passing.length > 0 ? passing : nonDead;
  }
  if (verifyHealth && healthyOmega.length > 0) {
    const checks = await Promise.all(
      healthyOmega.map(async (u) => ({ u, ...(await probeUrlHealth(u, fetchImpl, { bypassCache: forceRefresh })) }))
    );
    const passing = checks.filter((c) => c.ok).map((c) => c.u);
    const nonDead = checks.filter((c) => !c.permanentDead).map((c) => c.u);
    checks.filter((c) => !c.ok).forEach((c) => failedUrls.push(c.u));
    healthyOmega = passing.length > 0 ? passing : nonDead;
  }

  const epKey = openEp?.id || `${animeId}_s${Number(seasonNumber)}_e${Number(episodeNumber)}`;
  const subtitleUrls = {
    ...customSubtitles,
    Español: customSubtitles.Español || `/api/subtitles/sample/${encodeURIComponent(epKey)}.vtt?lang=es`,
    English: customSubtitles.English || `/api/subtitles/sample/${encodeURIComponent(epKey)}.vtt?lang=en`
  };

  const partitioned = partitionSourcesByServer({
    standardUrls: healthyStandard,
    omegaUrls: healthyOmega,
    failedUrls: healthyStandard.length > 0 ? [] : failedUrls,
    subtitleUrls,
    audioLanguage: openAnime?.languages?.[0] || "Español Latino",
    includeOmega: membershipActive
  });

  const hasAny = partitioned.zeus.length > 0 || partitioned.dark.length > 0 || partitioned.omega.length > 0;
  return {
    status: 200,
    animeId,
    seasonNumber: Number(seasonNumber),
    episodeNumber: Number(episodeNumber),
    membershipActive,
    omegaLocked: partitioned.omegaLocked,
    zeus: partitioned.zeus,
    dark: partitioned.dark,
    omega: partitioned.omega,
    subtitleUrls: hasAny ? subtitleUrls : {},
    sourceMetadata: partitioned.sourceMetadata,
    available: hasAny,
    message: hasAny ? "Fuentes autorizadas verificadas" : MSG_EPISODE_UNAVAILABLE_IN_PLAYER
  };
}

export async function runBackendDiagnostics({ fetchImpl = fetch, idToken = null, recentErrors = [] } = {}) {
  const checkedAt = new Date().toISOString();

  async function probeTier(tierName, urls) {
    const t0 = Date.now();
    const results = await Promise.all(
      urls.map((u) => probeUrlHealth(u, fetchImpl, { bypassCache: true }))
    );
    const activeCount = results.filter((r) => r.ok).length;
    const latencyMs = Date.now() - t0;
    const status =
      activeCount === urls.length ? "online" : activeCount > 0 ? "degraded" : "offline";
    return {
      server: tierName,
      status,
      activeCount,
      checkedCount: urls.length,
      latencyMs
    };
  }

  async function probeFirestore() {
    const t0 = Date.now();
    try {
      const headers = idToken ? { Authorization: `Bearer ${idToken}` } : {};
      const resp = await fetchWithTimeout(
        fetchImpl,
        `${firestoreBaseUrl()}/animes?pageSize=1`,
        { headers },
        4500
      );
      const latencyMs = Date.now() - t0;
      const ok = resp.ok || resp.status === 404;
      return {
        status: ok ? "online" : "error",
        httpStatus: resp.status,
        latencyMs,
        projectId: FIREBASE_CONFIG.projectId,
        databaseId: FIREBASE_CONFIG.databaseId
      };
    } catch (err) {
      return {
        status: "offline",
        httpStatus: 0,
        latencyMs: Date.now() - t0,
        error: err?.message || "Connection error",
        projectId: FIREBASE_CONFIG.projectId,
        databaseId: FIREBASE_CONFIG.databaseId
      };
    }
  }

  async function probeApi(name, fn) {
    const t0 = Date.now();
    try {
      const status = await fn();
      return { name, ok: status >= 200 && status < 400, status, latencyMs: Date.now() - t0 };
    } catch (err) {
      return {
        name,
        ok: false,
        status: 0,
        latencyMs: Date.now() - t0,
        error: err?.name === "AbortError" ? "Timeout" : String(err?.message || "Error").slice(0, 120)
      };
    }
  }

  const [zeus, dark, omega, database, anilist, jikan, tvmaze, archive] = await Promise.all([
    probeTier("ZEUS", [OPEN_STREAMS.SINTEL_MP4, OPEN_STREAMS.MUX_HLS]),
    probeTier("DARK", [OPEN_STREAMS.TOS_HLS, OPEN_STREAMS.TEARS_MP4]),
    probeTier("OMEGA", [OPEN_STREAMS.MUX_HLS, OPEN_STREAMS.TOS_DASH]),
    probeFirestore(),
    probeApi("AniList", async () => {
      const r = await fetchWithTimeout(
        fetchImpl,
        "https://graphql.anilist.co",
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ query: "{ Page(perPage: 1) { media(type: ANIME) { id } } }" })
        },
        4000
      );
      return r.status;
    }),
    probeApi("Jikan", async () => {
      const r = await fetchWithTimeout(
        fetchImpl,
        "https://api.jikan.moe/v4/top/anime?limit=1",
        { headers: { "User-Agent": "AnimeVerse-Web/4.0" } },
        4000
      );
      return r.status;
    }),
    probeApi("TVMaze", async () => {
      const r = await fetchWithTimeout(
        fetchImpl,
        "https://api.tvmaze.com/shows/83",
        { headers: { "User-Agent": "AnimeVerse-Web/4.0" } },
        4000
      );
      return r.status;
    }),
    probeApi("Archive.org", async () => {
      const r = await fetchWithTimeout(
        fetchImpl,
        "https://archive.org/advancedsearch.php?q=Sintel&rows=1&output=json",
        { headers: { "User-Agent": "AnimeVerse-Web/4.0" } },
        4000
      );
      return r.status;
    })
  ]);

  return {
    checkedAt,
    servers: {
      zeus,
      dark,
      omega: { ...omega, membershipEnforced: true }
    },
    database,
    apis: [anilist, jikan, tvmaze, archive],
    playerCapabilities: {
      formats: ["MP4", "HLS (.m3u8)", "MPEG-DASH (.mpd)", "WebM"],
      failover: true,
      autoRetry: true,
      subtitles: ["WebVTT (.vtt)", "SubRip (.srt -> .vtt)"]
    },
    recentErrors: recentErrors.slice(-20)
  };
}
