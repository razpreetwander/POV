package world.xsupreme.pov.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class InboxPollWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val storage = LocalStorage(applicationContext)
        val profile = storage.getProfile() ?: return Result.success()
        if (profile.username.isBlank() && profile.supabaseUserId.isBlank()) return Result.success()

        val supabase = SupabaseClient()
        if (!supabase.isConfigured()) return Result.success()

        if (profile.supabaseAccessToken.isNotBlank()) {
            supabase.setAuthToken(profile.supabaseAccessToken)
        }
        if (profile.supabaseRefreshToken.isNotBlank()) {
            val refreshed = supabase.refreshSession(profile.supabaseRefreshToken)
            if (refreshed != null) {
                storage.saveProfile(
                    profile.copy(
                        supabaseUserId = refreshed.userId,
                        supabaseAccessToken = refreshed.accessToken,
                        supabaseRefreshToken = refreshed.refreshToken
                    )
                )
            }
        }

        val remote = supabase.fetchMessages(profile.username, profile.supabaseUserId)
        if (remote.isNotEmpty()) {
            val storedLocal = storage.getMessages()
            val localById = storedLocal.associateBy { it.id }
            val newRemoteCount = remote.count { it.id !in localById }
            val remoteMerged = remote.map { msg ->
                val existing = localById[msg.id]
                if (existing != null) {
                    msg.copy(
                        isRead = existing.isRead || msg.isRead,
                        replyText = existing.replyText ?: msg.replyText
                    )
                } else msg
            }
            val remoteIds = remoteMerged.map { it.id }.toSet()
            val localOnly = storedLocal.filterNot { it.id in remoteIds }
            val merged = (remoteMerged + localOnly).sortedByDescending { it.createdAt }
            storage.saveMessages(merged)
            supabase.deleteDeliveredMessages(remote.map { it.id })

            if (newRemoteCount > 0 && storage.getSettings().newMessageAlerts) {
                NotificationHelper.showNewMessageNotification(applicationContext)
            }
        }

        return Result.success()
    }

    companion object {
        private const val WORK_POLL = "pov_background_inbox_poll"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val req = PeriodicWorkRequestBuilder<InboxPollWorker>(15L, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(WORK_POLL, ExistingPeriodicWorkPolicy.KEEP, req)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_POLL)
        }
    }
}
