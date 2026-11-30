package world.xsupreme.pov.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import kotlin.math.min

class LocalStorage(private val context: Context) {

    private val prefs = context.getSharedPreferences("pov_prefs", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    companion object {
        private const val KEY_PROFILE = "pov_user_profile"
        private const val KEY_MESSAGES = "pov_cached_messages"
        private const val KEY_MESSAGES_SEEDED = "pov_messages_seeded"
        private const val KEY_BLOCKED = "pov_blocked_senders"
        private const val KEY_SETTINGS = "pov_user_settings"
    }

    fun saveProfile(profile: UserProfile) {
        prefs.edit { putString(KEY_PROFILE, json.encodeToString(profile)) }
    }

    fun getProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return runCatching { json.decodeFromString<UserProfile>(raw) }.getOrNull()
    }

    fun clearAll() {
        context.filesDir.listFiles { _, name -> name.startsWith("pov_avatar_") }?.forEach { it.delete() }
        prefs.edit { clear() }
    }

    fun saveMessages(messages: List<PovMessage>) {
        prefs.edit {
            putString(KEY_MESSAGES, json.encodeToString(messages))
            putBoolean(KEY_MESSAGES_SEEDED, true)
        }
    }

    fun getMessages(): List<PovMessage> {
        val raw = prefs.getString(KEY_MESSAGES, null)
        if (raw != null) {
            return runCatching { json.decodeFromString<List<PovMessage>>(raw) }.getOrDefault(emptyList())
        }
        if (prefs.getBoolean(KEY_MESSAGES_SEEDED, false)) {
            return emptyList()
        }
        val now = System.currentTimeMillis()
        val initial = listOf(
            PovMessage(
                id = "msg_sample_1",
                content = "Tere sath sab thik hai na?",
                promptText = "send me anonymous messages",
                createdAt = toIsoString(now - 15 * 60_000L),
                isRead = false,
                senderIpHash = "sample_hash_1"
            ),
            PovMessage(
                id = "msg_sample_2",
                content = "i secretly admire your style so much 😭",
                promptText = "what do you really think of me?",
                createdAt = toIsoString(now - 60 * 60_000L),
                isRead = false,
                senderIpHash = "sample_hash_2"
            ),
            PovMessage(
                id = "msg_sample_3",
                content = "drop your lockscreen wallpaper 👀",
                promptText = "confess something to me",
                createdAt = toIsoString(now - 3 * 60 * 60_000L),
                isRead = true,
                senderIpHash = "sample_hash_3"
            )
        )
        saveMessages(initial)
        return initial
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

    suspend fun saveCroppedAvatar(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val original = stream.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
            val side = min(original.width, original.height)
            val x = (original.width - side) / 2
            val y = (original.height - side) / 2
            val cropped = Bitmap.createBitmap(original, x, y, side, side)
            val scaled = Bitmap.createScaledBitmap(cropped, 512, 512, true)
            if (cropped != original) cropped.recycle()
            if (scaled != cropped) original.recycle()

            context.filesDir.listFiles { _, name -> name.startsWith("pov_avatar_") }?.forEach { it.delete() }
            val outFile = File(context.filesDir, "pov_avatar_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, fos)
            }
            scaled.recycle()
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
