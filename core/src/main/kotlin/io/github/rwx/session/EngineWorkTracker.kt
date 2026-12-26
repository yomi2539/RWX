package io.github.rwx.session

import java.util.concurrent.atomic.AtomicReference

/** Tracks physical engine work even after its logical request has been superseded. */
internal class EngineWorkTracker {
    enum class Kind { Preload, Map, ModReload }
    class Ticket(val kind: Kind)

    private val tasks = AtomicReference<Set<Ticket>>(emptySet())
    val isBusy: Boolean get() = tasks.get().isNotEmpty()
    fun contains(kind: Kind): Boolean = tasks.get().any { it.kind == kind }

    fun begin(kind: Kind): Ticket {
        val ticket = Ticket(kind)
        update { it + ticket }
        return ticket
    }

    fun end(ticket: Ticket) = update { it - ticket }

    private fun update(transform: (Set<Ticket>) -> Set<Ticket>) {
        while (true) {
            val current = tasks.get()
            val next = transform(current)
            if (next == current || tasks.compareAndSet(current, next)) return
        }
    }
}
