package io.github.rwx.app

import kotlinx.coroutines.*
import kotlin.coroutines.CoroutineContext

/** Native UI dispatcher: Swing on desktop, the main looper on Android. */
object FrontendScope : CoroutineScope {
    override val coroutineContext: CoroutineContext = SupervisorJob() + Dispatchers.Main.immediate
}
