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
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = false)
data class AlQuranMultiEditionResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionDto>
)

@JsonClass(generateAdapter = false)
data class SurahEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val ayahs: List<AyahDto>
)

@JsonClass(generateAdapter = false)
data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int = 1,
    val page: Int = 1
)

interface AlQuranApiService {
    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,id.indonesian,quran-tajweed")
    suspend fun getSurahWithIndonesian(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranMultiEditionResponse
}

object AlQuranApiClient {
    private const val BASE_URL = "https://api.alquran.cloud/"

    val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val service: AlQuranApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApiService::class.java)
    }
}
