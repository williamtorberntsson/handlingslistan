package app.handlingslistan.domain

import app.handlingslistan.domain.Category.*
import org.junit.Assert.assertEquals
import org.junit.Test

class CategorizerTest {

    private val expected = mapOf(
        "yoghurt" to DAIRY,
        "Mjölk" to DAIRY,
        "milk" to DAIRY,
        "apples" to FRUIT,
        "äpplen" to FRUIT,
        "bananer" to FRUIT,
        "tomatoes" to VEGETABLES,
        "tomater" to VEGETABLES,
        "gurkor" to VEGETABLES,
        "tomatsås" to JARS,
        "tomato sauce" to JARS,
        "krossade tomater" to CANNED,
        "kycklingfilé" to MEAT,
        "chicken breast" to MEAT,
        "laxfilé" to FISH,
        "falukorv" to MEAT,
        "köttfärs" to MEAT,
        "vetemjöl" to BAKING,
        "flour" to BAKING,
        "potatismjöl" to BAKING,
        "apelsinjuice" to DRINKS,
        "orange juice" to DRINKS,
        "peanut butter" to JARS,
        "jordnötssmör" to JARS,
        "smör" to DAIRY,
        "ostbågar" to SNACKS,
        "prästost" to CHEESE,
        "riven ost" to CHEESE,
        "eggs" to EGGS,
        "ägg" to EGGS,
        "vaniljglass" to FROZEN,
        "ice cream" to FROZEN,
        "toalettpapper" to HOUSEHOLD,
        "foil" to HOUSEHOLD,
        "shampoo" to HYGIENE,
        "tandkräm" to HYGIENE,
        "kaffe" to COFFEE_TEA,
        "te" to COFFEE_TEA,
        "öl" to ALCOHOL,
        "hundmat" to PETS,
        "hundgodis" to PETS,
        "spaghetti" to PASTA_RICE,
        "jasminris" to PASTA_RICE,
        "havregryn" to BREAKFAST,
        "knäckebröd" to BREAD,
        "kokosmjölk" to CANNED,
        "olive oil" to SPICES,
        "salt" to SPICES,
        "popcorn" to SNACKS,
        "xyzzy" to OTHER,
        "" to OTHER,
    )

    @Test
    fun categorizesCommonItems() {
        val failures = expected.mapNotNull { (name, category) ->
            val actual = Categorizer.categorize(name)
            if (actual != category) "\"$name\": expected $category but was $actual" else null
        }
        assertEquals(failures.joinToString("\n"), 0, failures.size)
    }
}
