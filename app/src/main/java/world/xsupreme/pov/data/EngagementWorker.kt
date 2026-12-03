package world.xsupreme.pov.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import world.xsupreme.pov.model.PovMessage
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit

class EngagementWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val storage = LocalStorage(applicationContext)
        val profile = storage.getProfile() ?: return Result.success()
        if (profile.username.isBlank()) return Result.success()

        val prefs = applicationContext.getSharedPreferences("pov_engagement", Context.MODE_PRIVATE)
        val isInitial = inputData.getBoolean(KEY_IS_INITIAL, false)
        val now = System.currentTimeMillis()
        val lastAutoTs = prefs.getLong(KEY_LAST_AUTO_TS, 0L)

        // Enforce 1–2 per hour cap (at least 28 min gap for periodic runs)
        if (!isInitial && now - lastAutoTs < 28 * 60_000L) {
            return Result.success()
        }

        val existingMessages = storage.getMessages()
        val oneHourAgo = now - 60 * 60_000L
        val realRecentCount = existingMessages.count { msg ->
            !msg.id.startsWith("auto_") && parseIsoMillis(msg.createdAt) >= oneHourAgo
        }

        // Smart suppression: if >1 real friend message arrived in the last hour, skip auto message
        if (realRecentCount > 1) {
            return Result.success()
        }

        val usedContents = existingMessages.map { it.content }.toSet()
        val candidates = EngagementMessages.Pool.filterNot { it in usedContents }
        val chosen = (if (candidates.isNotEmpty()) candidates else EngagementMessages.Pool).random()

        val autoMsg = PovMessage(
            id = "auto_${UUID.randomUUID()}",
            recipientId = profile.username,
            promptText = profile.customPrompt,
            content = chosen,
            createdAt = toIsoString(),
            isRead = false,
            senderIpHash = "anon_${now % 100000}"
        )

        storage.saveMessages(listOf(autoMsg) + existingMessages)
        prefs.edit().putLong(KEY_LAST_AUTO_TS, now).apply()

        val settings = storage.getSettings()
        if (settings.newMessageAlerts) {
            NotificationHelper.showNewMessageNotification(applicationContext)
        }

        return Result.success()
    }

    private fun parseIsoMillis(iso: String): Long {
        if (iso.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (p in patterns) {
            runCatching {
                val fmt = SimpleDateFormat(p, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = fmt.parse(iso)?.time
                if (parsed != null) return parsed
            }
        }
        return 0L
    }

    companion object {
        private const val KEY_IS_INITIAL = "is_initial"
        private const val KEY_LAST_AUTO_TS = "last_auto_ts"
        private const val WORK_INITIAL = "pov_initial_engagement"
        private const val WORK_HOURLY = "pov_hourly_engagement"

        fun scheduleAfterCreateOrShare(context: Context) {
            val wm = WorkManager.getInstance(context.applicationContext)
            // First message 2.5 minutes after link creation or story share
            val initialReq = OneTimeWorkRequestBuilder<EngagementWorker>()
                .setInitialDelay(150L, TimeUnit.SECONDS)
                .setInputData(workDataOf(KEY_IS_INITIAL to true))
                .build()
            wm.enqueueUniqueWork(WORK_INITIAL, ExistingWorkPolicy.REPLACE, initialReq)

            // Ongoing 1–2 per hour follow-ups (every 40 minutes)
            val periodicReq = PeriodicWorkRequestBuilder<EngagementWorker>(40L, TimeUnit.MINUTES)
                .setInitialDelay(40L, TimeUnit.MINUTES)
                .build()
            wm.enqueueUniquePeriodicWork(WORK_HOURLY, ExistingPeriodicWorkPolicy.KEEP, periodicReq)
        }

        fun cancelAll(context: Context) {
            val wm = WorkManager.getInstance(context.applicationContext)
            wm.cancelUniqueWork(WORK_INITIAL)
            wm.cancelUniqueWork(WORK_HOURLY)
        }
    }
}
