package me.rime.minecraft.voidtongue.util

private const val prefix: String = "vt"

// Misc
fun camelToSnakeCase(text: String): String {
    val sb: StringBuilder = StringBuilder()

    for (letter: Char in text) {
        if (letter.isUpperCase()) {
            sb.append('_')
            sb.append(letter.lowercase())
            continue
        }

        sb.append(letter)
    }

    return sb.toString()
}