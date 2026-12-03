package world.xsupreme.pov.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class DailyNudgeWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val storage = LocalStorage(applicationContext)
        val profile = storage.getProfile() ?: return Result.success()
        if (profile.username.isBlank()) return Result.success()
        if (!storage.getSettings().newMessageAlerts) return Result.success()

        val prefs = applicationContext.getSharedPreferences("pov_daily_nudges", Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val savedDay = prefs.getString(KEY_DAY, "")
        var countToday = if (savedDay == today) prefs.getInt(KEY_COUNT, 0) else 0

        // Target 5-7 notifications per day
        if (countToday >= 7) return Result.success()

        val lastIdx = prefs.getInt(KEY_LAST_IDX, -1)
        val nextIdx = (lastIdx + 1) % Nudges.size
        val (title, body) = Nudges[nextIdx]

        NotificationHelper.showCustomNotification(applicationContext, title, body)

        prefs.edit()
            .putString(KEY_DAY, today)
            .putInt(KEY_COUNT, countToday + 1)
            .putInt(KEY_LAST_IDX, nextIdx)
            .apply()

        return Result.success()
    }

    companion object {
        private const val WORK_NUDGE = "pov_daily_nudge_worker"
        private const val KEY_DAY = "nudge_day"
        private const val KEY_COUNT = "nudge_count"
        private const val KEY_LAST_IDX = "nudge_last_idx"

        private val Nudges = listOf(
            "Log tumhare baare me kya sochte hain? 👀" to "Link share karo, sach pata chalega.",
            "Aaj sab apna link share kar rahe hain 🔥" to "Tum kab karoge?",
            "Tumhara link abhi tak share nahi hua" to "Ek tap me story pe daalo, messages aane do.",
            "Inbox khaali hai... bahut khaali 😭" to "Link share karo, thoda drama laao.",
            "Tumhare friends ko already messages mil rahe hain" to "Tumhari baari kab?",
            "Dekhte hain tumhe kitne anonymous messages milte hain 😏" to "Link share karo, challenge accepted?",
            "Kal tumne link share kiya tha, aaj bhi karo 🔥" to "Streak mat todo.",
            "Kisi ke dil me tumhare liye kuch hai... shayad 💭" to "Share karo, kya pata aaj kuch mil jaye.",
            "Shaam ka time = best time 🌆" to "Abhi link share karo, sabse zyada replies isi time aate hain.",
            "Hey, bhool gaye kya? 👋" to "Tumhara POV link wait kar raha hai, bas ek share door."
        )

        fun schedule(context: Context) {
            val req = PeriodicWorkRequestBuilder<DailyNudgeWorker>(3L, TimeUnit.HOURS)
                .setInitialDelay(2L, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(WORK_NUDGE, ExistingPeriodicWorkPolicy.KEEP, req)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NUDGE)
        }
    }
}
