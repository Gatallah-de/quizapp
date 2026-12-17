package dev.quizapp.ui.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.Flow

/** The app-wide snackbar host, provided by the root scaffold in AppNavHost. */
val LocalSnackbarHostState = staticCompositionLocalOf<SnackbarHostState> {
    error("No SnackbarHostState provided")
}

/** Shows every message from [messages] (string resource ids) in the app-wide snackbar. */
@Composable
fun ShowUserMessages(messages: Flow<Int>) {
    val snackbarHostState = LocalSnackbarHostState.current
    val resources = LocalContext.current.resources
    LaunchedEffect(messages) {
        messages.collect { snackbarHostState.showSnackbar(resources.getString(it)) }
    }
}
