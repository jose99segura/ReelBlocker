package app.reelblocker

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// ============================================================================
// Colours and shapes of the 4.0 redesign (docs/mockups/redesign.src.html).
// The Material scheme carries the shared tokens, so standard components pick
// them up; [BastaPalette] holds the few that Material has no role for.
// ============================================================================

private val Ink = Color(0xFF1C1A22)
private val Mute = Color(0xFF686372)
private val Card = Color.White
private val Page = Color(0xFFF8F6FB)
private val Soft = Color(0xFFEFEBF6)
private val Tint = Color(0xFFEBE3FB)

internal val BastaLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color.White,
    primaryContainer = Tint,
    onPrimaryContainer = Ink,
    secondaryContainer = Tint,
    onSecondaryContainer = Ink,
    background = Page,
    onBackground = Ink,
    surface = Page,
    onSurface = Ink,
    surfaceVariant = Soft,
    onSurfaceVariant = Mute,
    surfaceContainerLowest = Card,
    surfaceContainerLow = Page,
    surfaceContainer = Card,
    surfaceContainerHigh = Card,
    surfaceContainerHighest = Soft,
    outlineVariant = Color(0xFFE4DFEC),
    error = Color(0xFFB3261E)
)

private val DarkInk = Color(0xFFEEECF4)
private val DarkMute = Color(0xFFAAA5B6)
private val DarkCard = Color(0xFF1E1C25)
private val DarkPage = Color(0xFF121117)
private val DarkSoft = Color(0xFF292631)
private val DarkTint = Color(0xFF362E4E)

internal val BastaDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFCFBCFF),
    onPrimary = Color(0xFF2A1A55),
    primaryContainer = DarkTint,
    onPrimaryContainer = DarkInk,
    secondaryContainer = DarkTint,
    onSecondaryContainer = DarkInk,
    background = DarkPage,
    onBackground = DarkInk,
    surface = DarkPage,
    onSurface = DarkInk,
    surfaceVariant = DarkSoft,
    onSurfaceVariant = DarkMute,
    surfaceContainerLowest = DarkPage,
    surfaceContainerLow = DarkPage,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkCard,
    surfaceContainerHighest = DarkSoft,
    outlineVariant = Color(0xFF34303E),
    error = Color(0xFFFFB4AB)
)

internal class BastaPalette(
    val ok: Color,
    val okContainer: Color,
    /** Undiscovered creatures. */
    val silhouette: Color,
    /** Chart bars that are not the highlighted one. */
    val bar: Color
)

private val LightPalette = BastaPalette(
    ok = Color(0xFF24733F),
    okContainer = Color(0xFFE0F3E5),
    silhouette = Color(0xFFCBC4D6),
    bar = Color(0xFF9F8BD3)
)

private val DarkPalette = BastaPalette(
    ok = Color(0xFF7BD696),
    okContainer = Color(0xFF1B3324),
    silhouette = Color(0xFF4A4556),
    bar = Color(0xFF75649F)
)

internal val palette: BastaPalette
    @Composable @ReadOnlyComposable
    get() = if (isSystemInDarkTheme()) DarkPalette else LightPalette

/** Main buttons are full pills, 54 dp high. */
internal val ButtonShape = RoundedCornerShape(50)

/** Stars and progress of the daily streak. */
internal val StreakGold = Color(0xFFD9A021)
