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
    // 1. Basics
    val displayName: String = "",
    val birthday: String = "",
    val gender: String = "",
    val city: String = "",
    val bio: String = "",
    // 2. Passions
    val passions: List<String> = emptyList(),
    // 3. Personal life
    val relationshipStatus: String = "",
    val hometown: String = "",
    val languages: String = "",
    val pets: String = "",
    val aboutLife: String = "",
    // 4. TV & Movies
    val favShows: List<String> = emptyList(),
    val favMovies: List<String> = emptyList(),
    // 5-8. Flags, Spots, Standards
    val redFlags: List<String> = emptyList(),
    val greenFlags: List<String> = emptyList(),
    val favoriteSpots: List<String> = emptyList(),
    val standards: List<String> = emptyList(),
    // 9. Love Language
    val loveLanguage: String = "",
    val loveNote: String = "",
    // 10. Star Signs
    val sunSign: String = "",
    val moonSign: String = "",
    val risingSign: String = "",
    // 11. Links
    val instagram: String = "",
    val snapchat: String = "",
    val xHandle: String = "",
    val youtube: String = "",
    val tiktok: String = "",
    val website: String = "",
    // 12. School History
    val schools: List<String> = emptyList()
) {
    val filledSectionsCount: Int
        get() = listOf(
            displayName.isNotBlank() || birthday.isNotBlank() || gender.isNotBlank() || city.isNotBlank() || bio.isNotBlank(),
            passions.isNotEmpty(),
            relationshipStatus.isNotBlank() || hometown.isNotBlank() || languages.isNotBlank() || pets.isNotBlank() || aboutLife.isNotBlank(),
            favShows.isNotEmpty() || favMovies.isNotEmpty(),
            redFlags.isNotEmpty(),
            greenFlags.isNotEmpty(),
            favoriteSpots.isNotEmpty(),
            standards.isNotEmpty(),
            loveLanguage.isNotBlank() || loveNote.isNotBlank(),
            sunSign.isNotBlank() || moonSign.isNotBlank() || risingSign.isNotBlank(),
            instagram.isNotBlank() || snapchat.isNotBlank() || xHandle.isNotBlank() || youtube.isNotBlank() || tiktok.isNotBlank() || website.isNotBlank(),
            schools.isNotEmpty()
        ).count { it }
}

@Serializable
data class UserProfile(
    val id: String = "",
    val supabaseUserId: String = "",
    val supabaseAccessToken: String = "",
    val supabaseRefreshToken: String = "",
    val username: String = "",
    val pinHash: String = "",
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
    @SerialName("body") val content: String = "",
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

fun sunSignFromBirthday(raw: String): String? {
    val parts = raw.trim().split("-", "/", " ").mapNotNull { it.toIntOrNull() }
    if (parts.size < 2) return null
    val month: Int
    val day: Int
    if (parts[0] > 31 && parts.size >= 3) {
        month = parts[1]
        day = parts[2]
    } else if (parts.size >= 3 && parts[2] > 31) {
        day = parts[0]
        month = parts[1]
    } else {
        month = parts[0]
        day = parts[1]
    }
    if (month !in 1..12 || day !in 1..31) return null
    return when {
        (month == 3 && day >= 21) || (month == 4 && day <= 19) -> "Aries"
        (month == 4 && day >= 20) || (month == 5 && day <= 20) -> "Taurus"
        (month == 5 && day >= 21) || (month == 6 && day <= 20) -> "Gemini"
        (month == 6 && day >= 21) || (month == 7 && day <= 22) -> "Cancer"
        (month == 7 && day >= 23) || (month == 8 && day <= 22) -> "Leo"
        (month == 8 && day >= 23) || (month == 9 && day <= 22) -> "Virgo"
        (month == 9 && day >= 23) || (month == 10 && day <= 22) -> "Libra"
        (month == 10 && day >= 23) || (month == 11 && day <= 21) -> "Scorpio"
        (month == 11 && day >= 22) || (month == 12 && day <= 21) -> "Sagittarius"
        (month == 12 && day >= 22) || (month == 1 && day <= 19) -> "Capricorn"
        (month == 1 && day >= 20) || (month == 2 && day <= 18) -> "Aquarius"
        else -> "Pisces"
    }
}
