package com.kavod.somemegen.data

internal object SoundNames {
    private const val MAX_LENGTH = 60
    private const val DEFAULT_NAME = "Mème sonore"
    private val controlCharacters = Regex("[\\p{Cntrl}]")
    private val repeatedWhitespace = Regex("\\s+")

    fun fromDisplayName(displayName: String?): String {
        val rawName = displayName?.trim().orEmpty()
        val extensionIndex = rawName.lastIndexOf('.')
        val withoutExtension = if (extensionIndex > 0) {
            rawName.substring(0, extensionIndex)
        } else {
            rawName
        }
        val cleaned = withoutExtension
            .replace(controlCharacters, " ")
            .replace(repeatedWhitespace, " ")
            .trim()

        return cleaned.takeIf { it.isNotBlank() }?.take(MAX_LENGTH) ?: DEFAULT_NAME
    }
}
