package app.handlingslistan.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import app.handlingslistan.domain.Category

private val Green = Color(0xFF1E8E3E)
private val Orange = Color(0xFFF57C00)

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC4EFCB),
    onPrimaryContainer = Color(0xFF00210B),
    secondary = Color(0xFF4F6353),
    secondaryContainer = Color(0xFFD2E8D4),
    onSecondaryContainer = Color(0xFF0D1F12),
    tertiary = Orange,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDCC2),
    onTertiaryContainer = Color(0xFF2E1500),
    background = Color(0xFFF6FBF4),
    surface = Color(0xFFF6FBF4),
    surfaceVariant = Color(0xFFDDE5DA),
    onSurfaceVariant = Color(0xFF414941),
    surfaceContainerLow = Color(0xFFF0F5EE),
    surfaceContainer = Color(0xFFEAF0E8),
    surfaceContainerHigh = Color(0xFFE4EAE2),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CD99B),
    onPrimary = Color(0xFF003916),
    primaryContainer = Color(0xFF0F6B2C),
    onPrimaryContainer = Color(0xFFC4EFCB),
    secondaryContainer = Color(0xFF374B3B),
    onSecondaryContainer = Color(0xFFD2E8D4),
    tertiary = Color(0xFFFFB77C),
    onTertiary = Color(0xFF4C2700),
    tertiaryContainer = Color(0xFF8A4A00),
    onTertiaryContainer = Color(0xFFFFDCC2),
    background = Color(0xFF101510),
    surface = Color(0xFF101510),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}

/** Green top bars on every page. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun appBarColors(): TopAppBarColors {
    val container = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
    val content = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
    return TopAppBarDefaults.topAppBarColors(
        containerColor = container,
        scrolledContainerColor = container,
        titleContentColor = content,
        navigationIconContentColor = content,
        actionIconContentColor = content,
    )
}

/** Each item type has its own colour, used as a soft circle behind its icon. */
private fun Category.baseColor(): Color = when (this) {
    Category.FRUIT -> Color(0xFFE53935)
    Category.VEGETABLES -> Color(0xFF43A047)
    Category.BREAD -> Color(0xFFD4A04C)
    Category.MEAT -> Color(0xFFD81B60)
    Category.FISH -> Color(0xFF1E88E5)
    Category.DAIRY -> Color(0xFF42A5F5)
    Category.CHEESE -> Color(0xFFFDD835)
    Category.EGGS -> Color(0xFFFFA726)
    Category.FROZEN -> Color(0xFF26C6DA)
    Category.PASTA_RICE -> Color(0xFFFB8C00)
    Category.BAKING -> Color(0xFFC0A060)
    Category.CANNED -> Color(0xFFF4511E)
    Category.JARS -> Color(0xFF26A69A)
    Category.SPICES -> Color(0xFF8D6E63)
    Category.SNACKS -> Color(0xFF8E24AA)
    Category.BREAKFAST -> Color(0xFFFFB300)
    Category.DRINKS -> Color(0xFF7CB342)
    Category.COFFEE_TEA -> Color(0xFF795548)
    Category.ALCOHOL -> Color(0xFFAD1457)
    Category.HOUSEHOLD -> Color(0xFF5C6BC0)
    Category.HYGIENE -> Color(0xFFEC407A)
    Category.BABY -> Color(0xFFF48FB1)
    Category.PETS -> Color(0xFFA1887F)
    Category.PHARMACY -> Color(0xFFEF5350)
    Category.OTHER -> Color(0xFF90A4AE)
}

@Composable
fun Category.tint(): Color =
    if (isSystemInDarkTheme()) lerp(baseColor(), Color.Black, 0.55f) else lerp(baseColor(), Color.White, 0.72f)

private val ListColors = listOf(
    Color(0xFF43A047), Color(0xFFFB8C00), Color(0xFF1E88E5), Color(0xFF8E24AA),
    Color(0xFFE53935), Color(0xFF00897B), Color(0xFFFDD835), Color(0xFF5C6BC0),
)

/** A colour per shopping list, picked from its id so it stays the same. */
@Composable
fun listColor(id: Long): Color {
    val base = ListColors[(id % ListColors.size).toInt()]
    return if (isSystemInDarkTheme()) lerp(base, Color.Black, 0.6f) else lerp(base, Color.White, 0.78f)
}

@Composable
fun listAccent(id: Long): Color {
    val base = ListColors[(id % ListColors.size).toInt()]
    return if (isSystemInDarkTheme()) lerp(base, Color.White, 0.3f) else lerp(base, Color.Black, 0.15f)
}
