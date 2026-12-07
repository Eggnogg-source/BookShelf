package com.example.bookshelf

import com.example.bookshelf.model.Book
import com.example.bookshelf.viewmodel.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import org.junit.rules.TestWatcher
import org.junit.runner.Description

// swaps Dispatchers.Main for a test dispatcher since the local JVM doesn't have an Android main thread.
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookShelfViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepo: FakeBookRepo
    private lateinit var viewModel: BookShelfViewModel

    private val sampleBook = Book(
        id = "OL1W",
        title = "Dragon Ball Z, Vol. 19",
        author = "Akira Toriyama",
        coverUrl = "",
        publishYear = 2005
    )

    private val secondBook = Book(
        id = "OL2W",
        title = "The Linux Command Line",
        author = "William Shotts",
        coverUrl = "",
        publishYear = 2012
    )

    @Before
    fun setUp() {
        fakeRepo = FakeBookRepo()
        viewModel = BookShelfViewModel(fakeRepo)
    }

    @Test
    fun initialState_isIdleAndLibraryEmpty() {
        assertTrue(viewModel.searchUiState.value is SearchUiState.Idle)
        assertTrue(viewModel.savedBooks.value.isEmpty())
    }

    @Test
    fun searchBooks_validQuery_transitionsLoadingToSuccess() = runTest(mainDispatcherRule.testDispatcher) {
        fakeRepo.fakeSearchResults = listOf(sampleBook, secondBook)

        viewModel.searchBooks("Dragon Ball Z")
        runCurrent()
        assertTrue(viewModel.searchUiState.value is SearchUiState.Loading)

        advanceUntilIdle()
        val state = viewModel.searchUiState.value
        assertTrue(state is SearchUiState.Success)
        assertEquals(listOf(sampleBook, secondBook), (state as SearchUiState.Success).books)
    }

    @Test
    fun searchBooks_blankQuery_staysIdle() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.searchBooks("   ")
        advanceUntilIdle()

        assertTrue(viewModel.searchUiState.value is SearchUiState.Idle)
    }

    @Test
    fun searchBooks_networkError_setsErrorAndRetryRecovers() = runTest(mainDispatcherRule.testDispatcher) {
        fakeRepo.shouldThrowNetworkError = true
        fakeRepo.fakeSearchResults = listOf(secondBook)

        viewModel.searchBooks("Linux")
        advanceUntilIdle()
        assertTrue(viewModel.searchUiState.value is SearchUiState.Error)

        // simulate wifi coming back and hitting the Retry button.
        fakeRepo.shouldThrowNetworkError = false
        viewModel.retrySearch()
        advanceUntilIdle()

        val state = viewModel.searchUiState.value
        assertTrue(state is SearchUiState.Success)
        assertEquals(listOf(secondBook), (state as SearchUiState.Success).books)
    }

    @Test
    fun saveBook_addsBookToSavedBooksFlow() = runTest(mainDispatcherRule.testDispatcher) {
        // need an active collector so stateIn(WhileSubscribed) actually subscribes to the repo flow.
        backgroundScope.launch { viewModel.savedBooks.collect {} }

        viewModel.saveBook(sampleBook)
        advanceUntilIdle()

        val saved = viewModel.savedBooks.value
        assertEquals(1, saved.size)
        assertEquals(sampleBook.id, saved.first().id)
        assertFalse(saved.first().isCompleted)
    }

    @Test
    fun toggleReadStatus_flipsCompletionFlag() = runTest(mainDispatcherRule.testDispatcher) {
        backgroundScope.launch { viewModel.savedBooks.collect {} }

        viewModel.saveBook(sampleBook)
        advanceUntilIdle()

        val savedEntity = viewModel.savedBooks.value.first()
        viewModel.toggleReadStatus(savedEntity)
        advanceUntilIdle()

        assertTrue(viewModel.savedBooks.value.first().isCompleted)
    }

    @Test
    fun deleteBook_removesBookFromSavedBooksFlow() = runTest(mainDispatcherRule.testDispatcher) {
        backgroundScope.launch { viewModel.savedBooks.collect {} }

        viewModel.saveBook(sampleBook)
        advanceUntilIdle()
        assertEquals(1, viewModel.savedBooks.value.size)

        val savedEntity = viewModel.savedBooks.value.first()
        viewModel.deleteBook(savedEntity)
        advanceUntilIdle()

        assertTrue(viewModel.savedBooks.value.isEmpty())
    }
}