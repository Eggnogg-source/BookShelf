package com.example.bookshelf.data.repo

import com.example.bookshelf.data.local.BookDao
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.remote.OpenLibraryApiService
import com.example.bookshelf.data.remote.toBook
import com.example.bookshelf.model.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

interface BookRepo {
    val savedBooks: Flow<List<BookEntity>>
    suspend fun searchBooks(query: String): List<Book>
    suspend fun saveBook(book: BookEntity)
    suspend fun updateBook(book: BookEntity)
    suspend fun deleteBook(book: BookEntity)
}

// Single source of truth mediating between the Open Library API and Room DAO.
class BookRepositoryImpl(
    private val apiService: OpenLibraryApiService,
    private val bookDao: BookDao
) : BookRepo {
    override val savedBooks: Flow<List<BookEntity>> = bookDao.getAllBooks()

    override suspend fun searchBooks(query: String): List<Book> {
        val response = apiService.searchBooks(query = query.trim())
        return response.docs
            .filter { it.key.isNotBlank() && it.title.isNotBlank() }
            .map { it.toBook() }
    }
    override suspend fun saveBook(book: BookEntity) = withContext(Dispatchers.IO) {
        bookDao.insertBook(book)
    }
    override suspend fun updateBook(book: BookEntity) = withContext(Dispatchers.IO) {
        bookDao.updateBook(book)
    }
    override suspend fun deleteBook(book: BookEntity) = withContext(Dispatchers.IO) {
        bookDao.deleteBook(book)
    }
}