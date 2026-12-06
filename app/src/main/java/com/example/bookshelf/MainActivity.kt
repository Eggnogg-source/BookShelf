package com.example.bookshelf

import android.os.Bundle
import androidx.activity.*
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.bookshelf.data.local.BookDatabase
import com.example.bookshelf.data.remote.NetworkClient
import com.example.bookshelf.data.repo.BookRepositoryImpl
import com.example.bookshelf.ui.*
import com.example.bookshelf.ui.theme.BookShelfTheme
import com.example.bookshelf.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Wiring Room, Retrofit, and the manual factory here since Hilt is banned. At least it's easy to trace.
        val database = BookDatabase.getDatabase(applicationContext)
        val repo = BookRepositoryImpl(
            apiService = NetworkClient.apiService,
            bookDao = database.bookDao()
        )
        val factory = BookShelfViewModelFactory(repo)

        setContent {
            BookShelfTheme {
                BookShelfApp(factory = factory)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookShelfApp(
    factory: BookShelfViewModelFactory,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val viewModel: BookShelfViewModel = viewModel(factory = factory)

    // lifecycle-aware collection so we stop burning resources if the app gets backgrounded.
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchUiState by viewModel.searchUiState.collectAsStateWithLifecycle()
    val savedBooks by viewModel.savedBooks.collectAsStateWithLifecycle()
    val savedBookIds = remember(savedBooks) { savedBooks.map { it.id }.toSet() }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "search"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (currentRoute == "library") {
                            stringResource(R.string.heading_library_screen)
                        } else {
                            stringResource(R.string.heading_search_screen)
                        }
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.tab_book_search)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_book_search)) },
                    selected = currentRoute == "search",
                    onClick = {
                        // Back-stack flags from Module 7 so spamming tabs doesn't pile up 20 copies of the same screen.
                        navController.navigate("search") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = stringResource(R.string.tab_my_library)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_my_library)) },
                    selected = currentRoute == "library",
                    onClick = {
                        navController.navigate("library") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        // Passing innerPadding down so the top and bottom bars don't swallow the first or last card.
        NavHost(
            navController = navController,
            startDestination = "search",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = "search") {
                BookSearchScreen(
                    searchQuery = searchQuery,
                    searchUiState = searchUiState,
                    savedBookIds = savedBookIds,
                    onQueryChange = viewModel::onSearchQueryChange,
                    onSearchClick = { viewModel.searchBooks() },
                    onRetryClick = viewModel::retrySearch,
                    onAddBookClick = viewModel::saveBook
                )
            }
            composable(route = "library") {
                MyLibraryScreen(
                    savedBooks = savedBooks,
                    onToggleReadStatus = viewModel::toggleReadStatus,
                    onDeleteBook = viewModel::deleteBook
                )
            }
        }
    }
}