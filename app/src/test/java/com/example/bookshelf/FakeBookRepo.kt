package com.example.bookshelf

import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.repo.BookRepo
import com.example.bookshelf.model.Book
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.io.IOException

// in-memory fake repo so unit tests run fast on the JVM without pinging Open Library or touching Room.
class FakeBookRepo : BookRepo {

    private val _savedBooks = MutableStateFlow<List<BookEntity>>(emptyList())
    override val savedBooks: Flow<List<BookEntity>> = _savedBooks

    var fakeSearchResults: List<Book> = emptyList()
    var shouldThrowNetworkError: Boolean = false

    override suspend fun searchBooks(query: String): List<Book> {
        // tiny virtual delay so tests can catch the load state.
        delay(100)
        if (shouldThrowNetworkError) {
            throw IOException("Simulated offline error")
        }
        return fakeSearchResults
    }
    override suspend fun saveBook(book: BookEntity) {
        _savedBooks.update { current ->
            listOf(book) + current.filterNot { it.id == book.id }
        }
    }
    override suspend fun updateBook(book: BookEntity) {
        _savedBooks.update { current ->
            current.map { if (it.id == book.id) book else it }
        }
    }
    override suspend fun deleteBook(book: BookEntity) {
        _savedBooks.update { current ->
            current.filterNot { it.id == book.id }
        }
    }
}