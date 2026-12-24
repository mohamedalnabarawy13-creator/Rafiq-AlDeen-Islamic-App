package com.example.audio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.remote.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * Manages local offline storage quota, Wi-Fi-only checks, duplicate prevention,
 * resumable downloads (via HTTP Range when supported), and offline content packs.
 */
class DownloadAndStorageManager(private val context: Context) {
    val packsDir: File get() = File(context.filesDir, "offline_packs").apply { mkdirs() }
    val recitationsDir: File get() = File(context.filesDir, "recitations").apply { mkdirs() }

    fun isOnWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun calculateUsedBytes(): Long {
        val recBytes = recitationsDir.listFiles()?.sumOf { it.length() } ?: 0L
        val packBytes = packsDir.listFiles()?.sumOf { it.length() } ?: 0L
        return recBytes + packBytes
    }

    fun calculateRecitationsBytes(): Long =
        recitationsDir.listFiles()?.sumOf { it.length() } ?: 0L

    fun calculatePacksBytes(): Long =
        packsDir.listFiles()?.sumOf { it.length() } ?: 0L

    fun canStoreBytes(extraBytes: Long, limitMb: Int): Boolean {
        val limitBytes = limitMb.toLong() * 1024L * 1024L
        return calculateUsedBytes() + extraBytes <= limitBytes
    }

    /**
     * Resumable HTTP downloader supporting duplicate prevention and Wi-Fi-only gating.
     */
    suspend fun downloadFileResumable(
        url: String,
        targetDir: File,
        fileName: String,
        wifiOnly: Boolean,
        limitMb: Int
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val outFile = File(targetDir, fileName)
            if (outFile.exists() && outFile.length() > 0L) {
                return@runCatching outFile // Prevent duplicate downloads
            }
            if (wifiOnly && !isOnWifi()) {
                error("تم تفعيل التنزيل عبر Wi-Fi فقط. اتصل بشبكة Wi-Fi أو عدّل الخيار من إعدادات التخزين.")
            }
            if (!canStoreBytes(2 * 1024 * 1024L, limitMb)) {
                error("وصلت إلى الحد الأقصى للمساحة المحددة ($limitMb ميجابايت). ارفع الحد أو احذف بعض الملفات.")
            }

            val partFile = File(targetDir, "$fileName.part")
            val existingLength = if (partFile.exists()) partFile.length() else 0L
            val reqBuilder = Request.Builder().url(url)
            if (existingLength > 0L) {
                reqBuilder.addHeader("Range", "bytes=$existingLength-")
            }

            NetworkClient.okHttpClient.newCall(reqBuilder.build()).execute().use { response ->
                if (!response.isSuccessful && response.code != 206) {
                    error("فشل التنزيل من الخادم (HTTP ${response.code})")
                }
                val body = response.body ?: error("الملف الصوتي فارغ")
                val append = response.code == 206 && existingLength > 0L
                FileOutputStream(partFile, append).use { fos ->
                    body.byteStream().use { input ->
                        input.copyTo(fos)
                    }
                }
            }

            if (!canStoreBytes(0L, limitMb)) {
                partFile.delete()
                error("تجاوز الملف المساحة المتاحة المحددة ($limitMb ميجابايت).")
            }
            if (outFile.exists()) outFile.delete()
            if (!partFile.renameTo(outFile)) {
                partFile.copyTo(outFile, overwrite = true)
                partFile.delete()
            }
            outFile
        }
    }

    suspend fun saveTextPack(packFileName: String, content: String, limitMb: Int): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes = content.toByteArray(Charsets.UTF_8)
                if (!canStoreBytes(bytes.size.toLong(), limitMb)) {
                    error("لا توجد مساحة كافية ضمن الحد المحدد ($limitMb ميجابايت).")
                }
                val out = File(packsDir, packFileName)
                out.writeBytes(bytes)
                out
            }
        }

    fun deletePackFile(path: String) {
        runCatching { File(path).delete() }
    }

    fun clearAllRecitations() {
        recitationsDir.listFiles()?.forEach { it.delete() }
    }

    fun clearAllPacks() {
        packsDir.listFiles()?.forEach { it.delete() }
    }
}
