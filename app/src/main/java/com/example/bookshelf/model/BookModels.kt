package com.example.bookshelf.model

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String,
    // alongside the ID search, i figured a publication date would be useful in terms of specifications.
    val publishYear: Int? = null
)