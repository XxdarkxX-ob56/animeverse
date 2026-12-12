package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AniListVariables(
    val page: Int? = 1,
    val perPage: Int? = 24,
    val search: String? = null,
    val genre: String? = null,
    val formatIn: List<String>? = null,
    val sort: List<String>? = null,
    val mediaId: Int? = null,
    val malId: Int? = null
)

@JsonClass(generateAdapter = true)
data class AniListGraphQlRequest(
    val query: String,
    val variables: AniListVariables = AniListVariables()
)

@JsonClass(generateAdapter = true)
data class AniListGraphQlResponse(
    val data: AniListDataContainer? = null
)

@JsonClass(generateAdapter = true)
data class AniListDataContainer(
    val Page: AniListPageDto? = null,
    val Media: AniListMediaDto? = null
)

@JsonClass(generateAdapter = true)
data class AniListPageDto(
    val media: List<AniListMediaDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AniListMediaDto(
    val id: Int = 0,
    val idMal: Int? = null,
    val format: String? = null,
    val status: String? = null,
    val seasonYear: Int? = null,
    val startDate: AniListDateDto? = null,
    val episodes: Int? = null,
    val averageScore: Int? = null,
    val popularity: Int? = null,
    val genres: List<String> = emptyList(),
    val title: AniListTitleDto? = null,
    val description: String? = null,
    val coverImage: AniListCoverDto? = null,
    val bannerImage: String? = null,
    val trailer: AniListTrailerDto? = null,
    val externalLinks: List<AniListExternalLinkDto> = emptyList(),
    val streamingEpisodes: List<AniListStreamingEpisodeDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AniListTitleDto(
    val romaji: String? = null,
    val english: String? = null,
    val native: String? = null
)

@JsonClass(generateAdapter = true)
data class AniListDateDto(
    val year: Int? = null,
    val month: Int? = null,
    val day: Int? = null
)

@JsonClass(generateAdapter = true)
data class AniListCoverDto(
    val extraLarge: String? = null,
    val large: String? = null,
    val medium: String? = null
)

@JsonClass(generateAdapter = true)
data class AniListTrailerDto(
    val id: String? = null,
    val site: String? = null
)

@JsonClass(generateAdapter = true)
data class AniListExternalLinkDto(
    val site: String? = null,
    val url: String? = null,
    val type: String? = null,
    val language: String? = null
)

@JsonClass(generateAdapter = true)
data class AniListStreamingEpisodeDto(
    val title: String? = null,
    val thumbnail: String? = null,
    val url: String? = null,
    val site: String? = null
)

interface AniListApiService {
    @POST("graphql")
    suspend fun queryGraphQl(@Body request: AniListGraphQlRequest): AniListGraphQlResponse

    companion object {
        private const val BASE_URL = "https://graphql.anilist.co/"

        const val QUERY_PAGE_MEDIA = """
            query (${'$'}page: Int, ${'$'}perPage: Int, ${'$'}search: String, ${'$'}genre: String, ${'$'}formatIn: [MediaFormat], ${'$'}sort: [MediaSort]) {
              Page(page: ${'$'}page, perPage: ${'$'}perPage) {
                media(search: ${'$'}search, genre: ${'$'}genre, format_in: ${'$'}formatIn, sort: ${'$'}sort, type: ANIME, isAdult: false) {
                  id
                  idMal
                  format
                  status
                  seasonYear
                  startDate { year month day }
                  episodes
                  averageScore
                  popularity
                  genres
                  title { romaji english native }
                  description(asHtml: false)
                  coverImage { extraLarge large }
                  bannerImage
                  trailer { id site }
                  externalLinks { site url type language }
                }
              }
            }
        """

        const val QUERY_MEDIA_DETAIL = """
            query (${'$'}mediaId: Int, ${'$'}malId: Int) {
              Media(id: ${'$'}mediaId, idMal: ${'$'}malId, type: ANIME) {
                id
                idMal
                format
                status
                seasonYear
                startDate { year month day }
                episodes
                averageScore
                popularity
                genres
                title { romaji english native }
                description(asHtml: false)
                coverImage { extraLarge large }
                bannerImage
                trailer { id site }
                externalLinks { site url type language }
                streamingEpisodes { title thumbnail url site }
              }
            }
        """

        fun create(): AniListApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val req = chain.request().newBuilder()
                        .header("Accept", "application/json")
                        .header("User-Agent", "AnimeVerse/1.0 (Android)")
                        .build()
                    chain.proceed(req)
                }
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(AniListApiService::class.java)
        }
    }
}
