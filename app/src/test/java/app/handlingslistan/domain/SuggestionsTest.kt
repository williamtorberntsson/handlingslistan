package app.handlingslistan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionsTest {

    private val history = listOf(
        HistoryItem("Yoghurt naturell", Category.DAIRY, uses = 5, lastUsed = 1),
        HistoryItem("bananer", null, uses = 2, lastUsed = 2),
    )

    @Test
    fun historyComesFirst() {
        val result = Suggestions.suggest("yog", history, emptySet())
        assertEquals("Yoghurt naturell", result.first().name)
        assertTrue(result.any { it.name == "yoghurt" })
        assertTrue(result.any { it.name == "turkisk yoghurt" })
    }

    @Test
    fun ignoresTypedAmount() {
        val result = Suggestions.suggest("400g yog", history, emptySet())
        assertEquals("Yoghurt naturell", result.first().name)
    }

    @Test
    fun matchesCapitalisationOfInput() {
        val result = Suggestions.suggest("Mjölk", emptyList(), emptySet())
        assertEquals("Mjölk", result.first().name)
    }

    @Test
    fun emptyInputShowsFrequentItemsNotOnList() {
        val result = Suggestions.suggest("", history, setOf("bananer"))
        assertEquals(listOf("Yoghurt naturell"), result.map { it.name })
    }

    @Test
    fun marksItemsAlreadyInList() {
        val result = Suggestions.suggest("ban", history, setOf("bananer"))
        assertTrue(result.first { it.name == "bananer" }.inList)
    }

    @Test
    fun suggestionsAreSwedish() {
        val names = Suggestions.suggest("ban", emptyList(), emptySet()).map { it.name }
        assertTrue(names.contains("banan"))
        assertTrue(!names.contains("banana"))
    }

    @Test
    fun matchesWithoutSwedishLetters() {
        assertEquals("mjöl", Suggestions.suggest("mjol", emptyList(), emptySet()).first().name)
        assertTrue(Suggestions.suggest("rako", emptyList(), emptySet()).any { it.name == "räkor" })
    }
}
