package io.github.rwx.p2p

/** Bounds direct feature sends, including bytes already accepted by the native channel. */
object FeatureSendBudget {
    fun accepts(message: FeatureMessage, bufferedBytes: Long, encodedBytes: Int): Boolean {
        val limit = 4L * 1024 * 1024
        return encodedBytes in 1..(1024 * 1024) && bufferedBytes in 0..(limit - encodedBytes)
    }
}
