package com.example.data.remote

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
data class TvMazeImageDto(
    val medium: String? = null,
    val original: String? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeRatingDto(
    val average: Double? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeShowDto(
    val id: Int = 0,
    val name: String = "",
    val type: String? = null,
    val language: String? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val premiered: String? = null,
    val officialSite: String? = null,
    val rating: TvMazeRatingDto? = null,
    val image: TvMazeImageDto? = null,
    val summary: String? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeSearchResultDto(
    val score: Double = 0.0,
    val show: TvMazeShowDto? = null
)

@JsonClass(generateAdapter = true)
data class TvMazeEpisodeDto(
    val id: Int = 0,
    val url: String? = null,
    val name: String? = null,
    val season: Int = 1,
    val number: Int? = null,
    val type: String? = null,
    val airdate: String? = null,
    val runtime: Int? = null,
    val image: TvMazeImageDto? = null,
    val summary: String? = null
)

interface TvMazeApiService {
    @GET("shows/{id}/episodes")
    suspend fun getShowEpisodes(
        @Path("id") showId: Int,
        @Query("specials") specials: Int = 1
    ): List<TvMazeEpisodeDto>

    @GET("search/shows")
    suspend fun searchShows(
        @Query("q") query: String
    ): List<TvMazeSearchResultDto>

    companion object {
        private const val BASE_URL = "https://api.tvmaze.com/"

        fun create(): TvMazeApiService {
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
                .create(TvMazeApiService::class.java)
        }
    }
}
