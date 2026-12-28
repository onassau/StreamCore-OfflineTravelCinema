package nl.streamcore.offline

import android.os.ProxyFileDescriptorCallback
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.system.ErrnoException
import android.system.OsConstants
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * A film in sealed blocks: each block has its own nonce, the encrypted content and a tag (AES-256-GCM).
 * The number of the block and the size of the film are part of the check, so a block that moved or is missing shows.
 * No part of a film is ever on disk without its seal.
 */
internal class Sealed(file: File, private val key: SecretKey, private val total: Long, write: Boolean = false) : AutoCloseable {
    private val disk = RandomAccessFile(file, if (write) "rw" else "r")
    private val random = SecureRandom()
    private var cached = -1L
    private var plain = ByteArray(0)
    private var end = plainLength(disk.length(), total)

    /** What is safely stored. A block that was half written, after a power cut for example, does not count. */
    val length get() = end

    @Synchronized fun append(data: ByteArray, size: Int) {
        require(end % BLOCK == 0L && size > 0 && end + size <= total && (size == BLOCK || end + size == total)) { "Whole blocks only" }
        val nonce = ByteArray(NONCE).also(random::nextBytes)
        val sealed = cipher(Cipher.ENCRYPT_MODE, end / BLOCK, nonce).doFinal(data, 0, size)
        disk.seek(end / BLOCK * STORED); disk.write(nonce + sealed)
        end += size
    }
    fun sync() = disk.fd.sync()

    @Synchronized fun read(offset: Long, size: Int, into: ByteArray): Int {
        val until = minOf(offset + size, total); var done = 0
        while (offset + done < until) {
            val at = offset + done; val index = at / BLOCK
            if (index != cached) { plain = open(index); cached = index }
            val from = (at % BLOCK).toInt(); val n = minOf((until - at).toInt(), plain.size - from)
            plain.copyInto(into, done, from, from + n); done += n
        }
        return done
    }
    private fun open(index: Long): ByteArray {
        val size = minOf(BLOCK.toLong(), total - index * BLOCK).toInt()
        val nonce = ByteArray(NONCE); val sealed = ByteArray(size + TAG)
        disk.seek(index * STORED); disk.readFully(nonce); disk.readFully(sealed)
        return cipher(Cipher.DECRYPT_MODE, index, nonce).doFinal(sealed)
    }
    private fun cipher(mode: Int, index: Long, nonce: ByteArray) = Cipher.getInstance("AES/GCM/NoPadding").apply {
        init(mode, key, GCMParameterSpec(TAG * 8, nonce)); updateAAD(ByteBuffer.allocate(16).putLong(index).putLong(total).array())
    }
    override fun close() = disk.close()

    companion object {
        const val BLOCK = 64 * 1024
        const val NONCE = 12
        const val TAG = 16
        const val STORED = BLOCK + NONCE + TAG
        fun plainLength(stored: Long, total: Long): Long {
            val whole = stored / STORED * BLOCK; val rest = stored % STORED
            return if (rest > NONCE + TAG && whole + rest - NONCE - TAG == total) total else minOf(whole, maxOf(total, 0))
        }
    }
}

/** Every film has a key of its own. On disk it is only kept wrapped, by a key that Android keeps and never gives away. */
internal interface Keys {
    fun create(): String
    fun open(wrapped: String): SecretKey
}
internal open class WrappedKeys(private val master: () -> SecretKey) : Keys {
    override fun create(): String {
        val raw = ByteArray(32).also(SecureRandom()::nextBytes)
        val c = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, master()) }
        return Base64.getEncoder().encodeToString(c.iv + c.doFinal(raw)).also { raw.fill(0) }
    }
    override fun open(wrapped: String): SecretKey {
        val w = Base64.getDecoder().decode(wrapped)
        val c = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.DECRYPT_MODE, master(), GCMParameterSpec(128, w, 0, 12)) }
        return SecretKeySpec(c.doFinal(w, 12, w.size - 12), "AES")
    }
}
internal object DeviceKeys : WrappedKeys(::deviceKey)

private val creating = Any()
private fun deviceKey(): SecretKey = synchronized(creating) {
    val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (store.getKey("shelf", null) as SecretKey?) ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
        init(KeyGenParameterSpec.Builder("shelf", KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build())
    }.generateKey()
}

/** Gives a player an ordinary file to seek in. A block is opened only when the player asks for it. */
internal class SealedReader(private val sealed: Sealed, private val total: Long, private val damaged: () -> Unit, private val closed: () -> Unit) : ProxyFileDescriptorCallback() {
    override fun onGetSize() = total
    override fun onRead(offset: Long, size: Int, data: ByteArray): Int = try { sealed.read(offset, size, data) } catch (e: Exception) {
        if (e is GeneralSecurityException) damaged()
        throw ErrnoException("read", OsConstants.EIO)
    }
    override fun onRelease() { sealed.close(); closed() }
}
