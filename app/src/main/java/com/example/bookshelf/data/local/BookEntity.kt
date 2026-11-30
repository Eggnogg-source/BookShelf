package com.example.bookshelf.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bookshelf.model.Book

// Using the book's catalog id as primary key so saving the same book twice just replaces it instead of duplicating.
@Entity(tableName = "saved_books")
data class BookEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String,
    val publishedYear: Int? = null,
    val isCompleted: Boolean = false,
    val addedAtMillis: Long = System.currentTimeMillis()
)

fun Book.toEntity(): BookEntity {
    return BookEntity(
        id = id,
        title = title,
        author = author,
        coverUrl = coverUrl,
        publishedYear = publishYear
    )
}