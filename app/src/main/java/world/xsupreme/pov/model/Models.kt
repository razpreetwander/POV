package world.xsupreme.pov.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileChecklist(
    val photoAdded: Boolean = false,
    val linkShared: Boolean = false,
    val replied: Boolean = false,
    val instaBioAdded: Boolean = false,
    val confessionShared: Boolean = false
) {
    val strengthPercent: Int
        get() {
            var score = 10 // Base account score matching HTML demo baseline
            if (photoAdded) score += 10
            if (linkShared) score += 30
            if (replied) score += 20
            if (instaBioAdded) score += 10
            if (confessionShared) score += 20
            return score.coerceIn(10, 100)
        }
}

@Serializable
data class UserProfile(
    val id: String = "",
    val username: String = "",
    val avatarColorIndex: Int = 0,
    val avatarImagePath: String? = null,
    val avatarEmoji: String? = null,
    val themeIndex: Int = 0,
    val customPrompt: String = "send me anonymous messages",
    val checklist: ProfileChecklist = ProfileChecklist(),
    val isPro: Boolean = false
)

@Serializable
data class PovMessage(
    val id: String,
    @SerialName("recipient_id") val recipientId: String = "",
    @SerialName("prompt_text") val promptText: String = "send me anonymous messages",
    val content: String,
    @SerialName("reply_text") val replyText: String? = null,
    @SerialName("sender_ip_hash") val senderIpHash: String = "",
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("is_reported") val isReported: Boolean = false,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class AppSettings(
    val newMessageAlerts: Boolean = true,
    val productUpdates: Boolean = false,
    val filterOffensiveWords: Boolean = true
)

enum class MainTab {
    PLAY, INBOX
}

enum class ShareTarget(val label: String, val badge: String) {
    INSTAGRAM("Instagram", "IG"),
    SNAPCHAT("Snapchat", "SC"),
    WHATSAPP("WhatsApp", "WA")
}

sealed interface AppScreen {
    data object Splash : AppScreen
    data object HandleOnboarding : AppScreen
    data class PhotoOnboarding(val fromProfile: Boolean = false) : AppScreen
    data object Main : AppScreen
    data object Profile : AppScreen
    data object Settings : AppScreen
}

val PromptSuggestions = listOf(
    "send me anonymous messages",
    "tell me something honest",
    "what do you really think of me?",
    "ask me anything",
    "confess something to me",
    "roast me brutally"
)

val SampleDemoMessages = listOf(
    "Tere sath sab thik hai na?",
    "Tumhari smile bahut achi hai, ye bolna tha.",
    "Next video kab aa rahi hai?",
    "i secretly admire your style so much",
    "drop your lockscreen wallpaper"
)

val AvatarMascotEmojis = listOf("🐵", "🐱", "🐼", "🦊", "🦄", "👻", "⚡")
