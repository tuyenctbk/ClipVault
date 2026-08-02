package com.example.util

import androidx.compose.ui.graphics.Color

enum class ClipCategory(val label: String) {
    ALL("All"),
    PINNED("Pinned"),
    LINK("Link"),
    COLOR("Color"),
    CODE("Code"),
    EMAIL("Email"),
    PHONE("Phone"),
    JSON("JSON"),
    IMAGE("Image"),
    TEXT("Text")
}

object ClipClassifier {

    private val urlRegex = Regex("^(https?://|www\\.)[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/.*)?$", RegexOption.IGNORE_CASE)
    private val emailRegex = Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")
    private val hexColorRegex = Regex("^#(?:[0-9a-fA-F]{3}){1,2}$|^#(?:[0-9a-fA-F]{4}){1,2}$")
    private val rgbColorRegex = Regex("^rgba?\\(\\s*\\d+\\s*,\\s*\\d+\\s*,\\s*\\d+\\s*(?:,\\s*(?:0|1|0?\\.\\d+)\\s*)?\\)$", RegexOption.IGNORE_CASE)
    private val phoneRegex = Regex("^\\+?[0-9\\s\\-\\(\\)]{7,20}$")

    fun classify(content: String): ClipCategory {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return ClipCategory.TEXT

        // URL Check
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || urlRegex.matches(trimmed)) {
            return ClipCategory.LINK
        }

        // Color Check
        if (hexColorRegex.matches(trimmed) || rgbColorRegex.matches(trimmed)) {
            return ClipCategory.COLOR
        }

        // Email Check
        if (emailRegex.matches(trimmed)) {
            return ClipCategory.EMAIL
        }

        // JSON Check
        if ((trimmed.startsWith("{") && trimmed.endsWith("}")) || (trimmed.startsWith("[") && trimmed.endsWith("]"))) {
            if (trimmed.length > 5 && (trimmed.contains("\":") || trimmed.contains("\","))) {
                return ClipCategory.JSON
            }
        }

        // Code Check
        val codeKeywords = listOf(
            "fun ", "val ", "var ", "class ", "interface ", "import ", "package ",
            "def ", "function ", "const ", "let ", "return ", "public ", "private ",
            "SELECT ", "INSERT ", "UPDATE ", "DELETE ", "FROM ", "WHERE ",
            "<div", "<script", "</", "=>", "System.out", "console.log"
        )
        if (codeKeywords.any { trimmed.contains(it) } || (trimmed.contains("{") && trimmed.contains("}") && trimmed.contains(";"))) {
            return ClipCategory.CODE
        }

        // Phone Check
        if (phoneRegex.matches(trimmed) && trimmed.replace(Regex("[^0-9]"), "").length >= 7) {
            return ClipCategory.PHONE
        }

        return ClipCategory.TEXT
    }

    fun parseColor(content: String): Color? {
        val trimmed = content.trim()
        try {
            if (hexColorRegex.matches(trimmed)) {
                val hex = if (trimmed.startsWith("#")) trimmed.substring(1) else trimmed
                return when (hex.length) {
                    3 -> {
                        val r = hex[0].toString().repeat(2).toInt(16)
                        val g = hex[1].toString().repeat(2).toInt(16)
                        val b = hex[2].toString().repeat(2).toInt(16)
                        Color(r, g, b)
                    }
                    6 -> Color(android.graphics.Color.parseColor("#$hex"))
                    8 -> Color(android.graphics.Color.parseColor("#$hex"))
                    else -> null
                }
            } else if (rgbColorRegex.matches(trimmed)) {
                val numbers = Regex("\\d+").findAll(trimmed).map { it.value.toInt() }.toList()
                if (numbers.size >= 3) {
                    return Color(numbers[0], numbers[1], numbers[2])
                }
            }
        } catch (e: Exception) {
            return null
        }
        return null
    }

    fun getWordCount(text: String): Int {
        if (text.isBlank()) return 0
        return text.trim().split(Regex("\\s+")).size
    }

    fun getCharCount(text: String): Int = text.length

    fun getLineCount(text: String): Int {
        if (text.isEmpty()) return 0
        return text.split("\n").size
    }
}
