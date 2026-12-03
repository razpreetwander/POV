package world.xsupreme.pov.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import world.xsupreme.pov.model.AppSettings
import world.xsupreme.pov.model.PovMessage
import world.xsupreme.pov.model.UserProfile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max

class LocalStorage(private val context: Context) {

    private val prefs = context.getSharedPreferences("pov_prefs", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    companion object {
        private const val KEY_PROFILE = "pov_user_profile"
        private const val KEY_MESSAGES = "pov_cached_messages"
        private const val KEY_BLOCKED = "pov_blocked_senders"
        private const val KEY_SETTINGS = "pov_user_settings"
    }

    fun saveProfile(profile: UserProfile) {
        val encoded = json.encodeToString(profile)
        prefs.edit {
            putString(KEY_PROFILE, encoded)
            val clean = profile.username.lowercase().trim()
            if (clean.isNotBlank()) {
                putString("pov_acct_$clean", encoded)
            }
        }
    }

    fun getProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return runCatching { json.decodeFromString<UserProfile>(raw) }.getOrNull()
    }

    fun getAccountBackup(username: String): UserProfile? {
        val clean = username.lowercase().trim()
        val raw = prefs.getString("pov_acct_$clean", null) ?: return null
        return runCatching { json.decodeFromString<UserProfile>(raw) }.getOrNull()
    }

    fun savePinHash(username: String, pinHash: String) {
        val clean = username.lowercase().trim()
        if (clean.isNotBlank() && pinHash.isNotBlank()) {
            prefs.edit { putString("pov_pin_$clean", pinHash) }
        }
    }

    fun getPinHash(username: String): String? {
        val clean = username.lowercase().trim()
        return prefs.getString("pov_pin_$clean", null)
    }

    fun clearSessionOnly() {
        prefs.edit {
            remove(KEY_PROFILE)
            remove(KEY_MESSAGES)
        }
    }

    fun clearAll() {
        context.filesDir.listFiles { _, name -> name.startsWith("pov_avatar_") }?.forEach { it.delete() }
        prefs.edit { clear() }
    }

    fun saveMessages(messages: List<PovMessage>) {
        prefs.edit {
            putString(KEY_MESSAGES, json.encodeToString(messages))
        }
    }

    fun getMessages(): List<PovMessage> {
        val raw = prefs.getString(KEY_MESSAGES, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<PovMessage>>(raw) }.getOrDefault(emptyList())
    }

    fun saveBlockedSenders(hashes: List<String>) {
        prefs.edit { putString(KEY_BLOCKED, json.encodeToString(hashes)) }
    }

    fun getBlockedSenders(): List<String> {
        val raw = prefs.getString(KEY_BLOCKED, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit { putString(KEY_SETTINGS, json.encodeToString(settings)) }
    }

    fun getSettings(): AppSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return AppSettings()
        return runCatching { json.decodeFromString<AppSettings>(raw) }.getOrDefault(AppSettings())
    }

    suspend fun loadBitmapForCrop(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            val maxDim = max(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 1600) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@withContext null

            // Respect EXIF rotation so portrait photos are upright
            val rotation = context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            if (rotation != 0f) {
                val matrix = Matrix().apply { postRotate(rotation) }
                val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                if (rotated != decoded) decoded.recycle()
                rotated
            } else {
                decoded
            }
        }.getOrNull()
    }

    suspend fun saveCroppedAvatarBitmap(cropped: Bitmap): String? = withContext(Dispatchers.IO) {
        runCatching {
            val scaled = Bitmap.createScaledBitmap(cropped, 512, 512, true)
            context.filesDir.listFiles { _, name -> name.startsWith("pov_avatar_") }?.forEach { it.delete() }
            val outFile = File(context.filesDir, "pov_avatar_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }
            if (scaled != cropped) scaled.recycle()
            outFile.absolutePath
        }.getOrNull()
    }
}

fun toIsoString(millis: Long = System.currentTimeMillis()): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(millis))
}

fun formatTimeAgo(isoString: String?): String {
    if (isoString.isNullOrBlank()) return "just now"
    val parsedMillis = runCatching {
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        formats.firstNotNullOfOrNull { pattern ->
            runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(isoString)?.time
            }.getOrNull()
        }
    }.getOrNull() ?: return "just now"

    val diffSec = ((System.currentTimeMillis() - parsedMillis) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60 -> "just now"
        diffSec < 3600 -> "${diffSec / 60}m ago"
        diffSec < 86400 -> "${diffSec / 3600}h ago"
        else -> "${diffSec / 86400}d ago"
    }
}
