package com.antigravity.montagnedellafollia.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import com.antigravity.montagnedellafollia.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class UpdateCheckResult(
    val hasUpdate: Boolean,
    val currentVersion: String,
    val latestVersion: String,
    val downloadUrl: String?,
    val notes: String?,
    val error: String? = null
)

object AppUpdater {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private fun parseVersionTuple(v: String): List<Int> {
        return v.trim().removePrefix("v").split(".")
            .mapNotNull { it.filter { ch -> ch.isDigit() }.toIntOrNull() }
    }

    private fun isNewer(latest: String, current: String): Boolean {
        val l = parseVersionTuple(latest)
        val c = parseVersionTuple(current)
        val maxLen = maxOf(l.size, c.size)
        for (i in 0 until maxLen) {
            val lv = l.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (lv > cv) return true
            if (lv < cv) return false
        }
        return false
    }

    fun checkLatestRelease(
        repo: String = BuildConfig.UPDATE_REPO,
        token: String = BuildConfig.UPDATE_TOKEN,
        includeBeta: Boolean = false
    ): UpdateCheckResult {
        val cleanRepo = repo.trim().removePrefix("https://github.com/").trim('/')
        val cleanToken = token.trim()
        val current = BuildConfig.VERSION_NAME
        if (!cleanRepo.contains("/")) {
            return UpdateCheckResult(false, current, current, null, null, "Repository non valido (es. utente/repo)")
        }
        return try {
            val endpoint = if (includeBeta) {
                "https://api.github.com/repos/$cleanRepo/releases?per_page=10"
            } else {
                "https://api.github.com/repos/$cleanRepo/releases/latest"
            }
            val reqBuilder = Request.Builder()
                .url(endpoint)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "MontagneDellaFolliaAndroid")
            if (cleanToken.isNotEmpty()) {
                reqBuilder.header("Authorization", "Bearer $cleanToken")
            }
            http.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val hint = if (resp.code == 404 && cleanToken.isEmpty()) " (se il repo è privato inserisci il token)" else ""
                    return UpdateCheckResult(false, current, current, null, null, "Nessuna release trovata (HTTP ${resp.code})$hint")
                }
                val bodyStr = resp.body?.string() ?: "{}"
                val obj: JSONObject = if (includeBeta) {
                    val arr = JSONArray(bodyStr)
                    var found: JSONObject? = null
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        if (!item.optBoolean("draft", false)) {
                            found = item
                            break
                        }
                    }
                    found ?: return UpdateCheckResult(false, current, current, null, null, "Nessuna release disponibile")
                } else {
                    JSONObject(bodyStr)
                }
                val tag = obj.optString("tag_name", "1.0")
                val notes = if (obj.isNull("body")) "" else obj.optString("body", "")
                val assets = obj.optJSONArray("assets")
                var apkUrl: String? = null
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.getJSONObject(i)
                        val name = a.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = if (cleanToken.isNotEmpty()) {
                                a.optString("url").ifEmpty { a.optString("browser_download_url") }
                            } else {
                                a.optString("browser_download_url")
                            }
                            break
                        }
                    }
                }
                val hasUpdate = !apkUrl.isNullOrEmpty() && isNewer(tag, current)
                UpdateCheckResult(hasUpdate, current, tag.removePrefix("v"), apkUrl, notes)
            }
        } catch (e: Exception) {
            UpdateCheckResult(false, current, current, null, null, e.message ?: "Errore di rete")
        }
    }

    fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        token: String = BuildConfig.UPDATE_TOKEN,
        onProgress: (Int) -> Unit
    ): Result<Unit> {
        return try {
            val cleanToken = token.trim()
            val reqBuilder = Request.Builder()
                .url(apkUrl)
                .header("User-Agent", "MontagneDellaFolliaAndroid")
            if (cleanToken.isNotEmpty()) {
                reqBuilder.header("Authorization", "Bearer $cleanToken")
                reqBuilder.header("Accept", "application/octet-stream")
            }
            http.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) return Result.failure(Exception("Download fallito (HTTP ${resp.code})"))
                val body = resp.body ?: return Result.failure(Exception("Risposta vuota"))
                val total = body.contentLength()
                val outFile = File(context.cacheDir, "update.apk")
                outFile.outputStream().use { fos ->
                    val buf = ByteArray(16 * 1024)
                    var readTotal = 0L
                    val input = body.byteStream()
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        fos.write(buf, 0, n)
                        readTotal += n
                        if (total > 0) {
                            onProgress(((readTotal * 100) / total).toInt().coerceIn(0, 100))
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
                    val permIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    Handler(Looper.getMainLooper()).post { context.startActivity(permIntent) }
                    return Result.failure(Exception("Consenti 'Installa app sconosciute' nelle Impostazioni appena aperte, poi ripremi Aggiorna."))
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                Handler(Looper.getMainLooper()).post { context.startActivity(intent) }
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
