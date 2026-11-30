package com.example.bookshelf.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApiService{
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20,
        @Query("fields") fields: String = "key," +
                "title," +
                "author_name" +
                ",cover_i" +
                ",first_publish_year"
    ): OpenLibrarySearchResponse
}