package world.xsupreme.pov.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import world.xsupreme.pov.MainActivity
import world.xsupreme.pov.R

object NotificationHelper {

    private const val CHANNEL_ID = "pov_live_messages_v2"
    private const val CHANNEL_NAME = "New POV Messages"

    private val NotificationPrompts = listOf(
        "POV • You have a new question" to "Tap to open! 📩",
        "Someone just asked you something 👀" to "Tap to see what they wrote!",
        "New anonymous message 💌" to "Don't leave them on read — reply now!",
        "You got a new POV!" to "Tap to open & reply on your story 🔥"
    )

    private fun getSoundUri(context: Context): Uri {
        return Uri.parse("android.resource://${context.packageName}/${R.raw.faah_notify}")
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val audioAttrs = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Live alerts when someone sends you an anonymous POV message"
                    enableVibration(true)
                    setSound(getSoundUri(context), audioAttrs)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun showNewMessageNotification(context: Context, customBody: String? = null) {
        val (title, defaultBody) = NotificationPrompts.random()
        showCustomNotification(context, title, customBody ?: defaultBody)
    }

    fun showCustomNotification(context: Context, title: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "inbox")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setSound(getSoundUri(context))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify((System.currentTimeMillis() % 100_000).toInt(), notification)
        }
    }
}
