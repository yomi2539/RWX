package io.github.rwx.steam

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket
import java.nio.ByteBuffer
import java.util.Objects
import java.util.concurrent.LinkedBlockingDeque

/** Presents reliable Steam packets as the byte stream expected by the game protocol. */
internal class SteamPeerSocket(
    private val send: (ByteArray) -> Unit,
    private val onClose: () -> Unit,
) : Socket() {
    @Volatile private var closed = false
    private val packets = LinkedBlockingDeque<ByteBuffer>()
    private val input = object : InputStream() {
        override fun read(): Int {
            val one = ByteArray(1)
            return if (read(one, 0, 1) < 0) -1 else one[0].toInt() and 255
        }

        override fun read(bytes: ByteArray, offset: Int, length: Int): Int {
            Objects.checkFromIndexSize(offset, length, bytes.size)
            if (length == 0) return 0
            if (closed) return -1
            val packet = try {
                packets.takeFirst()
            } catch (error: InterruptedException) {
                Thread.currentThread().interrupt()
                throw IOException("Steam connection interrupted", error)
            }
            if (closed) return -1
            val count = minOf(length, packet.remaining())
            packet.get(bytes, offset, count)
            if (packet.hasRemaining()) packets.addFirst(packet)
            return count
        }
    }
    private val output = object : OutputStream() {
        override fun write(value: Int) = write(byteArrayOf(value.toByte()), 0, 1)

        @Synchronized
        override fun write(bytes: ByteArray, offset: Int, length: Int) {
            Objects.checkFromIndexSize(offset, length, bytes.size)
            if (closed) throw IOException("Steam connection closed")
            var position = offset
            val end = offset + length
            while (position < end) {
                val next = minOf(end, position + 256_000)
                send(bytes.copyOfRange(position, next))
                position = next
            }
        }
    }

    fun receive(bytes: ByteArray) {
        if (!closed && bytes.isNotEmpty()) packets.addLast(ByteBuffer.wrap(bytes))
    }

    @Synchronized
    override fun close() {
        if (closed) return
        closed = true
        packets.clear()
        packets.addLast(ByteBuffer.allocate(0))
        onClose()
    }

    override fun getInputStream(): InputStream = input
    override fun getOutputStream(): OutputStream = output
    override fun isClosed(): Boolean = closed
    override fun isConnected(): Boolean = !closed
    override fun isBound(): Boolean = !closed
    override fun isInputShutdown(): Boolean = closed
    override fun isOutputShutdown(): Boolean = closed
    override fun shutdownInput() = close()
    override fun shutdownOutput() = close()
    override fun getPort(): Int = 5555
    override fun getLocalPort(): Int = 5555
    override fun getTcpNoDelay(): Boolean = true
    override fun setTcpNoDelay(on: Boolean) = Unit
    override fun getKeepAlive(): Boolean = true
    override fun setKeepAlive(on: Boolean) = Unit
    override fun getSoTimeout(): Int = 0
    override fun setSoTimeout(timeout: Int) = Unit
    override fun toString(): String = "<SteamPeerSocket>"
}
