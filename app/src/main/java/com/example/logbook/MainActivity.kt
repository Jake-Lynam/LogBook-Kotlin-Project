package com.example.logbook

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.logbook.data.Book
import com.example.logbook.model.BookViewModel
import com.example.logbook.network.OpenLibraryApi
import com.example.logbook.screens.LibraryScreen
import com.example.logbook.screens.LogBookScreen
import com.example.logbook.screens.StatsScreen
import com.example.logbook.ui.theme.AppTheme
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Main screen of the app. Sets up the light sensor and theme, then loads everything else.
// Nav bar is based on the NavApp lab, form state and snackbar is based on the SimpleNotes lab.
// Reference: GenAi see prompt(s) (5, 7, 11, 13, 14, 15) in report
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            // Light sensor bit, taken from the Week 10 lab (ScalarSensorsScreen)
            // and cut down to just the light sensor.
            val context = LocalContext.current
            val manager = remember(context) {
                context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            }

            // Holds the latest light reading. Starts as null until the first reading comes in.
            var light by remember { mutableStateOf<Float?>(null) }
            val lightSensor = remember(manager) {
                manager.getDefaultSensor(Sensor.TYPE_LIGHT)
            }

            // Every time the sensor gets a new value, save it into "light"
            val listener = remember(manager) {
                object : SensorEventListener {
                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                    override fun onSensorChanged(event: SensorEvent) {
                        light = event.values[0]
                        // Used this to test what readings my phone was giving
                        Log.d("LightSensor", "lux = ${event.values[0]}")

                    }
                }
            }

            // RegisterSensors is from the lab - it starts listening when the app is open
            // and stops when it goes into the background so it doesn't waste battery
            val sensors = remember(manager) { listOf(lightSensor) }
            RegisterSensors(manager, sensors, listener)

            // If the room is dark switch to dark mode.
            // If there's no reading yet just go with whatever the phone is set to.
            val darkMode = light?.let { it < 10f } ?: isSystemInDarkTheme()

            // My Theme Builder theme, with dark mode decided by the sensor above
            AppTheme(darkTheme = darkMode) {
                LogBookApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogBookApp(viewModel: BookViewModel = viewModel()) {
    // Which tab is open
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.LOGBOOK) }

    // Everything typed into the Log-Book form. Kept up here (not in the screen)
    // so it doesn't get lost when switching tabs or rotating the phone.
    var title by rememberSaveable { mutableStateOf("") }
    var author by rememberSaveable { mutableStateOf("") }
    var isbn by rememberSaveable { mutableStateOf("") }
    var genre by rememberSaveable { mutableStateOf("") }
    var pages by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("want to read") }
    var currentPage by rememberSaveable { mutableStateOf("") }
    var rating by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    // Saving flag + messages coming back from the ViewModel
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    // null = adding a new book, a Book = editing that book
    var editingBook by remember { mutableStateOf<Book?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Lookup messages. Have to grab these here because stringResource
    // can't be called inside the coroutine further down.
    val notFoundMessage = stringResource(R.string.isbn_not_found)
    val lookupFailedMessage = stringResource(R.string.lookup_failed)

    // Retrofit setup for Open Library, same way as the Week 9 networking lab
    val api = remember {
        Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenLibraryApi::class.java)
    }

    // Looks up the ISBN online and fills in the title, author and pages.
    // Runs in a coroutine so the app doesn't freeze while it waits for the internet.
    fun lookupIsbn() {
        scope.launch {
            try {
                val result = api.lookup("ISBN:${isbn.trim()}")
                // Open Library sends back a map with the ISBN as the key, so just take the first book
                val found = result.values.firstOrNull()
                if (found == null) {
                    snackbarHostState.showSnackbar(notFoundMessage)
                } else {
                    // If Open Library is missing something, keep what the user already typed
                    title = found.title ?: title
                    author = found.authors?.firstOrNull()?.name ?: author
                    pages = found.number_of_pages?.toString() ?: pages
                }
            } catch (e: Exception) {
                // No internet or something went wrong - show a message instead of crashing
                snackbarHostState.showSnackbar(lookupFailedMessage)
            }
        }
    }


    // Puts the form back to empty
    fun clearForm() {
        title = ""; author = ""; isbn = ""; genre = ""; pages = ""
        status = "want to read"; currentPage = ""; rating = ""; notes = ""
    }

    // Shows whatever message the ViewModel sets (e.g. "Book saved") in a snackbar
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    // Bottom nav bar with the three screens
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painter = painterResource(it.icon),
                            contentDescription = stringResource(it.label)
                        )
                    },
                    label = { Text(stringResource(it.label)) },
                    selected = it == currentDestination,
                    onClick = {
                        // If you leave while editing a book, cancel the edit and clear the form
                        if (editingBook != null) {
                            editingBook = null
                            clearForm()
                        }
                        currentDestination = it
                    },

                    )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize(),
            snackbarHost = {
                SnackbarHost(snackbarHostState)
            },
            // Top bar shows the name of the current tab
            topBar = {CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(currentDestination.label),
                        fontWeight = FontWeight.Bold
                    ) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),

                expandedHeight = 48.dp
            )
            } ){ innerPadding ->

            // Show the screen for whichever tab is selected
            when (currentDestination) {
                AppDestinations.LOGBOOK -> {
                    LogBookScreen(
                        // Same form is used for adding and editing, just the heading and button change
                        heading = if (editingBook == null) stringResource(R.string.heading_log)
                        else stringResource(R.string.heading_edit),
                        saveLabel = if (editingBook == null) stringResource(R.string.save_book)
                        else stringResource(R.string.update_book),
                        title = title,
                        author = author,
                        isbn = isbn,
                        pages = pages,
                        status = status,
                        genre = genre,
                        currentPage = currentPage,
                        rating = rating,
                        notes = notes,
                        // When the user types, update the matching variable
                        onCurrentPageChange = {currentPage = it},
                        onRatingChange = {rating = it},
                        onNotesChange = {notes = it},
                        onGenreChange = { genre = it },
                        onTitleChange = { title = it },
                        onAuthorChange = { author = it },
                        onIsbnChange = { isbn = it },
                        onPagesChange = { pages = it },
                        onStatusChange = { status = it },
                        saving = saving,

                        onSave = {
                            if (editingBook == null) {
                                // New book, so insert it
                                viewModel.addBook(title, author, isbn, pages, status, genre, rating, notes, currentPage)
                            } else if (title.isNotBlank()) {
                                // Editing, so copy the old book with the new values.
                                // copy() keeps the same id so Room updates that row instead of adding a new one.
                                viewModel.updateBook(
                                    editingBook!!.copy(
                                        title = title.trim(),
                                        author = author.trim(),
                                        isbn = isbn.trim().ifEmpty { null },
                                        pages = pages.trim().toIntOrNull(),
                                        status = status,
                                        genre = genre.trim().ifEmpty { null },
                                        rating = rating.trim().toIntOrNull()?.takeIf { it in 1..5 },
                                        notes = notes.trim().ifEmpty { null },
                                        currentPage = currentPage.trim().toIntOrNull()
                                    )
                                )
                            }
                            // Only clear the form if the save actually went through
                            // (if the title was empty, leave their stuff there)
                            if (title.isNotBlank()) {
                                editingBook = null
                                clearForm()
                            }
                        },
                        onLookup = { lookupIsbn() },
                        modifier = Modifier.padding(innerPadding),

                        )
                }

                AppDestinations.LIBRARY -> {
                    LibraryScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding),
                        onBookClick = { book ->
                            // Tapping a book fills the form with its details and opens it for editing.
                            // Numbers get turned back into text since the form fields hold text.
                            editingBook = book
                            title = book.title
                            author = book.author
                            isbn = book.isbn ?: ""
                            genre = book.genre ?: ""
                            pages = book.pages?.toString() ?: ""
                            status = book.status
                            currentPage = book.currentPage?.toString() ?: ""
                            rating = book.rating?.toString() ?: ""
                            notes = book.notes ?: ""
                            currentDestination = AppDestinations.LOGBOOK
                        }
                    )
                }
                AppDestinations.STATS -> {
                    StatsScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))                }
            }
        }
    }
}



// The three tabs in the nav bar. Labels come from strings.xml so they translate,
// icons were made with Vector Asset.
enum class AppDestinations(
    @StringRes val label: Int,
    @DrawableRes val icon: Int
) {
    LOGBOOK(R.string.nav_logbook, R.drawable.ic_reading),
    LIBRARY(R.string.nav_library, R.drawable.ic_library),
    STATS(R.string.nav_stats, R.drawable.outline_bar_chart_24)
}