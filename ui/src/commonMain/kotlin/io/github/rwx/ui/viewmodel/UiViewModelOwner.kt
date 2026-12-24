package io.github.rwx.ui.viewmodel

import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.CreationExtras
import kotlin.reflect.KClass

/** One application session owns all feature models and clears them together on shutdown. */
class UiViewModelOwner : ViewModelStoreOwner, LifecycleOwner, AutoCloseable {
    override val viewModelStore = ViewModelStore()
    override val lifecycle = LifecycleRegistry(this)
    private var closed = false

    init {
        lifecycle.currentState = Lifecycle.State.RESUMED
    }

    fun <T : ViewModel> get(type: KClass<T>, key: String = requireNotNull(type.qualifiedName), create: () -> T): T {
        check(!closed) { "The UI session has been closed" }
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <VM : ViewModel> create(modelClass: KClass<VM>, extras: CreationExtras): VM {
                require(modelClass == type)
                return create() as VM
            }
        }
        return ViewModelProvider.create(this, factory)[key, type]
    }

    fun updateLifecycle(state: Lifecycle.State) {
        if (!closed) lifecycle.currentState = state
    }

    override fun close() {
        if (closed) return
        closed = true
        lifecycle.currentState = Lifecycle.State.DESTROYED
        viewModelStore.clear()
    }
}
