package app.handlingslistan.domain

import java.util.Locale

/**
 * Splits raw user input such as "400g yoghurt", "400 ml yoghurt", "yoghurt 2 l" or "3 apples"
 * into a name and an optional quantity + unit.
 *
 * The name keeps exactly the casing/spelling the user typed.
 */
object QuantityParser {

    data class Parsed(val name: String, val quantity: String?, val unit: String?)

    enum class UnitKind { WEIGHT, VOLUME, COUNT, NONE }

    private val weightUnits = listOf(
        "g", "gr", "gram", "grams", "gramm", "kg", "kilo", "kilos", "kilogram", "kilograms",
        "hg", "hekto", "mg", "lb", "lbs", "oz",
    )
    private val volumeUnits = listOf(
        "ml", "cl", "dl", "l", "liter", "liters", "litre", "litres",
        "tsk", "msk", "krm", "tsp", "tbsp", "cup", "cups",
    )
    private val countUnits = listOf(
        "st", "stk", "styck", "pcs", "pc", "piece", "pieces",
        "förp", "förpackning", "förpackningar", "paket", "pkt", "pack", "packs",
        "burk", "burkar", "cans", "flaska", "flaskor", "bottle", "bottles",
        "påse", "påsar", "bag", "bags", "knippe", "knippen", "bunch", "bunches",
        "ask", "askar", "box", "boxes", "jar", "jars", "dussin", "dozen",
    )

    private const val NUMBER =
        """\d+(?:[.,]\d+)?(?:\s*[-–]\s*\d+(?:[.,]\d+)?)?|\d+\s*/\s*\d+|\d*[½¼¾⅓⅔]"""

    private val UNITS = (weightUnits + volumeUnits + countUnits)
        .sortedByDescending { it.length }
        .joinToString("|") { Regex.escape(it) }

    /** "400g yoghurt", "400 ml yoghurt", "2 x milk", "400 yoghurt" */
    private val leading = Regex(
        """^\s*($NUMBER)\s*(?:($UNITS)\.?|[x×])?(?=\s)\s*(.+?)\s*$""",
        RegexOption.IGNORE_CASE,
    )

    /** "yoghurt 400g", "milk x2", "Pepsi Max 1,5 l" */
    private val trailing = Regex(
        """^\s*(.+?)[\s,]+(?:[x×]\s*)?($NUMBER)\s*(?:($UNITS)\.?)?\s*$""",
        RegexOption.IGNORE_CASE,
    )

    fun parse(raw: String): Parsed {
        val input = raw.trim()
        leading.matchEntire(input)?.let { m ->
            return build(name = m.groupValues[3], number = m.groupValues[1], unit = m.groupValues[2])
        }
        trailing.matchEntire(input)?.let { m ->
            return build(name = m.groupValues[1], number = m.groupValues[2], unit = m.groupValues[3])
        }
        return Parsed(input, null, null)
    }

    private fun build(name: String, number: String, unit: String): Parsed {
        val cleanName = name.trim().trimEnd(',', ':', '-').trim()
        val quantity = number.replace(Regex("""\s+"""), "")
        return Parsed(
            name = cleanName,
            quantity = quantity,
            unit = unit.takeIf { it.isNotEmpty() }?.lowercase(Locale.ROOT),
        )
    }

    fun unitKind(unit: String?): UnitKind {
        val u = unit?.trim()?.trimEnd('.')?.lowercase(Locale.ROOT)
        return when {
            u.isNullOrEmpty() -> UnitKind.NONE
            u in weightUnits -> UnitKind.WEIGHT
            u in volumeUnits -> UnitKind.VOLUME
            else -> UnitKind.COUNT
        }
    }

    /** "400 g", "2", "1,5 l" or null when the item has no amount. */
    fun format(quantity: String?, unit: String?): String? {
        val parts = listOfNotNull(quantity?.takeIf { it.isNotBlank() }, unit?.takeIf { it.isNotBlank() })
        return if (parts.isEmpty()) null else parts.joinToString(" ")
    }
}
