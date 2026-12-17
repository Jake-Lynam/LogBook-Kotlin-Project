package com.example.logbook.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.logbook.R
import com.example.logbook.data.Book
import com.example.logbook.model.BookViewModel

// Shows all the saved books as a scrolling list of cards.
// Based on SavedNotesScreen from the SimpleNotes lab.
// Tap a card to edit the book, or hit Delete to remove it.
// Reference: GenAi see prompt(s) (10, 15) in report
@Composable
fun LibraryScreen(viewModel: BookViewModel, modifier: Modifier = Modifier, onBookClick: (Book) -> Unit) {

    // Colours for the cards: background + text colour.
    // Each one has a dark text colour so it's still easy to read.
    val cardColours = listOf(
        Color(0xFFFFF3C4) to Color(0xFF4A3B00),  // yellow
        Color(0xFFFFDAD6) to Color(0xFF5C0A0A),  // red
        Color(0xFFD6E4FF) to Color(0xFF0A2A5C)   // blue
    )

    // Gets the books from Room. Whenever a book is added, changed or deleted
    // Room sends a new list and the screen updates by itself.
    val books by viewModel.allBooks.collectAsStateWithLifecycle(initialValue = emptyList())

    // Shown when a book doesn't have something filled in (no ISBN, no rating etc.)
    val notSet = stringResource(R.string.not_set)

    // LazyColumn only draws the cards that are actually on screen, so it scrolls smoothly
    LazyColumn(modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(stringResource(R.string.library_heading, books.size),
            style = MaterialTheme.typography.headlineMedium) }
        if (books.isEmpty()) item { Text(stringResource(R.string.library_empty)) }

        // One card per book. The key (book id) helps Compose keep track of which card is which.
        items(books, key = { it.id },) { book ->
            // Pick a colour using the id so each book always gets the same colour
            val (background, textColour) = cardColours[book.id % cardColours.size]

            // The database saves the status as "want to read" etc. in English,
            // so this turns it into the right label for whatever language the app is in
            val statusLabel = when (book.status) {
                "reading" -> stringResource(R.string.status_reading)
                "read" -> stringResource(R.string.status_read)
                else -> stringResource(R.string.want_to_read)
            }

            // Tapping the card sends the book back to MainActivity so it can open the edit form
            Card(Modifier.fillMaxWidth()
                .clickable { onBookClick(book) },
                colors = CardDefaults.cardColors(
                    containerColor = background,
                    contentColor = textColour),
            ) {
                Column(Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(book.title, style = MaterialTheme.typography.titleLarge)
                    Text(book.author)
                    // ?: notSet = show "Not set" if the value is empty
                    Text(stringResource(R.string.card_isbn, book.isbn ?: notSet))
                    Text(stringResource(R.string.card_status, statusLabel))
                    Text(stringResource(R.string.card_current_page, book.currentPage?.toString() ?: notSet))
                    Text(stringResource(R.string.card_genre, book.genre ?: notSet))
                    Text(stringResource(R.string.card_rating, book.rating?.toString() ?: notSet))

                    // Red delete button (uses the theme's error colour so it stands out)
                    Button(
                        onClick = { viewModel.deleteBook(book) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text(stringResource(R.string.delete))
                    }
                }
            }
        }
    }
}