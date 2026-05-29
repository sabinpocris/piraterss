package com.s.pirate.data.remote

import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url

interface RssApiService {
    // @Url overrides the base URL entirely, allowing any RSS feed to be fetched
    @GET
    suspend fun fetchFeed(@Url url: String): ResponseBody
}

object RetrofitInstance {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "PirateRSS/1.0 (Android RSS Reader)")
                .build()
            chain.proceed(request)
        }
        .build()

    val api: RssApiService by lazy {
        Retrofit.Builder()
            // Placeholder base URL — actual URLs come from the user via @Url
            .baseUrl("https://placeholder.invalid/")
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(RssApiService::class.java)
    }
}
