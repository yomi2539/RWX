package io.github.rwx

import kotlinx.coroutines.ExperimentalForInheritanceCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.reflect.KMutableProperty0

@OptIn(ExperimentalForInheritanceCoroutinesApi::class)
class VarBackedStateFlow<T>(
    private val read: () -> T,
    private val write: (T) -> Unit,
    private val backing: MutableStateFlow<T> = MutableStateFlow(read()),
) : MutableStateFlow<T> by backing {

    override var value: T
        get() = read()
        set(newValue) {
            write(newValue)
            backing.value = newValue
        }

    override val replayCache: List<T>
        get() = listOf(read())

    override suspend fun emit(value: T) { this.value = value }
    override fun tryEmit(value: T): Boolean { this.value = value; return true }

    override fun compareAndSet(expect: T, update: T): Boolean {
        if (read() != expect) return false
        this.value = update
        return true
    }

//    fun publish() { backing.value = read() }

    constructor(property: KMutableProperty0<T>) : this(
        { property.get() }, { property.set(it) }
    )
}