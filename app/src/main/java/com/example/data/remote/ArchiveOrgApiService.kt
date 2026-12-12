package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class ArchiveSearchResponse(
    val response: ArchiveSearchBody? = null
)

@JsonClass(generateAdapter = true)
data class ArchiveSearchBody(
    val docs: List<ArchiveDocDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ArchiveDocDto(
    val identifier: String = "",
    val title: String? = null
)

@JsonClass(generateAdapter = true)
data class ArchiveMetadataResponse(
    val files: List<ArchiveFileDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ArchiveFileDto(
    val name: String = "",
    val format: String? = null,
    val size: String? = null
)

interface ArchiveOrgApiService {

    @GET("advancedsearch.php")
    suspend fun searchPublicDomainVideos(
        @Query("q") query: String,
        @Query("fl[]") fields: List<String> = listOf("identifier", "title"),
        @Query("rows") rows: Int = 5,
        @Query("output") output: String = "json"
    ): ArchiveSearchResponse

    @GET("metadata/{identifier}")
    suspend fun getItemMetadata(
        @Path("identifier") identifier: String
    ): ArchiveMetadataResponse

    companion object {
        private const val BASE_URL = "https://archive.org/"

        fun create(): ArchiveOrgApiService {
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val req = chain.request().newBuilder()
                        .header("User-Agent", "AnimeVerse/1.0 (Android; LegalOpenCatalog)")
                        .build()
                    chain.proceed(req)
                }
                .addInterceptor(logger)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(ArchiveOrgApiService::class.java)
        }
    }
}
