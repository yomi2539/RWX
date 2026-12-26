package io.github.rwx.app

internal class AppLifetime : AutoCloseable {
    private val closeActions = mutableListOf<() -> Unit>()
    private var closed = false

    fun <T : AutoCloseable> own(resource: T): T {
        onClose(resource::close)
        return resource
    }

    fun onClose(action: () -> Unit) {
        check(!closed) { "The application session has been closed" }
        closeActions += action
    }

    override fun close() {
        if (closed) return
        closed = true
        var failure: Throwable? = null
        for (action in closeActions.asReversed()) {
            try {
                action()
            } catch (error: Throwable) {
                if (failure == null) failure = error else if (failure !== error) failure.addSuppressed(error)
            }
        }
        closeActions.clear()
        failure?.let { throw it }
    }
}
