package app.handlingslistan.domain

import java.util.Locale

/** A previously added item name, used for suggestions and for remembering chosen types. */
data class HistoryItem(val name: String, val category: Category?, val uses: Int, val lastUsed: Long)

data class Suggestion(val name: String, val category: Category, val inList: Boolean)

object Suggestions {

    /** Built-in suggestions are always Swedish item names. */
    private val dictionary: List<Pair<String, Category>> by lazy {
        Category.entries.flatMap { c -> (c.sv + c.svSuggestions).map { it to c } }.distinctBy { it.first }
    }

    /** Lowercase without å/ä/ö/é, so "mjol" matches "mjöl" on keyboards without Swedish letters. */
    fun normalize(text: String): String = text.lowercase(Locale.ROOT)
        .replace('å', 'a').replace('ä', 'a').replace('ö', 'o').replace('é', 'e').replace('è', 'e')

    /**
     * @param input the raw text in the input field (may contain an amount, e.g. "400g yog")
     * @param inList lowercase names of items currently unchecked in the list
     */
    fun suggest(
        input: String,
        history: List<HistoryItem>,
        inList: Set<String>,
        limit: Int = 8,
    ): List<Suggestion> {
        val query = QuantityParser.parse(input).name.trim()
        val q = normalize(query)

        if (q.isEmpty()) {
            // Nothing typed yet: offer frequently bought items not already on the list.
            return history
                .filter { it.name.lowercase(Locale.ROOT) !in inList }
                .sortedWith(compareByDescending<HistoryItem> { it.uses }.thenByDescending { it.lastUsed })
                .take(limit)
                .map { Suggestion(it.name, it.category ?: Categorizer.categorize(it.name), false) }
        }

        class Candidate(val name: String, val score: Int, val category: Category)

        val candidates = LinkedHashMap<String, Candidate>()
        fun offer(c: Candidate) {
            val key = c.name.lowercase(Locale.ROOT)
            val existing = candidates[key]
            if (existing == null || c.score < existing.score) candidates[key] = c
        }

        for (h in history) {
            val n = normalize(h.name)
            val rank = when {
                n == q -> 0
                n.startsWith(q) -> 1
                n.split(' ').any { it.startsWith(q) } -> 2
                q.length >= 2 && n.contains(q) -> 3
                else -> continue
            }
            offer(Candidate(h.name, rank * 1000 - h.uses.coerceAtMost(999), h.category ?: Categorizer.categorize(h.name)))
        }

        val capitalize = query.first().isUpperCase()
        for ((word, category) in dictionary) {
            val w = normalize(word)
            val rank = when {
                w.startsWith(q) -> 4
                q.length >= 3 && w.contains(q) -> 5
                else -> continue
            }
            val display = if (capitalize) word.replaceFirstChar { it.titlecase(Locale.getDefault()) } else word
            offer(Candidate(display, rank * 1000 + word.length, category))
        }

        return candidates.values
            .sortedBy { it.score }
            .take(limit)
            .map { Suggestion(it.name, it.category, it.name.lowercase(Locale.ROOT) in inList) }
    }
}
