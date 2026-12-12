package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class JikanListResponse(
    val data: List<JikanAnimeDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class JikanSingleResponse(
    val data: JikanAnimeDto? = null
)

@JsonClass(generateAdapter = true)
data class JikanEpisodesResponse(
    val data: List<JikanEpisodeDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class JikanStreamingResponse(
    val data: List<JikanStreamingDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class JikanStreamingDto(
    val name: String = "",
    val url: String = ""
)

@JsonClass(generateAdapter = true)
data class JikanEpisodeDto(
    @Json(name = "mal_id") val malId: Int = 0,
    val title: String? = null,
    val aired: String? = null,
    val score: Double? = null,
    val filler: Boolean? = null,
    val recap: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class JikanAnimeDto(
    @Json(name = "mal_id") val malId: Int = 0,
    val title: String = "",
    @Json(name = "title_english") val titleEnglish: String? = null,
    val type: String? = null,
    val synopsis: String? = null,
    val images: JikanImagesDto? = null,
    val trailer: JikanTrailerDto? = null,
    val episodes: Int? = null,
    val status: String? = null,
    val score: Double? = null,
    val popularity: Int? = null,
    val year: Int? = null,
    val aired: JikanAiredDto? = null,
    val genres: List<JikanNamedDto> = emptyList(),
    val themes: List<JikanNamedDto> = emptyList(),
    val streaming: List<JikanStreamingDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class JikanImagesDto(
    val jpg: JikanImageUrlsDto? = null,
    val webp: JikanImageUrlsDto? = null
)

@JsonClass(generateAdapter = true)
data class JikanImageUrlsDto(
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "large_image_url") val largeImageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class JikanTrailerDto(
    @Json(name = "youtube_id") val youtubeId: String? = null,
    val url: String? = null
)

@JsonClass(generateAdapter = true)
data class JikanAiredDto(
    val from: String? = null
)

@JsonClass(generateAdapter = true)
data class JikanNamedDto(
    @Json(name = "mal_id") val malId: Int = 0,
    val name: String = ""
)

interface JikanApiService {
    @GET("top/anime")
    suspend fun getTopAnime(
        @Query("filter") filter: String = "bypopularity",
        @Query("limit") limit: Int = 20
    ): JikanListResponse

    @GET("seasons/now")
    suspend fun getSeasonNow(
        @Query("limit") limit: Int = 20
    ): JikanListResponse

    @GET("anime")
    suspend fun searchAnime(
        @Query("q") query: String? = null,
        @Query("genres") genres: String? = null,
        @Query("type") type: String? = null,
        @Query("order_by") orderBy: String? = null,
        @Query("sort") sort: String? = null,
        @Query("limit") limit: Int = 24
    ): JikanListResponse

    @GET("anime/{id}/full")
    suspend fun getAnimeFull(
        @Path("id") malId: Int
    ): JikanSingleResponse

    @GET("anime/{id}/streaming")
    suspend fun getAnimeStreaming(
        @Path("id") malId: Int
    ): JikanStreamingResponse

    @GET("anime/{id}/episodes")
    suspend fun getAnimeEpisodes(
        @Path("id") malId: Int,
        @Query("page") page: Int = 1
    ): JikanEpisodesResponse

    companion object {
        private const val BASE_URL = "https://api.jikan.moe/v4/"

        fun create(): JikanApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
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
                .create(JikanApiService::class.java)
        }
    }
}
