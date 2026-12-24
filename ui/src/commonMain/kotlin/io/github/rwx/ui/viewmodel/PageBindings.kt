package io.github.rwx.ui.viewmodel

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle

internal val LocalPageViewModel = staticCompositionLocalOf<PageViewModel?> { null }
internal val LocalUiViewModelOwner = staticCompositionLocalOf<UiViewModelOwner?> { null }

@Composable
internal fun <T> rememberPageValue(key: String, initialValue: T): MutableState<T> {
    val model = LocalPageViewModel.current ?: return rememberSaveable(key) { mutableStateOf(initialValue) }
    val observed = remember(model, key) { model.value(key, initialValue) }.collectAsStateWithLifecycle()
    return remember(model, key, observed) {
        object : MutableState<T> {
            override var value: T
                get() = observed.value
                set(value) {
                    model.setValue(key, value)
                }

            override fun component1(): T = value
            override fun component2(): (T) -> Unit = { value = it }
        }
    }
}

@Composable
internal fun rememberPageTextField(key: String, initialValue: String = ""): TextFieldState {
    val model = LocalPageViewModel.current ?: return rememberSaveable(key, saver = TextFieldState.Saver) {
        TextFieldState(initialValue)
    }
    return remember(model, key) { model.textField(key, initialValue) }
}
