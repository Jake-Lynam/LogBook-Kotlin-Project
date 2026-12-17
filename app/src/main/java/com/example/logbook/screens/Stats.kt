package com.example.logbook.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.logbook.R
import com.example.logbook.model.BookViewModel

// Shows totals worked out from the books in the Room database.
// Reference: GenAi see prompt(s) (12, 15) in report
@Composable
fun StatsScreen(viewModel: BookViewModel, modifier: Modifier = Modifier) {
    val books by viewModel.allBooks.collectAsStateWithLifecycle(initialValue = emptyList())

    // Calculations
    val totalBooks = books.size
    val finished = books.count { it.status == "read" }
    val reading = books.count { it.status == "reading" }
    val wantToRead = books.count { it.status == "want to read" }
    val pagesRead = books.sumOf { it.currentPage ?: 0 }

    // Display
    Column(modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.stats_heading), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.stats_total, totalBooks))
        Text(stringResource(R.string.stats_finished, finished))
        Text(stringResource(R.string.stats_reading, reading))
        Text(stringResource(R.string.stats_want_to_read, wantToRead))
        Text(stringResource(R.string.stats_pages_read, pagesRead))
    }
}