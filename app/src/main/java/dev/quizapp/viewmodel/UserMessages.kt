package dev.quizapp.viewmodel

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * One-shot messages (as string resource ids) a ViewModel wants shown to the
 * user, e.g. in a snackbar. Each message is delivered to one collector once.
 */
class UserMessages {
    private val channel = Channel<Int>(Channel.BUFFERED)

    /** The messages to show, in the order they were posted. */
    val messages: Flow<Int> = channel.receiveAsFlow()

    /** Logs [error] and queues [messageRes] for the user. */
    fun report(error: Throwable, @StringRes messageRes: Int) {
        Log.e(TAG, "Database operation failed", error)
        channel.trySend(messageRes)
    }

    private companion object {
        const val TAG = "QuizApp"
    }
}

/**
 * Launches [block] in [viewModelScope]; if it throws (e.g. a database error),
 * the error is reported through [messages] as [errorRes] and [onError] runs,
 * instead of the app crashing. Cancellation is not treated as an error.
 */
fun ViewModel.launchCatching(
    messages: UserMessages,
    @StringRes errorRes: Int,
    onError: () -> Unit = {},
    block: suspend () -> Unit
): Job = viewModelScope.launch {
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        messages.report(e, errorRes)
        onError()
    }
}
