package com.example.bookshelf.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
// used Module 9 as bible here

object NetworkClient {

    private const val BASE_URL = "https://openlibrary.org/"

    // ignoring unknown keys so extra fields from Open Library don't crash deserialization
    private val configuredJson = Json {
        ignoreUnknownKeys = true //OpenLibrary sends back way too much JSON I don't need (or frankly, understand) so it's ignoring the rest so it doesn't blow up.
        coerceInputValues = true
    }

    //OpenLibrary asks apps to send a User-Agent header for cleaner rate limiting
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "BookShelfApp/1.0 (Android Student Project)")
                .build()
            chain.proceed(request)
        }
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(
            configuredJson.asConverterFactory("application/json; charset=UTF8".toMediaType())
        )
        .build()

    val apiService: OpenLibraryApiService by lazy {
        retrofit.create(OpenLibraryApiService::class.java)
    }
}