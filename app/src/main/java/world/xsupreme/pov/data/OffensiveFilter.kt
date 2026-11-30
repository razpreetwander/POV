package world.xsupreme.pov.data

object OffensiveFilter {
    private val blockedWords = listOf(
        "fuck", "shit", "bitch", "asshole", "bastard", "dick", "cunt",
        "slut", "whore", "idiot", "stupid", "loser", "kill yourself", "kys",
        "madarchod", "behenchod", "bhenchod", "chutiya", "gandu", "harami", "kamina", "randi"
    )

    fun sanitize(text: String, enabled: Boolean): String {
        if (!enabled || text.isBlank()) return text
        var result = text
        for (word in blockedWords) {
            val regex = Regex("\\b${Regex.escape(word)}\\b", RegexOption.IGNORE_CASE)
            result = result.replace(regex) { match ->
                val len = match.value.length
                if (len <= 2) "*".repeat(len)
                else match.value.first() + "*".repeat(len - 2) + match.value.last()
            }
        }
        return result
    }
}
