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
            var score = 10
            if (photoAdded) score += 10
            if (linkShared) score += 30
            if (replied) score += 20
            if (instaBioAdded) score += 10
            if (confessionShared) score += 20
            return score.coerceIn(10, 100)
        }
}

@Serializable
data class BioDetails(
    val birthday: String = "",
    val school: String = "",
    val passions: String = "",
    val personalLife: String = "",
    val redFlags: String = "",
    val greenFlags: String = "",
    val loveLanguage: String = "",
    val starSign: String = "",
    val socialLink: String = ""
) {
    val filledCount: Int
        get() = listOf(
            birthday, school, passions, personalLife,
            redFlags, greenFlags, loveLanguage, starSign, socialLink
        ).count { it.isNotBlank() }
}

@Serializable
data class UserProfile(
    val id: String = "",
    val username: String = "",
    val avatarColorIndex: Int = 0,
    val avatarImagePath: String? = null,
    val themeIndex: Int = 0,
    val customPrompt: String = "send me anonymous messages",
    val checklist: ProfileChecklist = ProfileChecklist(),
    val bioDetails: BioDetails = BioDetails(),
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

enum class ProfileCategoryKey(
    val title: String,
    val promptHint: String,
    val accentHex: Long,
    val suggestions: List<String>
) {
    PASSIONS("passions", "e.g. music, gaming, photography", 0xFFE09F00, listOf("Music", "Gaming", "Photography", "Travel", "Coding", "Gym")),
    PERSONAL_LIFE("personal life", "e.g. night owl, single, dog lover", 0xFFF97316, listOf("Night owl", "Coffee addict", "Introvert", "Extrovert", "Foodie")),
    TV_MOVIES("tv & movies", "e.g. Spider-Man, Stranger Things", 0xFFEF4444, listOf("Spider-Man", "Anime", "Sci-Fi", "Comedy", "Thriller")),
    RED_FLAGS("red flags", "e.g. overthinking, late replies", 0xFFB91C1C, listOf("Overthinking", "Late replies", "Sarcastic", "Stubborn", "Bad texter")),
    GREEN_FLAGS("green flags", "e.g. loyal, good listener", 0xFF16A34A, listOf("Loyal", "Good listener", "Honest", "Funny", "Supportive")),
    FAVORITE_SPOTS("favorite spots", "e.g. late night drives, cafe", 0xFF0D9488, listOf("Late night drives", "Coffee shop", "Rooftop", "Beach", "Gym")),
    LOVE_LANGUAGE("love language", "e.g. quality time, words", 0xFFEC4899, listOf("Quality time", "Words of affirmation", "Physical touch", "Acts of service", "Gifts")),
    LINKS("links", "e.g. ig: @username, snap: @user", 0xFF2563EB, listOf("Instagram", "Snapchat", "YouTube", "Spotify"))
}

sealed interface AppScreen {
    data object Splash : AppScreen
    data object HandleOnboarding : AppScreen
    data class PhotoOnboarding(val fromProfile: Boolean = false) : AppScreen
    data object Main : AppScreen
    data object Profile : AppScreen
    data object Activity : AppScreen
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
