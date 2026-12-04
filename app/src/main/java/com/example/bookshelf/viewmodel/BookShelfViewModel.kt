package com.example.bookshelf.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.local.toEntity
import com.example.bookshelf.data.repo.BookRepo
import com.example.bookshelf.model.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class BookShelfViewModel(
    private val repo: BookRepo
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchUiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchUiState: StateFlow<SearchUiState> = _searchUiState.asStateFlow()

    // reactive Room stream converted to a hot StateFlow so UI stays updated automatically
    val savedBooks: StateFlow<List<BookEntity>> = repo.savedBooks
        .stateIn(
            scope = viewModelScope,
            // 7 second grace period from the slides so rotating the phone doesn't kill and restart the DB flow.
            started = SharingStarted.WhileSubscribed(7000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        if (newQuery.isBlank()) {
            _searchUiState.value = SearchUiState.Idle
        }
    }

    fun searchBooks(query: String = _searchQuery.value) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _searchUiState.value = SearchUiState.Idle
            return
        }

        _searchQuery.value = query
        viewModelScope.launch {
            _searchUiState.value = SearchUiState.Loading
            try {
                val results = repo.searchBooks(trimmed)
                _searchUiState.value = SearchUiState.Success(results)
                // catching offline / wifi drops separately so the user still gets an entry.
            } catch (e: IOException) {
                _searchUiState.value = SearchUiState.Error(
                    "Couldn't reach Open Library. Check your internet connection and try again."
                )
            } catch (e: Exception) {
                _searchUiState.value = SearchUiState.Error(
                    e.localizedMessage ?: "Something went wrong while searching for books."
                )
            }
        }
    }

    fun retrySearch() {
        searchBooks(_searchQuery.value)
    }

    fun saveBook(book: Book) {
        viewModelScope.launch {
            repo.saveBook(book.toEntity())
        }
    }

    fun toggleReadStatus(book: BookEntity) {
        viewModelScope.launch {
            repo.updateBook(book.copy(isCompleted = !book.isCompleted))
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch {
            repo.deleteBook(book)
        }
    }
}
// Manual factory per the rubric instead of Hilt (whatever it is)
class BookShelfViewModelFactory(
    private val repo: BookRepo
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookShelfViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BookShelfViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}