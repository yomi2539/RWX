package io.github.rwx.session

import io.github.rwx.logger
import kotlinx.coroutines.*
import kotlin.coroutines.CoroutineContext

/** Process-wide work, including retained native-session preparation across Activity recreation. */
internal object ApplicationScope : CoroutineScope {
    val job = SupervisorJob()
    override val coroutineContext: CoroutineContext = job + Dispatchers.Default
}

fun launchOnIO(name: String?=null,
               start: CoroutineStart = CoroutineStart.DEFAULT,
               exceptionHandler: (CoroutineContext, Throwable) -> Unit = { _, t ->
                   if (t !is CancellationException) logger.error(
                       t
                   )
               },
               block: suspend CoroutineScope.() -> Unit): Job {
    val effectiveName = name ?: "IO-${System.identityHashCode(block)}"
    val ctx =
        SupervisorJob(ApplicationScope.job) + Dispatchers.IO + CoroutineName(effectiveName) + CoroutineExceptionHandler(
            exceptionHandler
        )
    return ApplicationScope.launch(ctx, start, block)
}

