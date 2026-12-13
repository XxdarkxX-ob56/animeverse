package com.example.data.catalog

import com.example.data.model.AnimeStatus
import com.example.data.model.AnimeSummary
import com.example.data.model.EpisodeUi
import com.example.data.model.MediaCategory
import com.example.data.model.OfficialPlatformLink

/**
 * Curated open-license (Creative Commons / Public Domain / Official Adaptive HLS) items with
 * verified playable video streams + backup authorized mirrors, alongside real AniList, MyAnimeList/Jikan,
 * and TVMaze catalog metadata for Dragon Ball (full saga), Los Simpson (all seasons & specials), and classics.
 */
object SeedCatalog {

    val allGenresEs: List<String> = listOf(
        "Acción",
        "Aventura",
        "Romance",
        "Comedia",
        "Fantasía",
        "Isekai",
        "Terror",
        "Ciencia ficción",
        "Artes marciales",
        "Reencarnación",
        "Magia",
        "Sobrenatural"
    )

    val jikanGenreIdsBySpanishName: Map<String, Int> = mapOf(
        "Acción" to 1,
        "Aventura" to 2,
        "Comedia" to 4,
        "Fantasía" to 10,
        "Terror" to 14,
        "Romance" to 22,
        "Ciencia ficción" to 24,
        "Sobrenatural" to 37,
        "Artes marciales" to 17,
        "Isekai" to 62,
        "Reencarnación" to 72,
        "Magia" to 10
    )

    fun spanishGenreToAniList(genreEs: String?): String? = when (genreEs) {
        "Acción" -> "Action"
        "Aventura" -> "Adventure"
        "Romance" -> "Romance"
        "Comedia" -> "Comedy"
        "Fantasía" -> "Fantasy"
        "Isekai" -> "Fantasy"
        "Terror" -> "Horror"
        "Ciencia ficción" -> "Sci-Fi"
        "Sobrenatural" -> "Supernatural"
        "Artes marciales" -> "Action"
        "Reencarnación" -> "Fantasy"
        "Magia" -> "Fantasy"
        else -> null
    }

    fun translateGenreToSpanish(raw: String): String = when (raw.lowercase()) {
        "action" -> "Acción"
        "adventure" -> "Aventura"
        "romance" -> "Romance"
        "comedy", "family" -> "Comedia"
        "fantasy" -> "Fantasía"
        "isekai" -> "Isekai"
        "horror", "psychological", "thriller" -> "Terror"
        "sci-fi" -> "Ciencia ficción"
        "martial arts" -> "Artes marciales"
        "reincarnation" -> "Reencarnación"
        "magic", "mahou shoujo" -> "Magia"
        "supernatural", "mystery" -> "Sobrenatural"
        else -> raw
    }

    fun isBrokenLegacyUrl(url: String): Boolean =
        url.contains("commondatastorage.googleapis.com/gtv-videos-bucket/sample/", ignoreCase = true) ||
            url.contains("3/3e/Namakura_Gatana", ignoreCase = true)

    private const val MUX_HLS = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private const val APPLE_MULTI_HLS = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"
    private const val APPLE_16X9_HLS = "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9/bipbop_16x9_variant.m3u8"
    private const val TOS_HLS = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
    private const val TOS_DASH = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.mpd"
    private const val ED_HLS = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8"

    private const val SINTEL_MP4 = "https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4"
    private const val SINTEL_HD_MP4 = "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4"
    private const val TEARS_MP4 = "https://archive.org/download/Tears-of-Steel/tears_of_steel_720p_512kb.mp4"
    private const val ELEPHANTS_MP4 = "https://archive.org/download/ElephantsDream/ed_hd_512kb.mp4"
    private const val BUNNY_MP4 = "https://archive.org/download/BigBuckBunny_328/BigBuckBunny_512kb.mp4"
    private const val EXO_BUNNY_MP4 = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"
    private const val BBB_HLS = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8"
    private const val BBB_DASH = "https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd"

    private const val NAMAKURA_MP4 = "https://archive.org/download/namakura-gatana-1917/Namakura%20Gatana%201917%20restoration.mp4"
    private const val NAMAKURA_RESTORED_MP4 = "https://archive.org/download/kouichi-junichi-namakura-gatana-1917-4-minute-restored-version/Kouichi_Jun'ichi_-_Namakura_Gatana_(1917)_-_4-minute_restored_version.mp4"
    private const val NAMAKURA_WEBM = "https://archive.org/download/kouichi-junichi-namakura-gatana-1917-4-minute-restored-version/Kouichi_Jun'ichi_-_Namakura_Gatana_(1917)_-_4-minute_restored_version.webm"

    private const val SINTEL_COVER = "https://durian.blender.org/wp-content/uploads/2010/09/sintel_poster.jpg"
    private const val SINTEL_BANNER = "https://durian.blender.org/wp-content/uploads/2010/06/05.8b_comp_000272.jpg"
    private const val NAMAKURA_COVER = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1d/Namakura_Gatana_with_music.webm/960px-Namakura_Gatana_with_music.webm.jpg"
    private const val TEARS_COVER = "https://archive.org/services/img/Tears-of-Steel"
    private const val ELEPHANTS_COVER = "https://archive.org/services/img/ElephantsDream"
    private const val BUNNY_COVER = "https://peach.blender.org/wp-content/uploads/title_anouncement.jpg"
    private const val HLS_COVER = "https://archive.org/services/img/Sintel"
    private const val HORIZONS_COVER = "https://media.w3.org/2010/05/sintel/poster.png"

    val openLicenseCatalog: List<AnimeSummary> = listOf(
        AnimeSummary(
            id = "open_sintel",
            title = "Sintel — Crónicas del Dragón",
            synopsis = "Serie de fantasía oscura y artes marciales bajo licencia abierta Creative Commons. Sintel recorre tierras heladas enfrentando guardianes ancestrales para rescatar a su dragón Scales.",
            coverUrl = SINTEL_COVER,
            bannerUrl = SINTEL_BANNER,
            genres = listOf("Acción", "Aventura", "Fantasía", "Artes marciales"),
            year = 2024,
            status = AnimeStatus.Finished,
            seasonsCount = 2,
            episodesCount = 4,
            rating = 9.0,
            popularityRank = 1,
            languages = listOf("Español Latino", "Español Castellano", "Japonés", "Inglés"),
            mediaCategory = MediaCategory.SERIES,
            officialLinks = listOf(
                OfficialPlatformLink("Blender Open Movie (CC-BY)", "https://studio.blender.org/films/sintel/", true)
            ),
            featured = true,
            weeklyPick = true,
            premiere = true,
            isFromCatalog = true,
            hasPlayableSource = true
        ),
        AnimeSummary(
            id = "open_namakura_gatana",
            title = "Namakura Gatana (Anime Clásico 1917)",
            synopsis = "Clásico histórico del anime japonés en dominio público creado por Jun'ichi Kōuchi en 1917. Un samurái compra una katana sin filo y descubre cómicamente que no puede derrotar ni a los transeúntes.",
            coverUrl = NAMAKURA_COVER,
            bannerUrl = NAMAKURA_COVER,
            genres = listOf("Comedia", "Artes marciales", "Acción"),
            year = 1917,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 2,
            rating = 8.7,
            popularityRank = 2,
            languages = listOf("Japonés", "Español Latino"),
            mediaCategory = MediaCategory.MOVIE,
            officialLinks = listOf(
                OfficialPlatformLink("Wikimedia Commons (Dominio Público)", "https://commons.wikimedia.org/wiki/File:Namakura_Gatana_with_music.webm", true)
            ),
            featured = false,
            weeklyPick = false,
            premiere = false,
            isFromCatalog = true,
            hasPlayableSource = true
        ),
        AnimeSummary(
            id = "open_tears_of_steel",
            title = "Tears of Steel: Neo-Ámsterdam",
            synopsis = "Acción ciberpunk y ciencia ficción con licencia abierta CC-BY. Guerreros y científicos unen fuerzas en una metrópoli futurista sitiada por inteligencias mecánicas.",
            coverUrl = TEARS_COVER,
            bannerUrl = TEARS_COVER,
            genres = listOf("Ciencia ficción", "Acción", "Sobrenatural"),
            year = 2024,
            status = AnimeStatus.Airing,
            seasonsCount = 1,
            episodesCount = 3,
            rating = 8.6,
            popularityRank = 3,
            languages = listOf("Español Latino", "Inglés", "Japonés"),
            mediaCategory = MediaCategory.SERIES,
            officialLinks = listOf(
                OfficialPlatformLink("Blender Studio (CC-BY)", "https://studio.blender.org/films/tears-of-steel/", true)
            ),
            featured = true,
            weeklyPick = false,
            premiere = true,
            isFromCatalog = true,
            hasPlayableSource = true
        ),
        AnimeSummary(
            id = "open_elephants_dream",
            title = "Elephants Dream: Máquina Onírica",
            synopsis = "Obra surrealista de ciencia ficción y terror psicológico (CC-BY). Proog y Emo exploran una colosal estructura viviente llena de engranajes y portales dimensionales.",
            coverUrl = ELEPHANTS_COVER,
            bannerUrl = ELEPHANTS_COVER,
            genres = listOf("Ciencia ficción", "Terror", "Sobrenatural", "Isekai"),
            year = 2023,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 2,
            rating = 8.4,
            popularityRank = 4,
            languages = listOf("Español Latino", "Inglés", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            officialLinks = listOf(
                OfficialPlatformLink("Orange Open Movie (CC-BY)", "https://orange.blender.org/", true)
            ),
            featured = false,
            weeklyPick = false,
            premiere = false,
            isFromCatalog = true,
            hasPlayableSource = true
        ),
        AnimeSummary(
            id = "open_hls_showcase",
            title = "Cosmos HLS: Portal Multi-Audio",
            synopsis = "Transmisión adaptativa HLS multi-idioma y con subtítulos integrados y cambio de calidad en vivo (1080p/720p/480p).",
            coverUrl = HLS_COVER,
            bannerUrl = SINTEL_BANNER,
            genres = listOf("Magia", "Fantasía", "Isekai", "Reencarnación"),
            year = 2025,
            status = AnimeStatus.Airing,
            seasonsCount = 1,
            episodesCount = 3,
            rating = 9.1,
            popularityRank = 5,
            languages = listOf("Inglés", "Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.SERIES,
            featured = false,
            weeklyPick = true,
            premiere = true,
            isFromCatalog = true,
            hasPlayableSource = true
        ),
        AnimeSummary(
            id = "open_big_buck_bunny",
            title = "El Guardián del Bosque",
            synopsis = "Aventura y comedia animada bajo licencia Creative Commons. Un guardián pacífico defiende su santuario natural con trampas ingeniosas.",
            coverUrl = BUNNY_COVER,
            bannerUrl = BUNNY_COVER,
            genres = listOf("Comedia", "Aventura", "Fantasía"),
            year = 2022,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 2,
            rating = 8.3,
            popularityRank = 6,
            languages = listOf("Español Latino", "Inglés"),
            mediaCategory = MediaCategory.MOVIE,
            officialLinks = listOf(
                OfficialPlatformLink("Blender Open Movie (CC-BY)", "https://peach.blender.org/", true)
            ),
            featured = false,
            weeklyPick = false,
            premiere = false,
            isFromCatalog = true,
            hasPlayableSource = true
        ),
        AnimeSummary(
            id = "open_escape_horizons",
            title = "Horizontes de Neón: Especiales",
            synopsis = "Antología de cortos de acción, romance y velocidad en mundos paralelos con episodios ligeros de carga instantánea.",
            coverUrl = HORIZONS_COVER,
            bannerUrl = SINTEL_BANNER,
            genres = listOf("Romance", "Acción", "Reencarnación", "Aventura"),
            year = 2025,
            status = AnimeStatus.Airing,
            seasonsCount = 1,
            episodesCount = 4,
            rating = 8.5,
            popularityRank = 7,
            languages = listOf("Español Latino", "Japonés", "Inglés"),
            mediaCategory = MediaCategory.SPECIAL,
            featured = false,
            weeklyPick = false,
            premiere = true,
            isFromCatalog = true,
            hasPlayableSource = true
        )
    )

    val openLicenseEpisodesByAnimeId: Map<String, List<EpisodeUi>> = mapOf(
        "open_sintel" to listOf(
            EpisodeUi(
                id = "open_sintel_s1_e1",
                animeId = "open_sintel",
                seasonNumber = 1,
                episodeNumber = 1,
                title = "Episodio 1: La Búsqueda de Scales",
                synopsis = "Sintel cruza montañas nevadas enfrentando peligros ancestrales para hallar a su dragón perdido.",
                thumbnailUrl = SINTEL_BANNER,
                durationSeconds = 888,
                videoUrl = SINTEL_MP4,
                languages = listOf("Español Latino", "Español Castellano", "Japonés", "Inglés"),
                audioUrls = mapOf(
                    "Español Latino" to SINTEL_MP4,
                    "Inglés" to SINTEL_MP4,
                    "Español Castellano" to SINTEL_HD_MP4,
                    "Japonés" to MUX_HLS
                ),
                subtitleUrls = mapOf(
                    "Español" to "animeverse://subtitles/open_sintel_s1_e1/es.vtt",
                    "English" to "animeverse://subtitles/open_sintel_s1_e1/en.vtt"
                ),
                fallbackVideoUrls = listOf(SINTEL_HD_MP4, MUX_HLS)
            ),
            EpisodeUi(
                id = "open_sintel_s1_e2",
                animeId = "open_sintel",
                seasonNumber = 1,
                episodeNumber = 2,
                title = "Episodio 2: El Santuario del Norte",
                synopsis = "Transmisión adaptativa HLS multi-calidad con cambio de resolución en vivo.",
                thumbnailUrl = SINTEL_COVER,
                durationSeconds = 596,
                videoUrl = MUX_HLS,
                languages = listOf("Inglés", "Japonés", "Español Latino"),
                fallbackVideoUrls = listOf(APPLE_16X9_HLS, SINTEL_HD_MP4)
            ),
            EpisodeUi(
                id = "open_sintel_s2_e1",
                animeId = "open_sintel",
                seasonNumber = 2,
                episodeNumber = 1,
                title = "T2 Ep. 1: La Llama Despierta",
                synopsis = "Temporada 2 — El origen de la orden de los guardianes del dragón.",
                thumbnailUrl = SINTEL_BANNER,
                durationSeconds = 52,
                videoUrl = SINTEL_HD_MP4,
                languages = listOf("Español Latino", "Japonés"),
                fallbackVideoUrls = listOf(SINTEL_MP4, MUX_HLS)
            ),
            EpisodeUi(
                id = "open_sintel_s2_e2",
                animeId = "open_sintel",
                seasonNumber = 2,
                episodeNumber = 2,
                title = "T2 Ep. 2: Ecos del Abismo",
                synopsis = "Temporada 2 — Sintel enfrenta la prueba final del templo.",
                thumbnailUrl = HORIZONS_COVER,
                durationSeconds = 52,
                videoUrl = MUX_HLS,
                languages = listOf("Español Latino", "Japonés"),
                fallbackVideoUrls = listOf(SINTEL_HD_MP4, SINTEL_MP4)
            )
        ),
        "open_namakura_gatana" to listOf(
            EpisodeUi(
                id = "open_namakura_s1_e1",
                animeId = "open_namakura_gatana",
                seasonNumber = 1,
                episodeNumber = 1,
                title = "Episodio 1: La Katana Sin Filo (Con Música)",
                synopsis = "Versión restaurada en dominio público del clásico anime japonés de 1917.",
                thumbnailUrl = NAMAKURA_COVER,
                durationSeconds = 240,
                videoUrl = NAMAKURA_MP4,
                languages = listOf("Japonés", "Español Latino"),
                fallbackVideoUrls = listOf(NAMAKURA_RESTORED_MP4, NAMAKURA_WEBM)
            ),
            EpisodeUi(
                id = "open_namakura_s1_e2",
                animeId = "open_namakura_gatana",
                seasonNumber = 1,
                episodeNumber = 2,
                title = "Episodio 2: Edición Restaurada 4 Minutos",
                synopsis = "Copia restaurada original archivada por el Museo Nacional de Cine.",
                thumbnailUrl = NAMAKURA_COVER,
                durationSeconds = 240,
                videoUrl = NAMAKURA_RESTORED_MP4,
                languages = listOf("Japonés"),
                fallbackVideoUrls = listOf(NAMAKURA_WEBM, NAMAKURA_MP4)
            )
        ),
        "open_tears_of_steel" to listOf(
            EpisodeUi(
                id = "open_tos_s1_e1",
                animeId = "open_tears_of_steel",
                seasonNumber = 1,
                episodeNumber = 1,
                title = "Episodio 1: La Torre del Tiempo",
                synopsis = "Thom y Celia se reencuentran en medio de la rebelión mecánica de Neo-Ámsterdam.",
                thumbnailUrl = TEARS_COVER,
                durationSeconds = 734,
                videoUrl = TOS_HLS,
                languages = listOf("Inglés", "Español Latino", "Japonés"),
                audioUrls = mapOf(
                    "Inglés" to TOS_HLS,
                    "Español Latino" to TEARS_MP4,
                    "Japonés" to TOS_DASH
                ),
                subtitleUrls = mapOf(
                    "Español" to "animeverse://subtitles/open_tos_s1_e1/es.vtt",
                    "English" to "animeverse://subtitles/open_tos_s1_e1/en.vtt"
                ),
                fallbackVideoUrls = listOf(TEARS_MP4, TOS_DASH, MUX_HLS)
            ),
            EpisodeUi(
                id = "open_tos_s1_e2",
                animeId = "open_tears_of_steel",
                seasonNumber = 1,
                episodeNumber = 2,
                title = "Episodio 2: Protocolo Cyber (MP4)",
                synopsis = "Versión directa MP4 del capítulo ciberpunk.",
                thumbnailUrl = TEARS_COVER,
                durationSeconds = 734,
                videoUrl = TEARS_MP4,
                languages = listOf("Inglés", "Japonés", "Español Latino"),
                subtitleUrls = mapOf(
                    "Español" to "animeverse://subtitles/open_tos_s1_e2/es.vtt",
                    "English" to "animeverse://subtitles/open_tos_s1_e2/en.vtt"
                ),
                fallbackVideoUrls = listOf(TOS_HLS, TOS_DASH, MUX_HLS)
            ),
            EpisodeUi(
                id = "open_tos_s1_e3",
                animeId = "open_tears_of_steel",
                seasonNumber = 1,
                episodeNumber = 3,
                title = "Episodio 3: Fuga en el Reactor (DASH)",
                synopsis = "Transmisión adaptativa MPEG-DASH (.mpd) multi-resolución con respaldo HLS.",
                thumbnailUrl = TEARS_COVER,
                durationSeconds = 734,
                videoUrl = TOS_DASH,
                languages = listOf("Español Latino", "Inglés"),
                subtitleUrls = mapOf(
                    "Español" to "animeverse://subtitles/open_tos_s1_e3/es.vtt",
                    "English" to "animeverse://subtitles/open_tos_s1_e3/en.vtt"
                ),
                fallbackVideoUrls = listOf(TOS_HLS, TEARS_MP4, MUX_HLS)
            )
        ),
        "open_elephants_dream" to listOf(
            EpisodeUi(
                id = "open_ed_s1_e1",
                animeId = "open_elephants_dream",
                seasonNumber = 1,
                episodeNumber = 1,
                title = "Episodio 1: La Máquina Viviente (HLS)",
                synopsis = "Proog guía a Emo por los niveles más profundos del coloso mecánico.",
                thumbnailUrl = ELEPHANTS_COVER,
                durationSeconds = 653,
                videoUrl = ED_HLS,
                languages = listOf("Inglés", "Español Latino", "Japonés"),
                audioUrls = mapOf(
                    "Inglés" to ED_HLS,
                    "Español Latino" to ELEPHANTS_MP4,
                    "Japonés" to ED_HLS
                ),
                fallbackVideoUrls = listOf(ELEPHANTS_MP4, MUX_HLS)
            ),
            EpisodeUi(
                id = "open_ed_s1_e2",
                animeId = "open_elephants_dream",
                seasonNumber = 1,
                episodeNumber = 2,
                title = "Episodio 2: Colapso Dimensional (MP4)",
                synopsis = "Edición completa en MP4 de alta compatibilidad.",
                thumbnailUrl = ELEPHANTS_COVER,
                durationSeconds = 653,
                videoUrl = ELEPHANTS_MP4,
                languages = listOf("Español Latino", "Inglés"),
                fallbackVideoUrls = listOf(ED_HLS)
            )
        ),
        "open_hls_showcase" to listOf(
            EpisodeUi(
                id = "open_hls_s1_e1",
                animeId = "open_hls_showcase",
                seasonNumber = 1,
                episodeNumber = 1,
                title = "Episodio 1: Stream Multi-Audio & Subtítulos",
                synopsis = "Flujo HLS maestro con pistas de audio seleccionables, subtítulos integrados y múltiples calidades adaptativas.",
                thumbnailUrl = HLS_COVER,
                durationSeconds = 600,
                videoUrl = APPLE_MULTI_HLS,
                languages = listOf("Inglés", "Español Latino", "Español Castellano", "Japonés"),
                fallbackVideoUrls = listOf(MUX_HLS, APPLE_16X9_HLS)
            ),
            EpisodeUi(
                id = "open_hls_s1_e2",
                animeId = "open_hls_showcase",
                seasonNumber = 1,
                episodeNumber = 2,
                title = "Episodio 2: Flujo Mux 1080p",
                synopsis = "Flujo HLS adaptativo de alto bitrate para validar calidad automática y manual.",
                thumbnailUrl = SINTEL_BANNER,
                durationSeconds = 596,
                videoUrl = MUX_HLS,
                languages = listOf("Inglés", "Japonés"),
                fallbackVideoUrls = listOf(APPLE_16X9_HLS, SINTEL_MP4)
            ),
            EpisodeUi(
                id = "open_hls_s1_e3",
                animeId = "open_hls_showcase",
                seasonNumber = 1,
                episodeNumber = 3,
                title = "Episodio 3: Destello Estelar 16:9",
                synopsis = "Transmisión HLS adaptativa optimizada para pantallas panorámicas.",
                thumbnailUrl = SINTEL_COVER,
                durationSeconds = 1800,
                videoUrl = APPLE_16X9_HLS,
                languages = listOf("Español Latino", "Inglés"),
                fallbackVideoUrls = listOf(MUX_HLS, APPLE_MULTI_HLS)
            )
        ),
        "open_big_buck_bunny" to listOf(
            EpisodeUi(
                id = "open_bbb_s1_e1",
                animeId = "open_big_buck_bunny",
                seasonNumber = 1,
                episodeNumber = 1,
                title = "Episodio 1: El Despertar del Bosque",
                synopsis = "La aventura completa en alta definición.",
                thumbnailUrl = BUNNY_COVER,
                durationSeconds = 596,
                videoUrl = BUNNY_MP4,
                languages = listOf("Español Latino", "Inglés"),
                audioUrls = mapOf(
                    "Español Latino" to BUNNY_MP4,
                    "Inglés" to EXO_BUNNY_MP4
                ),
                fallbackVideoUrls = listOf(BBB_HLS, BBB_DASH, EXO_BUNNY_MP4, MUX_HLS)
            ),
            EpisodeUi(
                id = "open_bbb_s1_e2",
                animeId = "open_big_buck_bunny",
                seasonNumber = 1,
                episodeNumber = 2,
                title = "Episodio 2: Diversión en el Claro",
                synopsis = "Episodio especial de comedia.",
                thumbnailUrl = BUNNY_COVER,
                durationSeconds = 33,
                videoUrl = EXO_BUNNY_MP4,
                languages = listOf("Español Latino", "Inglés"),
                fallbackVideoUrls = listOf(BUNNY_MP4, BBB_HLS, BBB_DASH, TOS_HLS)
            )
        ),
        "open_escape_horizons" to listOf(
            EpisodeUi(
                id = "open_eh_s1_e1",
                animeId = "open_escape_horizons",
                seasonNumber = 1,
                episodeNumber = 1,
                title = "Episodio 1: Escape Nocturno",
                synopsis = "Primera misión de infiltración.",
                thumbnailUrl = HORIZONS_COVER,
                durationSeconds = 52,
                videoUrl = SINTEL_HD_MP4,
                languages = listOf("Español Latino", "Japonés"),
                fallbackVideoUrls = listOf(MUX_HLS, SINTEL_MP4)
            ),
            EpisodeUi(
                id = "open_eh_s1_e2",
                animeId = "open_escape_horizons",
                seasonNumber = 1,
                episodeNumber = 2,
                title = "Episodio 2: Velocidad Neón",
                synopsis = "Persecución por el bosque paralelo.",
                thumbnailUrl = BUNNY_COVER,
                durationSeconds = 60,
                videoUrl = EXO_BUNNY_MP4,
                languages = listOf("Español Latino", "Japonés"),
                fallbackVideoUrls = listOf(BUNNY_MP4, TOS_HLS)
            ),
            EpisodeUi(
                id = "open_eh_s1_e3",
                animeId = "open_escape_horizons",
                seasonNumber = 1,
                episodeNumber = 3,
                title = "Episodio 3: Fuego Carmesí",
                synopsis = "Duelo bajo la lluvia eléctrica.",
                thumbnailUrl = SINTEL_BANNER,
                durationSeconds = 52,
                videoUrl = SINTEL_MP4,
                languages = listOf("Español Latino", "Japonés"),
                fallbackVideoUrls = listOf(SINTEL_HD_MP4, MUX_HLS)
            ),
            EpisodeUi(
                id = "open_eh_s1_e4",
                animeId = "open_escape_horizons",
                seasonNumber = 1,
                episodeNumber = 4,
                title = "Episodio 4: Fusión Total",
                synopsis = "Clímax de la primera temporada en HLS.",
                thumbnailUrl = TEARS_COVER,
                durationSeconds = 734,
                videoUrl = TOS_HLS,
                languages = listOf("Español Latino", "Japonés"),
                fallbackVideoUrls = listOf(TEARS_MP4, MUX_HLS)
            )
        )
    )

    // --- Official Franchise Catalogs (Dragon Ball Full Franchise + Los Simpson + Classics) ---

    private val crunchyrollDbLinks = listOf(
        OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/search?q=Dragon%20Ball", true)
    )

    private val simpsonsOfficialLinks = listOf(
        OfficialPlatformLink("Disney+ (Oficial)", "https://www.disneyplus.com/series/the-simpsons/21S6h4G0s5E8", true),
        OfficialPlatformLink("FOX / TVMaze Ficha", "https://www.tvmaze.com/shows/83/the-simpsons", false)
    )

    val dragonBallFranchiseCatalog: List<AnimeSummary> = listOf(
        // SERIES
        AnimeSummary(
            id = "mal_223",
            malId = 223,
            anilistId = 223,
            title = "Dragon Ball",
            synopsis = "El joven Goku, un niño con cola de mono y fuerza sobrehumana, acompaña a Bulma en la búsqueda de las siete Esferas del Dragón mientras entrena artes marciales con el Maestro Roshi.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx223-scE5uJfXqqj8.png",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1887/92364.jpg",
            genres = listOf("Acción", "Aventura", "Comedia", "Fantasía", "Artes marciales"),
            year = 1986,
            status = AnimeStatus.Finished,
            seasonsCount = 5,
            episodesCount = 153,
            rating = 8.0,
            popularityRank = 9,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.SERIES,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/G8DHV7W21/dragon-ball", true),
                OfficialPlatformLink("Hulu", "https://www.hulu.com/series/dragon-ball", true)
            )
        ),
        AnimeSummary(
            id = "mal_813",
            malId = 813,
            anilistId = 813,
            title = "Dragon Ball Z",
            synopsis = "Cinco años después del torneo de artes marciales, Goku descubre su origen saiyajin y defiende la Tierra junto a Gohan, Vegeta y Piccolo contra amenazas galácticas como Freezer, Cell y Majin Buu.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx813-ZhnFNOeCU5dQ.png",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1277/142022.jpg",
            genres = listOf("Acción", "Artes marciales", "Aventura", "Fantasía", "Sobrenatural"),
            year = 1989,
            status = AnimeStatus.Finished,
            seasonsCount = 9,
            episodesCount = 291,
            rating = 8.2,
            popularityRank = 8,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.SERIES,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/G9VHN9PPW/dragon-ball-z", true)
            )
        ),
        AnimeSummary(
            id = "mal_225",
            malId = 225,
            anilistId = 225,
            title = "Dragon Ball GT",
            synopsis = "Convertido nuevamente en niño por un deseo accidental con las Esferas de Estrellas Negras, Goku viaja por el universo junto a Pan y Trunks enfrentando a Baby, Super 17 y los Dragones Oscuros.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx225-pzkDUVy7tKxH.png",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx225-pzkDUVy7tKxH.png",
            genres = listOf("Acción", "Aventura", "Fantasía", "Ciencia ficción"),
            year = 1996,
            status = AnimeStatus.Finished,
            seasonsCount = 2,
            episodesCount = 64,
            rating = 6.9,
            popularityRank = 28,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.SERIES,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GYQ4MW246/dragon-ball-gt", true),
                OfficialPlatformLink("Hulu", "https://www.hulu.com/series/dragon-ball-gt", true)
            )
        ),
        AnimeSummary(
            id = "mal_6033",
            malId = 6033,
            anilistId = 6033,
            title = "Dragon Ball Z Kai",
            synopsis = "Versión remasterizada en alta definición y ritmo fiel al manga original de Akira Toriyama que abarca desde la Saga Saiyajin hasta la derrota de Cell.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx6033-TKDWyjZN3dXk.png",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx6033-TKDWyjZN3dXk.png",
            genres = listOf("Acción", "Artes marciales", "Aventura", "Fantasía"),
            year = 2009,
            status = AnimeStatus.Finished,
            seasonsCount = 4,
            episodesCount = 97,
            rating = 7.8,
            popularityRank = 29,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.SERIES,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Max", "https://www.max.com/", true),
                OfficialPlatformLink("Hulu", "https://www.hulu.com/series/dragon-ball-z-kai", true)
            )
        ),
        AnimeSummary(
            id = "mal_22777",
            malId = 22777,
            anilistId = 20635,
            title = "Dragon Ball Z Kai: The Final Chapters (2014)",
            synopsis = "Continuación remasterizada de Dragon Ball Z Kai dedicada por completo a la saga del Torneo Mundial y el despertar de Majin Buu.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx20635-gUYy4KZfYRb0.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx20635-gUYy4KZfYRb0.jpg",
            genres = listOf("Acción", "Artes marciales", "Aventura", "Fantasía"),
            year = 2014,
            status = AnimeStatus.Finished,
            seasonsCount = 3,
            episodesCount = 69,
            rating = 7.7,
            popularityRank = 30,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.SERIES,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Max", "https://www.max.com/", true)
            )
        ),
        AnimeSummary(
            id = "mal_30694",
            malId = 30694,
            anilistId = 21175,
            title = "Dragon Ball Super",
            synopsis = "Tras la derrota de Majin Buu, la llegada de Bills, el Dios de la Destrucción, despierta nuevas transformaciones divinas, el regreso de Trunks del Futuro y el Torneo de la Fuerza entre universos.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx21175-EH06qlfF8TnB.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/7/74606.jpg",
            genres = listOf("Acción", "Artes marciales", "Aventura", "Fantasía", "Ciencia ficción"),
            year = 2015,
            status = AnimeStatus.Finished,
            seasonsCount = 5,
            episodesCount = 131,
            rating = 7.5,
            popularityRank = 10,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.SERIES,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GR19V7816/dragon-ball-super", true),
                OfficialPlatformLink("Adult Swim", "https://www.adultswim.com/videos/dragon-ball-super", true)
            ),
            premiere = true
        ),
        AnimeSummary(
            id = "mal_56894",
            malId = 56894,
            anilistId = 170083,
            title = "Dragon Ball DAIMA",
            synopsis = "Última obra con historia original de Akira Toriyama. Debido a una conspiración en el Reino Demoníaco, Goku y sus amigos se ven encogidos y emprenden un épico viaje hacia un mundo desconocido.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx170083-GTwRrhTApcLR.png",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx170083-GTwRrhTApcLR.png",
            genres = listOf("Acción", "Aventura", "Fantasía", "Comedia"),
            year = 2024,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 20,
            rating = 8.1,
            popularityRank = 11,
            languages = listOf("Japonés", "Español Latino", "Inglés"),
            mediaCategory = MediaCategory.SERIES,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GG5H5XQ35/dragon-ball-daima", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/81943491", true),
                OfficialPlatformLink("Hulu", "https://www.hulu.com/series/dragon-ball-daima", true)
            ),
            premiere = true
        ),

        // PELÍCULAS DRAGON BALL
        AnimeSummary(
            id = "mal_502",
            malId = 502,
            anilistId = 502,
            title = "Dragon Ball: La Leyenda de Shenron",
            synopsis = "Primera película de Dragon Ball. El tirano Rey Gurumes busca los rubíes de sangre mientras Bulma, Goku, Oolong y Yamcha intentan reunir las Esferas del Dragón.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/502-qMhEQOjbNK0w.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/502-qMhEQOjbNK0w.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía", "Comedia"),
            year = 1986,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.9,
            popularityRank = 45,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_891",
            malId = 891,
            anilistId = 891,
            title = "Dragon Ball: La Bella Durmiente en el Castillo del Mal",
            synopsis = "Como prueba del Maestro Roshi, Goku y Krilin deben rescatar a una misteriosa princesa cautiva en el Castillo de Lucifer.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/n891-OBrwN8w6ffyD.png",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/n891-OBrwN8w6ffyD.png",
            genres = listOf("Acción", "Aventura", "Comedia", "Fantasía"),
            year = 1987,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.9,
            popularityRank = 46,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_892",
            malId = 892,
            anilistId = 892,
            title = "Dragon Ball: Aventura Mística",
            synopsis = "Goku y Krilin participan en el torneo del Imperio Mifan, donde Chaoz es emperador bajo la manipulación de Tsuru-Sennin y Tao Pai Pai.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/nx892-qSAVWaHQzBwE.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/nx892-qSAVWaHQzBwE.jpg",
            genres = listOf("Acción", "Aventura", "Comedia", "Fantasía"),
            year = 1988,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.0,
            popularityRank = 47,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_894",
            malId = 894,
            anilistId = 894,
            title = "Dragon Ball Z: ¡Devuélvanme a mi Gohan!",
            synopsis = "Garlic Jr. secuestra a Gohan para arrebatarle la esfera de cuatro estrellas y obtener la inmortalidad, obligando a Goku y Piccolo a aliarse.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/894-9eA7z7CyNMms.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/894-9eA7z7CyNMms.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía", "Artes marciales"),
            year = 1989,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.9,
            popularityRank = 48,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_895",
            malId = 895,
            anilistId = 895,
            title = "Dragon Ball Z: El Hombre más Fuerte del Mundo",
            synopsis = "El Dr. Willow despierta del hielo buscando transferir su cerebro al cuerpo del guerrero más poderoso de la Tierra.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/895-GuuZOIRCBHhI.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/895-GuuZOIRCBHhI.jpg",
            genres = listOf("Acción", "Ciencia ficción", "Aventura"),
            year = 1990,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.7,
            popularityRank = 49,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_896",
            malId = 896,
            anilistId = 896,
            title = "Dragon Ball Z: La Batalla Súper Decisiva (Turles)",
            synopsis = "Turles, un saiyajin idéntico a Goku, planta el Árbol Sagrado en la Tierra para absorber toda la energía vital del planeta.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/896.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/896.jpg",
            genres = listOf("Acción", "Aventura", "Ciencia ficción"),
            year = 1990,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.0,
            popularityRank = 50,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_897",
            malId = 897,
            anilistId = 897,
            title = "Dragon Ball Z: Goku es un Súper Saiyajin (Lord Slug)",
            synopsis = "El namekiano maligno Lord Slug congela la Tierra buscando la juventud eterna, desatando el poder oculto de Goku.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/897-XgUEvu807MpG.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/897-XgUEvu807MpG.jpg",
            genres = listOf("Acción", "Aventura", "Ciencia ficción"),
            year = 1991,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.6,
            popularityRank = 51,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_898",
            malId = 898,
            anilistId = 898,
            title = "Dragon Ball Z: Los Rivales más Poderosos (Cooler)",
            synopsis = "Cooler, el hermano mayor de Freezer, llega a la Tierra para vengar el honor de su familia y destruir al Súper Saiyajin.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/898.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/898.jpg",
            genres = listOf("Acción", "Artes marciales", "Ciencia ficción"),
            year = 1991,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.3,
            popularityRank = 52,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_899",
            malId = 899,
            anilistId = 899,
            title = "Dragon Ball Z: El Regreso de Cooler",
            synopsis = "Fusionado con la Estrella Big Gete, Metal Cooler ataca Nuevo Namek obligando a Goku y Vegeta a luchar hombro con hombro.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx899-iFXl5a1uH0IV.png",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx899-iFXl5a1uH0IV.png",
            genres = listOf("Acción", "Aventura", "Ciencia ficción"),
            year = 1992,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.0,
            popularityRank = 53,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_900",
            malId = 900,
            anilistId = 900,
            title = "Dragon Ball Z: La Pelea de los Tres Saiyajin",
            synopsis = "Los androides 13, 14 y 15 despiertan en una zona glaciar para eliminar a Goku, desencadenando la batalla contra Súper Androide 13.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/900-cNaooAiGtuYv.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/900-cNaooAiGtuYv.jpg",
            genres = listOf("Acción", "Ciencia ficción", "Artes marciales"),
            year = 1992,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.1,
            popularityRank = 54,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_901",
            malId = 901,
            anilistId = 901,
            title = "Dragon Ball Z: El Poder Invencible (Broly)",
            synopsis = "Paragus atrae a Vegeta al Planeta Nuevo Vegeta, donde el legendario Súper Saiyajin Broly desata un poder destructivo sin precedentes.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/901-gB41PQJWFXjp.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/901-gB41PQJWFXjp.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 1993,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.4,
            popularityRank = 55,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_902",
            malId = 902,
            anilistId = 902,
            title = "Dragon Ball Z: La Galaxia Corre Peligro (Bojack)",
            synopsis = "Durante el Torneo Intergaláctico, Bojack y los Guerreros de Plata rompen su sello, obligando a Gohan a liberar todo su potencial.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/902-OC9WhTInSUvU.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/902-OC9WhTInSUvU.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 1993,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.3,
            popularityRank = 56,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_903",
            malId = 903,
            anilistId = 903,
            title = "Dragon Ball Z: El Regreso del Guerrero Legendario",
            synopsis = "Broly despierta en la Tierra frente a Goten, Trunks y Videl, culminando en un inolvidable Kamehameha familiar junto a Gohan y Goku.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/903.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/903.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 1994,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.0,
            popularityRank = 57,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_904",
            malId = 904,
            anilistId = 904,
            title = "Dragon Ball Z: El Combate Final (Bio-Broly)",
            synopsis = "Goten, Trunks, la Androide 18 y Mr. Satán enfrentan un clon biotecnológico de Broly en una isla laboratorio.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/904-nuPbNMkv1uX2.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/904-nuPbNMkv1uX2.jpg",
            genres = listOf("Acción", "Ciencia ficción", "Aventura"),
            year = 1994,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.0,
            popularityRank = 58,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_905",
            malId = 905,
            anilistId = 905,
            title = "Dragon Ball Z: ¡La Fusión de Goku y Vegeta! (Janemba)",
            synopsis = "Un accidente en el Otro Mundo libera al demonio Janemba y resucita a antiguos villanos, dando origen por primera vez al guerrero Gogeta.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/905-T97prwPOeyxm.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/905-T97prwPOeyxm.jpg",
            genres = listOf("Acción", "Fantasía", "Comedia"),
            year = 1995,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.7,
            popularityRank = 59,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_906",
            malId = 906,
            anilistId = 906,
            title = "Dragon Ball Z: El Ataque del Dragón (Hildegarn)",
            synopsis = "Trunks forja una amistad con el héroe Tapion antes de que la caja musical libere al colosal monstruo Hildegarn, derrotado por el Puño del Dragón.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/906-TmrkEiLnm9nR.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/906-TmrkEiLnm9nR.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 1995,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.4,
            popularityRank = 60,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_893",
            malId = 893,
            anilistId = 893,
            title = "Dragon Ball: El Camino hacia el Poder",
            synopsis = "Película conmemorativa del 10.º aniversario que reimagina los orígenes de Goku, Bulma y el enfrentamiento contra la Patrulla Roja con animación renovada.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/b893-bzc4Y5KYngZJ.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/b893-bzc4Y5KYngZJ.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 1996,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.4,
            popularityRank = 61,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_14837",
            malId = 14837,
            anilistId = 14837,
            title = "Dragon Ball Z: La Batalla de los Dioses",
            synopsis = "Bills, el Dios de la Destrucción, despierta tras décadas en busca del Súper Saiyajin Dios, marcando el inicio de la era moderna de Dragon Ball.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/14837.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/14837.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 2013,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.4,
            popularityRank = 62,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/watch/G649Z398R/dragon-ball-z-battle-of-gods", true)
            )
        ),
        AnimeSummary(
            id = "mal_25389",
            malId = 25389,
            anilistId = 20778,
            title = "Dragon Ball Z: La Resurrección de Freezer",
            synopsis = "Freezer es revivido con las Esferas del Dragón y alcanza su forma Golden Freezer para invadir la Tierra con un ejército de mil soldados.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx20778-HYEes09iv8fJ.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx20778-HYEes09iv8fJ.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 2015,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.2,
            popularityRank = 63,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/", true)
            )
        ),
        AnimeSummary(
            id = "mal_36946",
            malId = 36946,
            anilistId = 101302,
            title = "Dragon Ball Super: Broly",
            synopsis = "Con guion de Akira Toriyama, Goku y Vegeta se enfrentan al canon renovado de Broly, un saiyajin exiliado con poder ilimitado, culminando con el regreso de Gogeta Blue.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx101302-7L0lcwYeFQQM.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx101302-7L0lcwYeFQQM.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía", "Artes marciales"),
            year = 2018,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 8.1,
            popularityRank = 27,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/", true)
            )
        ),
        AnimeSummary(
            id = "mal_48903",
            malId = 48903,
            anilistId = 133898,
            title = "Dragon Ball Super: Super Hero",
            synopsis = "La reconstruida Patrulla Roja crea a los androides Gamma 1 y Gamma 2, obligando a Piccolo y Gohan a despertar nuevas transformaciones para proteger la Tierra.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx133898-KdQ7fWTG06n4.png",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx133898-KdQ7fWTG06n4.png",
            genres = listOf("Acción", "Aventura", "Fantasía", "Ciencia ficción"),
            year = 2022,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.7,
            popularityRank = 31,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/", true),
                OfficialPlatformLink("Amazon Prime Video", "https://www.primevideo.com/", true)
            )
        ),

        // ESPECIALES Y OVAS DRAGON BALL (incluye Trunks del Futuro, Bardock, GT 100 años, Super Dragon Ball Heroes)
        AnimeSummary(
            id = "mal_2520",
            malId = 2520,
            anilistId = 2520,
            title = "Dragon Ball: Especiales Educativos",
            synopsis = "Dos especiales clásicos protagonizados por Goku y sus amigos sobre seguridad vial y prevención de incendios en Japón.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/b2520-eqphP91bPMGQ.png",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/b2520-eqphP91bPMGQ.png",
            genres = listOf("Comedia", "Aventura"),
            year = 1988,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 2,
            rating = 6.2,
            popularityRank = 80,
            languages = listOf("Japonés"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("AniList Ficha Oficial", "https://anilist.co/anime/2520", false)
            )
        ),
        AnimeSummary(
            id = "mal_986",
            malId = 986,
            anilistId = 986,
            title = "Dragon Ball Z: Bardock, el Padre de Goku",
            synopsis = "Especial televisivo que narra la trágica historia de Bardock intentando advertir al planeta Vegeta sobre la traición de Freezer.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/nx986-AaMvLpNQrRzu.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/nx986-AaMvLpNQrRzu.jpg",
            genres = listOf("Acción", "Aventura", "Ciencia ficción"),
            year = 1990,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.7,
            popularityRank = 35,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_6714",
            malId = 6714,
            anilistId = 6714,
            title = "Dragon Ball Z OVA: ¡Reúnanse! El Mundo de Goku",
            synopsis = "OVA interactiva donde Goku, Gohan y Bulma viajan en la máquina del tiempo de Trunks repasando las batallas más memorables desde Dragon Ball hasta Freezer.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx6714-fWcL9Im2l0zE.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx6714-fWcL9Im2l0zE.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 1992,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.7,
            popularityRank = 72,
            languages = listOf("Japonés"),
            mediaCategory = MediaCategory.OVA,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("AniList Ficha Oficial", "https://anilist.co/anime/6714", false)
            )
        ),
        AnimeSummary(
            id = "mal_985",
            malId = 985,
            anilistId = 985,
            title = "Dragon Ball Z: Trunks del Futuro (Gohan y Trunks)",
            synopsis = "Especial emblemático ambientado en la línea temporal apocalíptica donde Gohan entrena al joven Trunks para enfrentar a los androides 17 y 18.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/nx985-5AKFy3HpX0uo.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/nx985-5AKFy3HpX0uo.jpg",
            genres = listOf("Acción", "Aventura", "Ciencia ficción"),
            year = 1993,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 8.0,
            popularityRank = 32,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_987",
            malId = 987,
            anilistId = 987,
            title = "Dragon Ball GT: 100 Años Después",
            synopsis = "Cien años tras el final de Dragon Ball GT, Goku Jr., el joven tataranieto de Pan, parte hacia el Monte Paoz para encontrar la esfera de cuatro estrellas.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/987.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/987.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 1997,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.7,
            popularityRank = 69,
            languages = listOf("Español Latino", "Japonés"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Dragon Ball",
            officialLinks = crunchyrollDbLinks
        ),
        AnimeSummary(
            id = "mal_5152",
            malId = 5152,
            anilistId = 5152,
            title = "Dragon Ball: ¡Hola! Son Goku y sus Amigos Regresan",
            synopsis = "Especial conmemorativo de 2008 donde Tarble, el hermano menor de Vegeta, llega a la Tierra buscando ayuda frente a Abo y Kado.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/5152-tcimIQ3XcuPf.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/5152-tcimIQ3XcuPf.jpg",
            genres = listOf("Acción", "Comedia", "Fantasía"),
            year = 2008,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.1,
            popularityRank = 67,
            languages = listOf("Japonés", "Español Latino"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("AniList Ficha Oficial", "https://anilist.co/anime/5152", false)
            )
        ),
        AnimeSummary(
            id = "mal_10017",
            malId = 10017,
            anilistId = 10017,
            title = "Dragon Ball: El Plan para Erradicar a los Súper Saiyajin",
            synopsis = "OVA remake de 2010 donde el Dr. Raichi y Hatchiyack liberan el Gas Destructor y resucitan a antiguos enemigos saiyajin.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx10017-2MwGtAPOPg6P.png",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx10017-2MwGtAPOPg6P.png",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 2010,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.7,
            popularityRank = 70,
            languages = listOf("Japonés"),
            mediaCategory = MediaCategory.OVA,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("AniList Ficha Oficial", "https://anilist.co/anime/10017", false)
            )
        ),
        AnimeSummary(
            id = "mal_12231",
            malId = 12231,
            anilistId = 12231,
            title = "Dragon Ball: Episodio de Bardock",
            synopsis = "Especial donde Bardock sobrevive al ataque de Freezer viajando al pasado del Planeta Plant, enfrentando a Chilled y despertando el Súper Saiyajin.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/12231.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/12231.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía"),
            year = 2011,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.0,
            popularityRank = 68,
            languages = listOf("Japonés", "Español Latino"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("AniList Ficha Oficial", "https://anilist.co/anime/12231", false)
            )
        ),
        AnimeSummary(
            id = "mal_11359",
            malId = 11359,
            anilistId = 11359,
            title = "Dragon Ball Kai: Mirai ni Heiwa wo!",
            synopsis = "Especial televisivo de Dragon Ball Kai que celebra la llegada del Nuevo Año junto a Goku y los Guerreros Z.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx11359-nrHXrZLrA3CG.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx11359-nrHXrZLrA3CG.jpg",
            genres = listOf("Acción", "Comedia", "Fantasía"),
            year = 2011,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 6.9,
            popularityRank = 75,
            languages = listOf("Japonés"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Max", "https://www.max.com/", true)
            )
        ),
        AnimeSummary(
            id = "mal_37885",
            malId = 37885,
            anilistId = 102352,
            title = "Super Dragon Ball Heroes",
            synopsis = "Serie promocional ONA basada en el universo Dragon Ball Heroes: Goku, Vegeta y Xeno Trunks luchan en los Planetas Prisión y el Árbol del Universo contra Cumber, Hearts y Fu.",
            coverUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/b102352-iTBUsIV9x7KH.jpg",
            bannerUrl = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/b102352-iTBUsIV9x7KH.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía", "Artes marciales"),
            year = 2018,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 56,
            rating = 5.9,
            popularityRank = 42,
            languages = listOf("Japonés"),
            mediaCategory = MediaCategory.OVA,
            franchiseTag = "Dragon Ball",
            officialLinks = listOf(
                OfficialPlatformLink("Canal Oficial Bandai (YouTube)", "https://www.youtube.com/@carddass_official", true),
                OfficialPlatformLink("AniList Ficha Oficial", "https://anilist.co/anime/102352", false)
            )
        )
    )

    val simpsonsFranchiseCatalog: List<AnimeSummary> = listOf(
        AnimeSummary(
            id = "tvmaze_83",
            tvmazeId = 83,
            title = "Los Simpson (Todas las Temporadas)",
            synopsis = "La emblemática comedia animada de Matt Groening sobre Homero, Marge, Bart, Lisa y Maggie en Springfield. Incluye el listado completo de sus 38 temporadas y más de 800 episodios reales en orden cronológico.",
            coverUrl = "https://static.tvmaze.com/uploads/images/original_untouched/637/1594614.jpg",
            bannerUrl = "https://static.tvmaze.com/uploads/images/original_untouched/637/1594614.jpg",
            genres = listOf("Comedia", "Aventura"),
            year = 1989,
            status = AnimeStatus.Airing,
            seasonsCount = 38,
            episodesCount = 817,
            rating = 8.7,
            popularityRank = 8,
            languages = listOf("Español Latino", "Español Castellano", "Inglés"),
            mediaCategory = MediaCategory.SERIES,
            franchiseTag = "Los Simpson",
            officialLinks = simpsonsOfficialLinks,
            premiere = true
        ),
        AnimeSummary(
            id = "simpsons_movie_2007",
            title = "Los Simpson: La Película",
            synopsis = "Tras un desastre ambiental provocado por Homero en el Lago de Springfield, la ciudad queda aislada bajo una gigantesca cúpula de cristal por orden del gobierno.",
            coverUrl = "https://upload.wikimedia.org/wikipedia/en/d/d5/The_Simpsons_Movie_%282007%29.png",
            bannerUrl = "https://static.tvmaze.com/uploads/images/original_untouched/637/1594614.jpg",
            genres = listOf("Comedia", "Aventura"),
            year = 2007,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 7.4,
            popularityRank = 33,
            languages = listOf("Español Latino", "Español Castellano", "Inglés"),
            mediaCategory = MediaCategory.MOVIE,
            franchiseTag = "Los Simpson",
            officialLinks = listOf(
                OfficialPlatformLink("Disney+ (Película Oficial)", "https://www.disneyplus.com/movies/the-simpsons-movie/259261", true)
            )
        ),
        AnimeSummary(
            id = "tvmaze_56220",
            tvmazeId = 56220,
            title = "Los Simpson: Especiales Disney+",
            synopsis = "Colección oficial de especiales y cortometrajes originales de Los Simpson (La Fuerza despierta de su siesta, El bueno, el Bart y el Loki, Feliz Billie Eilish, etc.).",
            coverUrl = "https://static.tvmaze.com/uploads/images/original_untouched/638/1596407.jpg",
            bannerUrl = "https://static.tvmaze.com/uploads/images/original_untouched/638/1596407.jpg",
            genres = listOf("Comedia", "Ciencia ficción", "Fantasía"),
            year = 2020,
            status = AnimeStatus.Airing,
            seasonsCount = 1,
            episodesCount = 15,
            rating = 7.1,
            popularityRank = 44,
            languages = listOf("Español Latino", "Español Castellano", "Inglés"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Los Simpson",
            officialLinks = listOf(
                OfficialPlatformLink("Disney+ (Especiales)", "https://www.disneyplus.com/", true),
                OfficialPlatformLink("TVMaze Especiales", "https://www.tvmaze.com/shows/56220/the-simpsons-shorts", false)
            )
        ),
        AnimeSummary(
            id = "tvmaze_87996",
            tvmazeId = 87996,
            title = "Los Simpson x Fortnite (Miniserie Especial)",
            synopsis = "Serie especial de cortometrajes animados crossover ambientados en Springfield Island con la familia Simpson.",
            coverUrl = "https://static.tvmaze.com/uploads/images/original_untouched/637/1594614.jpg",
            bannerUrl = "https://static.tvmaze.com/uploads/images/original_untouched/637/1594614.jpg",
            genres = listOf("Comedia", "Acción"),
            year = 2025,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 4,
            rating = 7.2,
            popularityRank = 65,
            languages = listOf("Español Latino", "Inglés"),
            mediaCategory = MediaCategory.SPECIAL,
            franchiseTag = "Los Simpson",
            officialLinks = listOf(
                OfficialPlatformLink("Disney+ / TVMaze", "https://www.tvmaze.com/shows/87996/the-simpsons-fortnite", false)
            )
        )
    )

    val classicAnimeCatalog: List<AnimeSummary> = listOf(
        AnimeSummary(
            id = "mal_20",
            malId = 20,
            anilistId = 20,
            title = "Naruto",
            synopsis = "Naruto Uzumaki, un joven ninja marginado que alberga al Zorro de Nueve Colas, sueña con convertirse en Hokage y ganarse el respeto de su aldea.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1141/142503.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1141/142503.jpg",
            genres = listOf("Acción", "Aventura", "Artes marciales", "Comedia"),
            year = 2002,
            status = AnimeStatus.Finished,
            seasonsCount = 5,
            episodesCount = 220,
            rating = 8.0,
            popularityRank = 11,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GY9PJ5KWR/naruto", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/70205012", true)
            )
        ),
        AnimeSummary(
            id = "mal_1735",
            malId = 1735,
            anilistId = 1735,
            title = "Naruto: Shippuden",
            synopsis = "Tras años de entrenamiento con Jiraiya, Naruto regresa a Konoha más fuerte para enfrentar a la peligrosa organización Akatsuki y rescatar a Sasuke.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1565/111305.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1565/111305.jpg",
            genres = listOf("Acción", "Aventura", "Artes marciales", "Sobrenatural"),
            year = 2007,
            status = AnimeStatus.Finished,
            seasonsCount = 20,
            episodesCount = 500,
            rating = 8.3,
            popularityRank = 12,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GYQ4MW246/naruto-shippuden", true)
            )
        ),
        AnimeSummary(
            id = "mal_21",
            malId = 21,
            anilistId = 21,
            title = "One Piece",
            synopsis = "Monkey D. Luffy zarpa junto a los Piratas del Sombrero de Paja para encontrar el legendario tesoro One Piece y convertirse en el Rey de los Piratas.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1244/138851.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1244/138851.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía", "Comedia"),
            year = 1999,
            status = AnimeStatus.Airing,
            seasonsCount = 21,
            episodesCount = 1122,
            rating = 8.7,
            popularityRank = 13,
            languages = listOf("Español Latino", "Japonés"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GRMG8ZQZR/one-piece", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/80107103", true)
            ),
            premiere = true
        ),
        AnimeSummary(
            id = "mal_269",
            malId = 269,
            anilistId = 269,
            title = "Bleach",
            synopsis = "Ichigo Kurosaki adquiere los poderes de una Shinigami y debe proteger al mundo humano de los espíritus corruptos conocidos como Hollows.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1541/147774.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1541/147774.jpg",
            genres = listOf("Acción", "Aventura", "Sobrenatural", "Artes marciales"),
            year = 2004,
            status = AnimeStatus.Finished,
            seasonsCount = 16,
            episodesCount = 366,
            rating = 8.0,
            popularityRank = 14,
            languages = listOf("Español Latino", "Japonés"),
            officialLinks = listOf(
                OfficialPlatformLink("Disney+", "https://www.disneyplus.com/", true),
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/", true)
            )
        ),
        AnimeSummary(
            id = "mal_1535",
            malId = 1535,
            anilistId = 1535,
            title = "Death Note",
            synopsis = "Light Yagami encuentra un cuaderno sobrenatural capaz de matar a cualquier persona cuyo nombre sea escrito en él, desatando un duelo intelectual contra el detective L.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1079/138100.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1079/138100.jpg",
            genres = listOf("Sobrenatural", "Terror"),
            year = 2006,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 37,
            rating = 8.6,
            popularityRank = 15,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            officialLinks = listOf(
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/70204970", true),
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/G6QWD3EE6/death-note", true)
            )
        ),
        AnimeSummary(
            id = "mal_5114",
            malId = 5114,
            anilistId = 5114,
            title = "Fullmetal Alchemist: Brotherhood",
            synopsis = "Los hermanos Edward y Alphonse Elric buscan la Piedra Filosofal tras un fallido ritual de alquimia que marcó sus cuerpos para siempre.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1208/94745.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1208/94745.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía", "Magia"),
            year = 2009,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 64,
            rating = 9.1,
            popularityRank = 16,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GRGGPG93R/fullmetal-alchemist-brotherhood", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/70204981", true)
            )
        ),
        AnimeSummary(
            id = "mal_11061",
            malId = 11061,
            anilistId = 11061,
            title = "Hunter x Hunter (2011)",
            synopsis = "Gon Freecss se presenta al exigente Examen de Cazador con la esperanza de reencontrarse con su padre, el legendario Ging.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1337/99013.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1337/99013.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía", "Artes marciales"),
            year = 2011,
            status = AnimeStatus.Finished,
            seasonsCount = 6,
            episodesCount = 148,
            rating = 9.0,
            popularityRank = 17,
            languages = listOf("Español Latino", "Japonés"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GY3VKX1MR/hunter-x-hunter", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/70300472", true)
            )
        ),
        AnimeSummary(
            id = "mal_44511",
            malId = 44511,
            anilistId = 127230,
            title = "Chainsaw Man",
            synopsis = "Denji se fusiona con su demonio motosierra Pochita y trabaja como cazador de demonios para Seguridad Pública en un mundo brutal y oscuro.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1806/126216.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1806/126216.jpg",
            genres = listOf("Acción", "Terror", "Sobrenatural"),
            year = 2022,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 12,
            rating = 8.5,
            popularityRank = 18,
            languages = listOf("Español Latino", "Español Castellano", "Japonés"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GVDHX8QNW/chainsaw-man", true)
            )
        ),
        AnimeSummary(
            id = "mal_52991",
            malId = 52991,
            anilistId = 154587,
            title = "Sousou no Frieren",
            synopsis = "Tras derrotar al Rey Demonio junto al grupo del héroe Himmel, la maga elfa Frieren emprende un nuevo viaje para comprender el valor de los vínculos humanos.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1015/138006l.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1015/138006l.jpg",
            genres = listOf("Aventura", "Fantasía", "Magia"),
            year = 2023,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 28,
            rating = 9.3,
            popularityRank = 19,
            languages = listOf("Japonés", "Español Latino", "Español Castellano"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GG5H5XQX4/frieren-beyond-journeys-end", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/", true)
            )
        ),
        AnimeSummary(
            id = "mal_52299",
            malId = 52299,
            anilistId = 151807,
            title = "Solo Leveling",
            synopsis = "Sung Jinwoo, conocido como el cazador más débil de la humanidad, obtiene un misterioso sistema que le permite subir de nivel sin límites tras sobrevivir a una mazmorra doble.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1926/140799l.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1926/140799l.jpg",
            genres = listOf("Acción", "Aventura", "Fantasía", "Sobrenatural"),
            year = 2024,
            status = AnimeStatus.Airing,
            seasonsCount = 2,
            episodesCount = 25,
            rating = 8.4,
            popularityRank = 20,
            languages = listOf("Japonés", "Español Latino", "Inglés"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GDKHZEJ0K/solo-leveling", true)
            ),
            premiere = true
        ),
        AnimeSummary(
            id = "mal_16498",
            malId = 16498,
            anilistId = 16498,
            title = "Shingeki no Kyojin",
            synopsis = "La humanidad vive tras enormes murallas para protegerse de los titanes devoradores. Eren Yeager jura exterminarlos tras una tragedia que destruye su hogar.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/10/47347l.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/10/47347l.jpg",
            genres = listOf("Acción", "Fantasía", "Terror"),
            year = 2013,
            status = AnimeStatus.Finished,
            seasonsCount = 4,
            episodesCount = 89,
            rating = 8.6,
            popularityRank = 21,
            languages = listOf("Japonés", "Español Latino", "Español Castellano"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GR751KNZY/attack-on-titan", true)
            )
        ),
        AnimeSummary(
            id = "mal_38000",
            malId = 38000,
            anilistId = 101922,
            title = "Kimetsu no Yaiba",
            synopsis = "Tanjiro Kamado se convierte en cazador de demonios tras la masacre de su familia y busca una cura para devolver la humanidad a su hermana Nezuko.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1286/99889l.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1286/99889l.jpg",
            genres = listOf("Acción", "Sobrenatural", "Artes marciales"),
            year = 2019,
            status = AnimeStatus.Finished,
            seasonsCount = 4,
            episodesCount = 63,
            rating = 8.5,
            popularityRank = 22,
            languages = listOf("Japonés", "Español Latino", "Español Castellano"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GY5P48XEY/demon-slayer-kimetsu-no-yaiba", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/81091393", true)
            )
        ),
        AnimeSummary(
            id = "mal_40748",
            malId = 40748,
            anilistId = 113415,
            title = "Jujutsu Kaisen",
            synopsis = "Yuji Itadori ingiere un objeto maldito de grado especial y entra a la escuela de hechicería para combatir maldiciones junto a Megumi y Nobara.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1171/109222l.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1171/109222l.jpg",
            genres = listOf("Acción", "Sobrenatural", "Magia", "Artes marciales"),
            year = 2020,
            status = AnimeStatus.Airing,
            seasonsCount = 2,
            episodesCount = 47,
            rating = 8.6,
            popularityRank = 23,
            languages = listOf("Japonés", "Español Latino", "Español Castellano"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/GRDV0019R/jujutsu-kaisen", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/81278456", true)
            )
        ),
        AnimeSummary(
            id = "mal_39535",
            malId = 39535,
            anilistId = 108465,
            title = "Mushoku Tensei: Isekai Ittara Honki Dasu",
            synopsis = "Un hombre reencarna en un mundo de espada y magia conservando sus recuerdos, decidido a vivir una segunda vida sin arrepentimientos.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1530/117776l.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1530/117776l.jpg",
            genres = listOf("Isekai", "Reencarnación", "Fantasía", "Magia", "Aventura"),
            year = 2021,
            status = AnimeStatus.Finished,
            seasonsCount = 2,
            episodesCount = 48,
            rating = 8.4,
            popularityRank = 24,
            languages = listOf("Japonés", "Español Latino"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/G24H1N3MP/mushoku-tensei-jobless-reincarnation", true)
            )
        ),
        AnimeSummary(
            id = "mal_50265",
            malId = 50265,
            anilistId = 140960,
            title = "Spy x Family",
            synopsis = "El espía Twilight debe formar una familia falsa para cumplir una misión secreta, sin saber que su esposa es asesina y su hija adopta poderes telepáticos.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1441/122795l.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1441/122795l.jpg",
            genres = listOf("Comedia", "Acción", "Romance"),
            year = 2022,
            status = AnimeStatus.Airing,
            seasonsCount = 2,
            episodesCount = 37,
            rating = 8.5,
            popularityRank = 25,
            languages = listOf("Japonés", "Español Latino", "Español Castellano"),
            officialLinks = listOf(
                OfficialPlatformLink("Crunchyroll", "https://www.crunchyroll.com/series/G4PH0WXVJ/spy-x-family", true),
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/81511410", true)
            )
        ),
        AnimeSummary(
            id = "mal_42310",
            malId = 42310,
            anilistId = 120377,
            title = "Cyberpunk: Edgerunners",
            synopsis = "En una distopía obsesionada con la tecnología y las modificaciones corporales, un joven de la calle intenta sobrevivir como mercenario edgerunner.",
            coverUrl = "https://cdn.myanimelist.net/images/anime/1818/126435l.jpg",
            bannerUrl = "https://cdn.myanimelist.net/images/anime/1818/126435l.jpg",
            genres = listOf("Ciencia ficción", "Acción", "Romance"),
            year = 2022,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 10,
            rating = 8.6,
            popularityRank = 26,
            languages = listOf("Japonés", "Español Latino", "Inglés"),
            mediaCategory = MediaCategory.OVA,
            officialLinks = listOf(
                OfficialPlatformLink("Netflix", "https://www.netflix.com/title/81054853", true)
            )
        )
    )

    val fallbackRealAnimeMetadata: List<AnimeSummary> =
        dragonBallFranchiseCatalog + simpsonsFranchiseCatalog + classicAnimeCatalog
}
