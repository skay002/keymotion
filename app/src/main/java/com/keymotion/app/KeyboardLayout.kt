package com.keymotion.app

import java.util.Locale

enum class KeyboardLanguage {
    TR,
    EN
}

enum class KeyboardLayer {
    LETTERS,
    SYMBOLS,
    EMOJI
}

object KeyboardLayout {
    private val emojiKeys = listOf(
        "😀", "😂", "😍", "😘", "😎", "🤔",
        "👍", "👏", "🙏", "💪", "🎉", "❤️",
        "🔥", "⭐", "🌈", "☀️", "🌧️", "❄️",
        "🐱", "🐶", "🐼", "🚀", "⚽", "🏒"
    )

    fun letterRows(language: KeyboardLanguage): List<List<String>> = when (language) {
        KeyboardLanguage.TR -> listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "ı", "o", "p", "ğ", "ü"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ş", "i"),
            listOf("z", "x", "c", "v", "b", "n", "m", "ö", "ç")
        )
        KeyboardLanguage.EN -> listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("z", "x", "c", "v", "b", "n", "m", ",", ".")
        )
    }

    fun symbolRows(): List<List<String>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("-", "/", ":", ";", "(", ")", "€", "&", "@", "\""),
        listOf("[", "]", "{", "}", "#", "%", "^", "*", "+", "="),
        listOf("_", "\\", "|", "~", "<", ">", "$", "£", "¥", "`")
    )

    fun emojiRows(): List<List<String>> = emojiKeys.chunked(6)

    fun isLetter(key: String): Boolean = key.length == 1 && key[0].isLetter()

    fun displayKey(key: String, language: KeyboardLanguage, shifted: Boolean): String =
        if (shifted && isLetter(key)) key.uppercase(locale(language)) else key

    fun committedKey(key: String, language: KeyboardLanguage, shifted: Boolean): String =
        displayKey(key, language, shifted)

    private fun locale(language: KeyboardLanguage): Locale =
        if (language == KeyboardLanguage.TR) Locale.forLanguageTag("tr-TR") else Locale.US
}
