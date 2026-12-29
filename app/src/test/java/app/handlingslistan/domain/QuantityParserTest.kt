package app.handlingslistan.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class QuantityParserTest {

    private fun check(input: String, name: String, quantity: String?, unit: String?) {
        assertEquals(input, QuantityParser.Parsed(name, quantity, unit), QuantityParser.parse(input))
    }

    @Test fun weightWithoutSpace() = check("400g yoghurt", "yoghurt", "400", "g")
    @Test fun volumeWithSpace() = check("400 ml yoghurt", "yoghurt", "400", "ml")
    @Test fun plainNumberIsAmount() = check("400 yoghurt", "yoghurt", "400", null)
    @Test fun noAmount() = check("yoghurt", "yoghurt", null, null)
    @Test fun keepsCasingAndSpelling() = check("Turkisk Yoghurt", "Turkisk Yoghurt", null, null)
    @Test fun decimalComma() = check("1,5 kg potatis", "potatis", "1,5", "kg")
    @Test fun decimalPoint() = check("1.5l milk", "milk", "1.5", "l")
    @Test fun swedishCount() = check("2 st äpplen", "äpplen", "2", "st")
    @Test fun countWithDot() = check("3 förp. jäst", "jäst", "3", "förp")
    @Test fun multiplier() = check("2x milk", "milk", "2", null)
    @Test fun multiplierWithSpace() = check("2 x milk", "milk", "2", null)
    @Test fun trailingAmount() = check("yoghurt 400g", "yoghurt", "400", "g")
    @Test fun trailingMultiplier() = check("milk x2", "milk", "2", null)
    @Test fun trailingPlainNumber() = check("ägg 12", "ägg", "12", null)
    @Test fun trailingWithComma() = check("Pepsi Max, 1,5 l", "Pepsi Max", "1,5", "l")
    @Test fun unitPrefixOfWordIsNotUnit() = check("2 lime", "lime", "2", null)
    @Test fun unitPrefixOfWordIsNotUnit2() = check("400 grapes", "grapes", "400", null)
    @Test fun unitPrefixOfWordIsNotUnit3() = check("2 stora äpplen", "stora äpplen", "2", null)
    @Test fun uppercaseUnitIsLowercased() = check("400G yoghurt", "yoghurt", "400", "g")
    @Test fun fraction() = check("½ kg smör", "smör", "½", "kg")
    @Test fun slashFraction() = check("1/2 dl grädde", "grädde", "1/2", "dl")
    @Test fun range() = check("2-3 tomater", "tomater", "2-3", null)
    @Test fun onlyNumber() = check("400", "400", null, null)
    @Test fun numberGluedToWord() = check("7up", "7up", null, null)
    @Test fun trims() = check("  400 g  yoghurt  ", "yoghurt", "400", "g")

    @Test fun unitKinds() {
        assertEquals(QuantityParser.UnitKind.WEIGHT, QuantityParser.unitKind("kg"))
        assertEquals(QuantityParser.UnitKind.VOLUME, QuantityParser.unitKind("ml"))
        assertEquals(QuantityParser.UnitKind.COUNT, QuantityParser.unitKind("st"))
        assertEquals(QuantityParser.UnitKind.NONE, QuantityParser.unitKind(null))
    }

    @Test fun format() {
        assertEquals("400 g", QuantityParser.format("400", "g"))
        assertEquals("400", QuantityParser.format("400", null))
        assertEquals(null, QuantityParser.format(null, null))
    }
}
