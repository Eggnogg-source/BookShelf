package com.example.bookshelf.data.remote

import com.example.bookshelf.model.Book
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenLibrarySearchResponse(
    @SerialName("docs")
    val docs: List<OpenLibraryDoc> = emptyList()
)

@Serializable
data class OpenLibraryDoc(
    @SerialName("key")
    val key: String = "",
    @SerialName("title")
    val title: String = "Untitled",
    @SerialName("author_name")
    val authorNames: List<String>? = null,
    @SerialName("cover_i")
    val coverId: Int? = null,
    @SerialName("first_publish_year")
    val firstPublishYear: Int? = null
)

fun OpenLibraryDoc.toBook(): Book {
    val cleanId = key.removePrefix("/works/").ifBlank { "${title}_${firstPublishYear ?: 0}" }
    val authorText = authorNames
        ?.take(2) // capping at 2 authors cuz there's no need to include everyone and their mama.
        ?.joinToString(", ")
        ?.ifBlank { "Unknown Author" }
        ?: "Unknown Author"

    // default=false forces a 404 on missing covers so Coil shows the error fallback instead of an annoying gif.
    val cover = coverId?.let {
        "https://covers.openlibrary.org/b/id/$it-M.jpg?default=false"
    } ?: ""

    return Book(
        id = cleanId,
        title = title,
        author = authorText,
        coverUrl = cover,
        publishYear = firstPublishYear
    )
}