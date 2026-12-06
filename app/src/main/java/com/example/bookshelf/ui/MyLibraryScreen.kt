package com.example.bookshelf.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.bookshelf.R
import com.example.bookshelf.data.local.BookEntity

@Composable
fun MyLibraryScreen(
    savedBooks: List<BookEntity>,
    onToggleReadStatus: (BookEntity) -> Unit,
    onDeleteBook: (BookEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (savedBooks.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.empty_shelf),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    } else {
        // stable keys again so deleting or toggling one book doesn't make the whole list jump around.
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(
                items = savedBooks,
                key = { book -> book.id }
            ) { book ->
                SavedBookCard(
                    book = book,
                    onToggleReadStatus = { onToggleReadStatus(book) },
                    onDeleteClick = { onDeleteBook(book) }
                )
            }
        }
    }
}

@Composable
private fun SavedBookCard(
    book: BookEntity,
    onToggleReadStatus: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtitle = if (book.publishedYear != null) {
        stringResource(R.string.author_with_year_format, book.author, book.publishedYear)
    } else {
        book.author
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = book.coverUrl.ifBlank { null },
                contentDescription = stringResource(R.string.book_cover_desc, book.title),
                placeholder = painterResource(R.drawable.ic_book_placeholder),
                error = painterResource(R.drawable.ic_book_error),
                fallback = painterResource(R.drawable.ic_book_error),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(64.dp)
                    .height(96.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // flipping this writes to Room; the UI updates itself once the Flow emits back.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(
                        checked = book.isCompleted,
                        onCheckedChange = { onToggleReadStatus() }
                    )
                    Text(
                        text = if (book.isCompleted) {
                            stringResource(R.string.status_completed)
                        } else {
                            stringResource(R.string.status_reading)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (book.isCompleted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_book_desc, book.title),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyLibraryScreenPreview() {
    MyLibraryScreen(
        savedBooks = listOf(
            BookEntity("OL1W", "The Linux Command Line", "William Shotts", "", 2012, isCompleted = false),
            BookEntity("OL2W", "Minecraft: Redstone Handbook", "Nick Farwell", "", 2014, isCompleted = true)
        ),
        onToggleReadStatus = {},
        onDeleteBook = {}
    )
}