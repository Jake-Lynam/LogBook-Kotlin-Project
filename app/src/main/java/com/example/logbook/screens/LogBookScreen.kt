package com.example.logbook.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.logbook.R

// The form for adding a book (and editing one, MainActivity just changes the heading and button).
// Based on AddNoteScreen from the SimpleNotes lab.
// The screen doesn't hold any data itself, it gets the values passed in and calls the
// on...Change functions when the user types, so MainActivity keeps track of everything.
// Reference: GenAi see prompt(s) (8, 9, 15) in report
@Composable
fun LogBookScreen(
    heading: String,
    saveLabel: String,
    title: String,
    author: String,
    isbn: String,
    pages: String,
    currentPage: String,
    rating: String,
    notes: String,
    status: String,
    genre: String,
    onGenreChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onIsbnChange: (String) -> Unit,
    onPagesChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onCurrentPageChange: (String) -> Unit,
    onRatingChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    saving: Boolean,
    onSave: () -> Unit,
    onLookup: () -> Unit,
    modifier: Modifier = Modifier

) {
    // LazyColumn so the form scrolls when it's longer than the screen.
    LazyColumn(modifier
        .fillMaxSize()
        .imePadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text(heading, style = MaterialTheme.typography.headlineMedium) }

        // ISBN box with the Look up button beside it.
        // weight(1f) lets the text box take up whatever space the button doesn't need.
        item {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(isbn, onIsbnChange,
                    label = { Text(stringResource(R.string.label_isbn)) }, singleLine = true,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Button(onClick = onLookup) { Text(stringResource(R.string.look_up)) }
            }
        }

        item { OutlinedTextField(title, onTitleChange,
            label = { Text(stringResource(R.string.label_title)) }, singleLine = true,
            modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(author, onAuthorChange,
            label = { Text(stringResource(R.string.label_author)) }, singleLine = true,
            modifier = Modifier.fillMaxWidth()) }

        // Number fields open the number keyboard so there's less typing
        item { OutlinedTextField(
            pages, onPagesChange,
            label = { Text(stringResource(R.string.label_pages)) }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )}
        item { OutlinedTextField(
            currentPage, onCurrentPageChange,
            label = { Text(stringResource(R.string.current_page)) }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )}
        item { OutlinedTextField(genre, onGenreChange,
            label = { Text(stringResource(R.string.genre)) }, singleLine = true,
            modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(rating, onRatingChange,
            label = { Text(stringResource(R.string.rating_1_5)) }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) }

        // Bigger box for notes since they can be a few lines long
        item { OutlinedTextField(notes, onNotesChange,
            label = { Text(stringResource(R.string.label_notes)) }, minLines = 3,
            modifier = Modifier.fillMaxWidth()) }

        // Status chips - tap one to pick it, only one can be picked at a time.
        // The value saved is always the same ("want to read" etc.), only the label gets translated.
        // weight(1f) on each chip makes them all the same width.
        item{

            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = status == "want to read",
                    onClick = {onStatusChange("want to read")},
                    label = {Text(stringResource(R.string.want_to_read),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        maxLines = 1)
                    },
                    modifier = Modifier.weight(1f))

                FilterChip(selected = status == "reading",
                    onClick = {onStatusChange("reading")},
                    label = {Text(stringResource(R.string.status_reading),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        maxLines = 1)
                    },
                    modifier = Modifier.weight(1f))

                FilterChip(selected = status == "read",
                    onClick = {onStatusChange("read")},
                    label = {Text(stringResource(R.string.status_read),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        maxLines = 1)
                    },
                    modifier = Modifier.weight(1f))

            }
        }

        // Save button. It's disabled while saving so you can't tap it twice and add the book twice.
        item { Button(onClick = onSave, enabled = !saving) {
            Text(if (saving) stringResource(R.string.saving) else saveLabel)
        } }
    }
}