package uk.edbetter.kemdaily.data

object PlayerNames {
    const val requirement = "Use 3–16 letters, numbers or spaces"
    private val allowed = Regex("[A-Za-z0-9 ]{3,16}")
    private val blocked = setOf("admin", "administrator", "moderator", "firebase", "edbetter", "kemistri")
    private val adjectives = listOf("Curious", "Bright", "Clever", "Cosmic", "Brave", "Keen", "Swift", "Sunny")
    private val nouns = listOf("Atom", "Beaker", "Flask", "Photon", "Nova", "Quark", "Comet", "Orbit")

    fun clean(value: String): String = value.trim().replace(Regex(" +"), " ")

    fun isValid(value: String): Boolean {
        val cleaned = clean(value)
        return allowed.matches(cleaned) && cleaned.lowercase() !in blocked
    }

    fun generated(uid: String): String {
        val hash = uid.hashCode().toUInt().toLong()
        val adjective = adjectives[(hash % adjectives.size).toInt()]
        val noun = nouns[((hash / adjectives.size) % nouns.size).toInt()]
        val number = (hash % 900 + 100).toInt()
        return "$adjective$noun$number".take(16)
    }
}
