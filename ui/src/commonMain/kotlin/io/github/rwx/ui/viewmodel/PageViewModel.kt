package io.github.rwx.ui.viewmodel

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import kotlinx.coroutines.flow.StateFlow

/** Drafts and filters belong to one navigation entry, including repeated destinations. */
class PageViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    private val textFields = mutableMapOf<String, TextFieldState>()

    @OptIn(SavedStateHandleSaveableApi::class)
    fun textField(key: String, initialValue: String = ""): TextFieldState = textFields.getOrPut(key) {
        savedState.saveable(key = "text:$key", saver = TextFieldState.Saver) { TextFieldState(initialValue) }
    }

    fun <T> value(key: String, initialValue: T): StateFlow<T> = savedState.getStateFlow(key, initialValue)
    fun <T> setValue(key: String, value: T) {
        savedState[key] = value
    }
}
