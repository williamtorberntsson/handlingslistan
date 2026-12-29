package app.handlingslistan.domain

import java.util.Locale

/**
 * Guesses the [Category] of an item name using keyword matching.
 *
 * Handles plurals ("tomatoes", "äpplen") and Swedish compound words, where the last
 * part decides the type ("tomatsås" is a sauce, "apelsinjuice" is a drink).
 * Later words weigh more than earlier words ("tomato sauce" is a sauce).
 */
object Categorizer {

    private class Keyword(val text: String, val category: Category) {
        val isPhrase = text.contains(' ')
        val wordCount = text.count { it == ' ' } + 1
        val forms: Set<String> = buildSet {
            add(text)
            if (!isPhrase) {
                PLURAL_ENDINGS.forEach { add(text + it) }
                if (text.endsWith("a") || text.endsWith("e")) {
                    val stem = text.dropLast(1)
                    listOf("or", "ar", "er", "en").forEach { add(stem + it) }
                }
                if (text.endsWith("y")) add(text.dropLast(1) + "ies")
            }
        }
    }

    private val PLURAL_ENDINGS = listOf(
        "s", "es", "n", "en", "er", "ar", "or", "r", "na", "erna", "arna", "orna", "rna",
    )

    private val keywords: List<Keyword> by lazy {
        Category.entries.flatMap { c ->
            (c.en + c.sv).distinct().map { Keyword(it.lowercase(Locale.ROOT), c) }
        }
    }

    private val splitter = Regex("""[^\p{L}\p{N}]+""")

    fun categorize(name: String): Category {
        val words = name.lowercase(Locale.ROOT).split(splitter).filter { it.isNotEmpty() }
        if (words.isEmpty()) return Category.OTHER
        val padded = " " + words.joinToString(" ") + " "

        var best = Category.OTHER
        var bestScore = 0
        for (kw in keywords) {
            val score = if (kw.isPhrase) phraseScore(kw, padded) else wordScore(kw, words)
            if (score > bestScore) {
                best = kw.category
                bestScore = score
            }
        }
        return best
    }

    private fun phraseScore(kw: Keyword, padded: String): Int {
        val start = padded.indexOf(" ${kw.text} ")
        if (start < 0) return 0
        val firstWordIndex = padded.substring(0, start + 1).count { it == ' ' } - 1
        val lastWordIndex = firstWordIndex + kw.wordCount - 1
        return 10 + kw.text.length * 3 + 10 * lastWordIndex
    }

    private fun wordScore(kw: Keyword, words: List<String>): Int {
        var best = 0
        val len = kw.text.length
        words.forEachIndexed { index, word ->
            val score = when {
                word in kw.forms -> 10 + len * 3
                // Compound word ending with the keyword: the head decides ("tomatsås").
                len >= 3 && kw.forms.any { word.length > it.length && word.endsWith(it) } -> len * 2 + 6
                // Compound word starting with the keyword ("laxfilé", "kycklingfilé").
                len >= 3 && word.length > len && word.startsWith(kw.text) -> len * 2 - 1
                else -> 0
            }
            if (score > 0) best = maxOf(best, score + 10 * index)
        }
        return best
    }
}
