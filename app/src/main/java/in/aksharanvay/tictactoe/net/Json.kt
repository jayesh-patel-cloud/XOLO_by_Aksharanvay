package `in`.aksharanvay.tictactoe.net

import java.util.Locale

/**
 * Tiny JSON writer for the fixed request bodies we send. Avoids pulling in a
 * serialization library and keeps the payloads unit-testable on the JVM.
 */
object Json {

    fun objectOf(fields: List<Pair<String, Any?>>): String {
        val builder = StringBuilder("{")
        fields.forEachIndexed { index, (key, value) ->
            if (index > 0) builder.append(',')
            builder.append(quote(key)).append(':').append(valueToJson(value))
        }
        return builder.append('}').toString()
    }

    fun quote(value: String): String {
        val builder = StringBuilder("\"")
        for (character in value) {
            when (character) {
                '"' -> builder.append("\\\"")
                '\\' -> builder.append("\\\\")
                '\b' -> builder.append("\\b")
                '\u000C' -> builder.append("\\f")
                '\n' -> builder.append("\\n")
                '\r' -> builder.append("\\r")
                '\t' -> builder.append("\\t")
                else -> {
                    if (character < ' ') {
                        builder.append(String.format(Locale.US, "\\u%04x", character.code))
                    } else {
                        builder.append(character)
                    }
                }
            }
        }
        return builder.append('"').toString()
    }

    private fun valueToJson(value: Any?): String = when (value) {
        null -> "null"
        is String -> quote(value)
        is Boolean -> value.toString()
        is Number -> value.toString()
        is Map<*, *> -> objectOf(value.entries.map { it.key.toString() to it.value })
        is Iterable<*> -> value.joinToString(separator = ",", prefix = "[", postfix = "]") {
            valueToJson(it)
        }
        else -> quote(value.toString())
    }
}
