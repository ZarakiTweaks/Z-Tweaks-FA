package com.flagship.animations.adb

import android.content.Context
import android.hardware.usb.UsbDevice
import android.os.Build
import android.sun.security.x509.AlgorithmId
import android.sun.security.x509.CertificateAlgorithmId
import android.sun.security.x509.CertificateIssuerName
import android.sun.security.x509.CertificateSerialNumber
import android.sun.security.x509.CertificateSubjectName
import android.sun.security.x509.CertificateValidity
import android.sun.security.x509.CertificateVersion
import android.sun.security.x509.CertificateX509Key
import android.sun.security.x509.X500Name
import android.sun.security.x509.X509CertImpl
import android.sun.security.x509.X509CertInfo
import io.github.muntashirakon.adb.AbsAdbConnectionManager
import io.github.muntashirakon.adb.AdbStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.conscrypt.Conscrypt
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.math.BigInteger
import java.net.Inet4Address
import java.net.NetworkInterface
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.Security
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Date
import java.util.concurrent.TimeUnit

data class ShellResult(
    val exitCode: Int,
    val output: String
) {
    val isSuccess: Boolean get() = exitCode == 0
}

enum class ConnectionMode {
    NONE,
    WIRELESS,
    USB_OTG,
    TCP_LOCAL,
    SHIZUKU,
    ROOT
}

class AdbClientManager private constructor(context: Context) : AbsAdbConnectionManager() {

    private val appContext = context.applicationContext
    private val adbPrefs = appContext.getSharedPreferences("ztweaks_adb_state", Context.MODE_PRIVATE)
    private val keyFile = File(appContext.filesDir, "adb_rsa.pk8")
    private val certFile = File(appContext.filesDir, "adb_cert.der")

    private val keyPair: Pair<PrivateKey, Certificate> by lazy { loadOrCreateKeyPair() }

    private val _connectionMode = MutableStateFlow(ConnectionMode.NONE)
    val connectionMode: StateFlow<ConnectionMode> = _connectionMode.asStateFlow()
    private val connectMutex = Mutex()

    @Volatile
    private var lastMode: ConnectionMode = runCatching {
        ConnectionMode.valueOf(adbPrefs.getString("last_mode", ConnectionMode.NONE.name)!!)
    }.getOrDefault(ConnectionMode.NONE)

    @Volatile
    private var lastHost: String = adbPrefs.getString("last_host", "127.0.0.1") ?: "127.0.0.1"

    @Volatile
    private var lastPort: Int = adbPrefs.getInt("last_port", 5555)

    private fun saveSession(mode: ConnectionMode, host: String, port: Int) {
        lastMode = mode
        lastHost = host
        lastPort = port
        adbPrefs.edit()
            .putString("last_mode", mode.name)
            .putString("last_host", host)
            .putInt("last_port", port)
            .apply()
    }

    fun isUserDisconnected(): Boolean = lastMode == ConnectionMode.NONE
    fun hasSavedSession(): Boolean = lastMode != ConnectionMode.NONE

    init {
        runCatching {
            if (Security.getProvider("Conscrypt") == null) {
                Security.insertProviderAt(Conscrypt.newProvider(), 1)
            }
        }
        api = Build.VERSION.SDK_INT
        // libadb defaults to Long.MAX_VALUE: a handshake the device never answers would hang
        // forever while holding the connection lock. 30 s leaves time for the on-device
        // "Allow USB debugging?" prompt on plain TCP 5555.
        setTimeout(30_000L, TimeUnit.MILLISECONDS)
    }

    override fun getPrivateKey(): PrivateKey = keyPair.first
    override fun getCertificate(): Certificate = keyPair.second
    override fun getDeviceName(): String = "Z-Tweaks FA"

    suspend fun pairWireless(host: String = "127.0.0.1", port: Int, pairingCode: String): Boolean =
        pairWirelessDetailed(host, port, pairingCode).first

    suspend fun pairWirelessDetailed(
        host: String = "127.0.0.1",
        port: Int,
        pairingCode: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val candidates = buildList {
            if (host.isNotBlank() && host != "127.0.0.1") add(host)
            addAll(getLocalIpv4Addresses())
            add("127.0.0.1")
        }.distinct()

        var lastError = "Unknown error"
        for (candidate in candidates) {
            try {
                val ok = pair(candidate, port, pairingCode)
                if (ok) {
                    return@withContext true to "Paired via $candidate:$port"
                }
                lastError = "Rejected by $candidate:$port (check 6-digit code)"
            } catch (e: Throwable) {
                lastError = "${e.javaClass.simpleName} on $candidate:$port: ${e.message}"
            }
        }
        false to lastError
    }

    private fun getLocalIpv4Addresses(): List<String> = runCatching {
        NetworkInterface.getNetworkInterfaces().toList()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { it.inetAddresses.toList() }
            .filterIsInstance<Inet4Address>()
            .filter { !it.isLoopbackAddress }
            .mapNotNull { it.hostAddress }
    }.getOrDefault(emptyList())

    suspend fun autoConnectWireless(timeoutMs: Long = 5000L): Boolean =
        withContext(Dispatchers.IO) {
            if (checkConnected() && _connectionMode.value == ConnectionMode.WIRELESS) {
                return@withContext true
            }
            // libadb's connect()/autoConnect() refuse to replace a live session, so drop it first.
            runCatching { disconnect() }
            val ok = runCatching { autoConnect(appContext, timeoutMs) }.getOrDefault(false)
            if (ok) {
                val resolvedHost = runCatching { hostAddress }.getOrNull() ?: lastHost
                saveSession(ConnectionMode.WIRELESS, resolvedHost, lastPort)
                _connectionMode.value = ConnectionMode.WIRELESS
                runCatching { AdbKeepAliveService.start(appContext) }
            }
            ok
        }

    suspend fun connectTcp(host: String = "127.0.0.1", port: Int): Boolean =
        withContext(Dispatchers.IO) {
            if (checkConnected() && lastHost == host && lastPort == port &&
                _connectionMode.value != ConnectionMode.SHIZUKU
            ) {
                return@withContext true
            }
            // libadb's connect() returns false while any session is live, so drop it first.
            runCatching { disconnect() }
            val ok = runCatching { connect(host, port) }.getOrDefault(false)
            if (ok) {
                val mode = if (port == 5555) ConnectionMode.TCP_LOCAL else ConnectionMode.WIRELESS
                saveSession(mode, host, port)
                _connectionMode.value = mode
                runCatching { AdbKeepAliveService.start(appContext) }
            }
            ok
        }

    suspend fun connectUsbDevice(@Suppress("UNUSED_PARAMETER") device: UsbDevice): Boolean =
        withContext(Dispatchers.IO) {
            if (checkConnected() && _connectionMode.value == ConnectionMode.USB_OTG) {
                return@withContext true
            }
            runCatching { disconnect() }
            val ok = runCatching { connect("127.0.0.1", 5555) }.getOrDefault(false)
            if (ok) {
                saveSession(ConnectionMode.USB_OTG, "127.0.0.1", 5555)
                _connectionMode.value = ConnectionMode.USB_OTG
                runCatching { AdbKeepAliveService.start(appContext) }
            }
            ok
        }

    suspend fun disconnectAdb() = withContext(Dispatchers.IO) {
        saveSession(ConnectionMode.NONE, "127.0.0.1", 5555)
        runCatching { disconnect() }
        runCatching { AdbKeepAliveService.stop(appContext) }
        _connectionMode.value = ConnectionMode.NONE
    }

    suspend fun ensureConnected(): Boolean = connectMutex.withLock {
        if (checkConnected()) return@withLock true
        return@withLock when (lastMode) {
            ConnectionMode.ROOT -> connectRoot()
            ConnectionMode.SHIZUKU -> connectShizuku()
            ConnectionMode.WIRELESS -> autoConnectWireless(3500L) || connectTcp(lastHost, lastPort)
            ConnectionMode.TCP_LOCAL, ConnectionMode.USB_OTG -> connectTcp(lastHost, lastPort)
            ConnectionMode.NONE -> false
        }
    }

    fun checkConnected(): Boolean {
        if (_connectionMode.value == ConnectionMode.ROOT && RootBridge.isRootGranted()) {
            return true
        }
        if (_connectionMode.value == ConnectionMode.SHIZUKU && ShizukuBridge.isReady()) {
            return true
        }
        val active = runCatching { isConnected }.getOrDefault(false)
        if (!active && _connectionMode.value != ConnectionMode.NONE) {
            _connectionMode.value = ConnectionMode.NONE
        }
        return active
    }

    fun connectRoot(): Boolean {
        if (!RootBridge.isRootGranted()) return false
        saveSession(ConnectionMode.ROOT, "root", 0)
        _connectionMode.value = ConnectionMode.ROOT
        return true
    }

    fun connectShizuku(): Boolean {
        if (!ShizukuBridge.isBinderAvailable()) return false
        if (!ShizukuBridge.hasPermission()) {
            ShizukuBridge.requestPermission()
            return false
        }
        saveSession(ConnectionMode.SHIZUKU, "shizuku", 0)
        _connectionMode.value = ConnectionMode.SHIZUKU
        return true
    }

    /**
     * Executes a shell command over a non-interactive ADB shell stream and returns stdout + exit code.
     */
    suspend fun execShell(command: String): ShellResult = withContext(Dispatchers.IO) {
        if (_connectionMode.value == ConnectionMode.ROOT) {
            return@withContext RootBridge.execShell(command)
        }
        if (_connectionMode.value == ConnectionMode.SHIZUKU) {
            return@withContext ShizukuBridge.execShell(command)
        }
        if (!ensureConnected()) {
            return@withContext ShellResult(-1, "ADB is not connected")
        }
        var stream: AdbStream? = null
        val collected = StringBuilder()
        try {
            val wrappedCmd = "$command; printf '\\n__EXIT_CODE:%d\\n' \$?"
            stream = openStream("shell:$wrappedCmd")
            readShellOutput(stream) { line ->
                collected.appendLine(line)
                !line.contains(EXIT_MARKER)
            }
            parseShellOutput(collected.toString())
        } catch (e: Exception) {
            if (e.message?.contains("Stream closed", ignoreCase = true) == true) {
                parseShellOutput(collected.toString())
            } else {
                checkConnected()
                ShellResult(-1, "Shell error: ${e.message}")
            }
        } finally {
            runCatching { stream?.close() }
        }
    }

    /**
     * Works around a libadb-android 3.1.1 bug (fixed upstream in 5c080029, unreleased):
     * when the device sends CLSE while output is still queued, AdbStream marks it
     * "pending close" but its read() loop only checks mIsClosed, so the final read
     * after the queue drains waits forever. It always happens over plain TCP (5555 /
     * USB bridge / `_adb._tcp`) and randomly over Wi-Fi TLS. The watchdog closes our
     * side once the peer has closed and nothing is left to read, which wakes the reader.
     */
    private fun startPendingCloseWatchdog(stream: AdbStream): Thread {
        val cls = AdbStream::class.java
        val pendingField = runCatching { cls.getDeclaredField("mPendingClose").apply { isAccessible = true } }.getOrNull()
        val queueField = runCatching { cls.getDeclaredField("mReadQueue").apply { isAccessible = true } }.getOrNull()
        val bufferField = runCatching { cls.getDeclaredField("mReadBuffer").apply { isAccessible = true } }.getOrNull()
        val watchdog = Thread {
            try {
                while (!stream.isClosed) {
                    Thread.sleep(150L)
                    if (pendingField == null || queueField == null || bufferField == null) break
                    val pending = pendingField.getBoolean(stream)
                    val queueEmpty = (queueField.get(stream) as java.util.Queue<*>).isEmpty()
                    val bufferEmpty = !(bufferField.get(stream) as ByteBuffer).hasRemaining()
                    if (pending && queueEmpty && bufferEmpty) {
                        runCatching { stream.close() }
                        break
                    }
                }
            } catch (_: InterruptedException) {
            } catch (_: Throwable) {
            }
        }
        watchdog.isDaemon = true
        watchdog.name = "adb-stream-watchdog"
        watchdog.start()
        return watchdog
    }

    /** Reads shell output line by line until the exit-code marker or end of stream. */
    private fun readShellOutput(stream: AdbStream, onLine: (String) -> Boolean) {
        val watchdog = startPendingCloseWatchdog(stream)
        try {
            val reader = stream.openInputStream().bufferedReader(StandardCharsets.UTF_8)
            while (true) {
                val line = try {
                    reader.readLine()
                } catch (e: IOException) {
                    if (e.message?.contains("Stream closed", ignoreCase = true) == true) null else throw e
                } ?: break
                if (!onLine(line)) break
            }
        } finally {
            watchdog.interrupt()
        }
    }

    private fun parseShellOutput(raw: String): ShellResult {
        val marker = EXIT_MARKER
        val idx = raw.lastIndexOf(marker)
        return if (idx != -1) {
            val stdout = raw.substring(0, idx).trim()
            val code = raw.substring(idx + marker.length)
                .lineSequence()
                .firstOrNull()
                ?.trim()
                ?.toIntOrNull() ?: 0
            ShellResult(code, stdout)
        } else {
            ShellResult(0, raw.trim())
        }
    }

    /**
     * Executes a shell command and streams each output line in real time to [onLine].
     */
    suspend fun execShellStreaming(
        command: String,
        onLine: (String) -> Unit
    ): ShellResult = withContext(Dispatchers.IO) {
        if (_connectionMode.value == ConnectionMode.ROOT) {
            return@withContext RootBridge.execShellStreaming(command, onLine)
        }
        if (_connectionMode.value == ConnectionMode.SHIZUKU) {
            return@withContext ShizukuBridge.execShellStreaming(command, onLine)
        }
        if (!ensureConnected()) {
            return@withContext ShellResult(-1, "ADB is not connected")
        }
        var stream: AdbStream? = null
        val collected = StringBuilder()
        var exitCode = 0
        try {
            val wrappedCmd = "$command; printf '\\n__EXIT_CODE:%d\\n' \$?"
            stream = openStream("shell:$wrappedCmd")

            val marker = EXIT_MARKER
            readShellOutput(stream) { line ->
                val idx = line.indexOf(marker)
                if (idx != -1) {
                    val before = line.substring(0, idx).trim()
                    if (before.isNotEmpty()) {
                        collected.appendLine(before)
                        onLine(before)
                    }
                    exitCode = line.substring(idx + marker.length).trim().toIntOrNull() ?: 0
                    false
                } else {
                    collected.appendLine(line)
                    if (line.isNotBlank()) {
                        onLine(line)
                    }
                    true
                }
            }
            ShellResult(exitCode, collected.toString().trim())
        } catch (e: Exception) {
            if (e.message?.contains("Stream closed", ignoreCase = true) == true) {
                ShellResult(exitCode, collected.toString().trim())
            } else {
                checkConnected()
                ShellResult(-1, "Shell error: ${e.message}")
            }
        } finally {
            runCatching { stream?.close() }
        }
    }

    /**
     * Pushes a local file directly to the device using ADB's native binary 'sync:' protocol.
     * @param posixMode POSIX file mode (e.g., 33261 for 0100755 executable, 33188 for 0100644 regular file)
     */
    suspend fun pushFile(
        localFile: File,
        remotePath: String,
        posixMode: Int = 33261
    ): ShellResult = withContext(Dispatchers.IO) {
        if (_connectionMode.value == ConnectionMode.ROOT) {
            return@withContext RootBridge.pushFile(localFile, remotePath, posixMode)
        }
        if (_connectionMode.value == ConnectionMode.SHIZUKU) {
            return@withContext ShizukuBridge.pushFile(localFile, remotePath, posixMode)
        }
        if (!ensureConnected()) {
            return@withContext ShellResult(-1, "ADB is not connected")
        }
        if (!localFile.exists()) {
            return@withContext ShellResult(-1, "Local file missing: ${localFile.name}")
        }

        try {
            openStream("sync:").use { stream ->
                val out = stream.openOutputStream()
                val input = stream.openInputStream()

                // 1. SEND header: "SEND" + uint32_le(len) + "$remotePath,$posixMode"
                val targetSpec = "$remotePath,$posixMode".toByteArray(StandardCharsets.UTF_8)
                out.write("SEND".toByteArray(StandardCharsets.US_ASCII))
                out.write(intToLittleEndian(targetSpec.size))
                out.write(targetSpec)

                // 2. DATA chunks (max 64KB per ADB sync packet)
                val buffer = ByteArray(65536)
                FileInputStream(localFile).use { fis ->
                    while (true) {
                        val read = fis.read(buffer)
                        if (read <= 0) break
                        out.write("DATA".toByteArray(StandardCharsets.US_ASCII))
                        out.write(intToLittleEndian(read))
                        out.write(buffer, 0, read)
                    }
                }

                // 3. DONE header: "DONE" + uint32_le(mtime_seconds)
                val mtime = (System.currentTimeMillis() / 1000L).toInt()
                out.write("DONE".toByteArray(StandardCharsets.US_ASCII))
                out.write(intToLittleEndian(mtime))
                out.flush()

                // 4. Read 8-byte status reply ("OKAY" or "FAIL" + uint32_le msgLen)
                val statusHeader = ByteArray(8)
                var totalRead = 0
                while (totalRead < 8) {
                    val r = input.read(statusHeader, totalRead, 8 - totalRead)
                    if (r == -1) throw IOException("Unexpected EOF from ADB sync")
                    totalRead += r
                }

                val statusTag = String(statusHeader, 0, 4, StandardCharsets.US_ASCII)
                val msgLen = ByteBuffer.wrap(statusHeader, 4, 4)
                    .order(ByteOrder.LITTLE_ENDIAN)
                    .int

                val message = if (msgLen > 0) {
                    val msgBytes = ByteArray(msgLen)
                    var mRead = 0
                    while (mRead < msgLen) {
                        val r = input.read(msgBytes, mRead, msgLen - mRead)
                        if (r == -1) break
                        mRead += r
                    }
                    String(msgBytes, 0, mRead, StandardCharsets.UTF_8)
                } else {
                    ""
                }

                if (statusTag == "OKAY") {
                    ShellResult(0, "Pushed ${localFile.name} -> $remotePath")
                } else {
                    ShellResult(-1, "Sync failed ($statusTag): $message")
                }
            }
        } catch (e: Exception) {
            ShellResult(-1, "Push error for ${localFile.name}: ${e.message}")
        }
    }

    private fun intToLittleEndian(value: Int): ByteArray =
        ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array()

    private fun loadOrCreateKeyPair(): Pair<PrivateKey, Certificate> {
        if (keyFile.exists() && certFile.exists()) {
            val loaded = runCatching {
                val kf = KeyFactory.getInstance("RSA")
                val priv = kf.generatePrivate(PKCS8EncodedKeySpec(keyFile.readBytes()))
                val cf = CertificateFactory.getInstance("X.509")
                val cert = cf.generateCertificate(ByteArrayInputStream(certFile.readBytes()))
                priv to cert
            }.getOrNull()
            if (loaded != null) return loaded
        }

        val kpg = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
        val kp = kpg.generateKeyPair()

        val info = X509CertInfo().apply {
            val now = Date()
            val expiry = Date(now.time + 10L * 365 * 24 * 60 * 60 * 1000)
            val owner = X500Name("CN=ZTweaks")
            set(X509CertInfo.VALIDITY, CertificateValidity(now, expiry))
            set(X509CertInfo.SERIAL_NUMBER, CertificateSerialNumber(BigInteger(64, SecureRandom())))
            set(X509CertInfo.SUBJECT, CertificateSubjectName(owner))
            set(X509CertInfo.ISSUER, CertificateIssuerName(owner))
            set(X509CertInfo.KEY, CertificateX509Key(kp.public))
            set(X509CertInfo.VERSION, CertificateVersion(CertificateVersion.V3))
            set(
                X509CertInfo.ALGORITHM_ID,
                CertificateAlgorithmId(AlgorithmId(AlgorithmId.sha256WithRSAEncryption_oid))
            )
        }

        val cert = X509CertImpl(info).apply {
            sign(kp.private, "SHA256withRSA")
        }

        runCatching {
            keyFile.writeBytes(kp.private.encoded)
            certFile.writeBytes(cert.encoded)
        }
        return kp.private to cert
    }

    companion object {
        private const val EXIT_MARKER = "__EXIT_CODE:"

        @Volatile
        private var instance: AdbClientManager? = null

        fun getInstance(context: Context): AdbClientManager =
            instance ?: synchronized(this) {
                instance ?: AdbClientManager(context).also { instance = it }
            }
    }
}
