package com.klaudjoshkurta.qlabs.core.security

/** Classic keyword cipher. It's a field puzzle, not protection: stored notes use [KeyStoreCipher]. */
object VigenereCipher {

    /** Letters that count in a keyword, in upper case. Spaces and punctuation are ignored. */
    fun normalizeKey(key: String): String = key.uppercase().filter { it in 'A'..'Z' }

    fun encode(text: String, key: String): String = shift(text, key, 1)

    fun decode(text: String, key: String): String = shift(text, key, -1)

    private fun shift(text: String, key: String, direction: Int): String {
        val letters = normalizeKey(key)
        if (letters.isEmpty()) return text
        var position = 0
        return buildString(text.length) {
            for (char in text) {
                val base = when (char) {
                    in 'A'..'Z' -> 'A'
                    in 'a'..'z' -> 'a'
                    else -> null
                }
                if (base == null) {
                    append(char)
                } else {
                    val offset = (letters[position++ % letters.length] - 'A') * direction
                    append(base + (char - base + offset).mod(26))
                }
            }
        }
    }
}
