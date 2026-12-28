package br.com.imperiodigital.estoqueemdia.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

// Estoque em Dia: índigo próprio do app, ouro da coroa Império Digital, superfícies claras.
// Manter em sincronia com res/values/colors.xml.
val Indigo = Color(0xFF4338CA)
val IndigoEscuro = Color(0xFF312E81)
private val IndigoClaro = Color(0xFFA5B4FC)
val Ouro = Color(0xFFF2A541) // ouro da coroa
val Creme = Color(0xFFF7F7FC)
val Ink = Color(0xFF1E1B33)
val Terracota = Color(0xFF9C4934)

@OptIn(ExperimentalMaterial3Api::class)
private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = Indigo,
    onPrimaryContainer = Creme,
    inversePrimary = IndigoClaro,
    secondary = Color(0xFF5B5A7A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2E2B52),
    onSecondaryContainer = Creme,
    tertiary = Color(0xFF855000),
    onTertiary = Color.White,
    tertiaryContainer = Ouro,
    onTertiaryContainer = Color(0xFF382000),
    background = Creme,
    onBackground = Ink,
    surface = Creme,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE4E4F2),
    onSurfaceVariant = Color(0xFF4E4C66),
    surfaceTint = Indigo,
    inverseSurface = Color(0xFF2B2942),
    inverseOnSurface = Color(0xFFF1F0FA),
    error = Color(0xFFA33226),
    onError = Color.White,
    errorContainer = Color(0xFFA33226),
    onErrorContainer = Creme,
    outline = Color(0xFF6E6C8A),
    outlineVariant = Color(0xFFC9C8DE),
    scrim = Color.Black,
    surfaceDim = Color(0xFFDEDEF0),
    surfaceBright = Creme,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F0FA),
    surfaceContainer = Color(0xFFEBEAF6),
    surfaceContainerHigh = Color(0xFFE3E2F2),
    surfaceContainerHighest = Color(0xFFDBDAEE),
    primaryFixed = Indigo,
    primaryFixedDim = IndigoEscuro,
    onPrimaryFixed = Creme,
    onPrimaryFixedVariant = Creme,
    secondaryFixed = Ink,
    secondaryFixedDim = Color(0xFF101E19),
    onSecondaryFixed = Creme,
    onSecondaryFixedVariant = Creme,
    tertiaryFixed = Ouro,
    tertiaryFixedDim = Color(0xFFD68B29),
    onTertiaryFixed = Color(0xFF2A1800),
    onTertiaryFixedVariant = Color(0xFF382000),
)

@OptIn(ExperimentalMaterial3Api::class)
private val DarkColors = darkColorScheme(
    primary = IndigoEscuro,
    onPrimary = Creme,
    primaryContainer = Indigo,
    onPrimaryContainer = Creme,
    inversePrimary = Indigo,
    secondary = IndigoClaro,
    onSecondary = Color(0xFF232040),
    secondaryContainer = Color(0xFF262254),
    onSecondaryContainer = Creme,
    tertiary = Ouro,
    onTertiary = Color(0xFF422900),
    tertiaryContainer = Ouro,
    onTertiaryContainer = Color(0xFF382000),
    background = Color(0xFF131126),
    onBackground = Creme,
    surface = Color(0xFF131126),
    onSurface = Creme,
    surfaceVariant = Color(0xFF2E2B52),
    onSurfaceVariant = Color(0xFFC6C4E0),
    surfaceTint = IndigoEscuro,
    inverseSurface = Color(0xFFE6E5F5),
    inverseOnSurface = Color(0xFF2B2942),
    error = Color(0xFFFFB4A6),
    onError = Color(0xFF60190F),
    errorContainer = Color(0xFFA33226),
    onErrorContainer = Creme,
    outline = Color(0xFF8F8DB0),
    outlineVariant = Color(0xFF3E3B63),
    scrim = Color.Black,
    surfaceDim = Color(0xFF131126),
    surfaceBright = Color(0xFF2E2B52),
    surfaceContainerLowest = Color(0xFF0D0B1E),
    surfaceContainerLow = Color(0xFF191736),
    surfaceContainer = Color(0xFF1F1D42),
    surfaceContainerHigh = Color(0xFF262354),
    surfaceContainerHighest = Color(0xFF2E2B52),
    // Fixed colors are solid brand fills in either appearance.
    primaryFixed = Indigo,
    primaryFixedDim = IndigoEscuro,
    onPrimaryFixed = Creme,
    onPrimaryFixedVariant = Creme,
    secondaryFixed = Ink,
    secondaryFixedDim = Color(0xFF101E19),
    onSecondaryFixed = Creme,
    onSecondaryFixedVariant = Creme,
    tertiaryFixed = Ouro,
    tertiaryFixedDim = Color(0xFFD68B29),
    onTertiaryFixed = Color(0xFF2A1800),
    onTertiaryFixedVariant = Color(0xFF382000),
)

private val base = Typography()
private val EstoqueEmDiaTypography = Typography(
    displayLarge = base.displayLarge.copy(fontSize = 57.sp, lineHeight = 64.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1).sp),
    displayMedium = base.displayMedium.copy(fontSize = 45.sp, lineHeight = 52.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.75).sp),
    displaySmall = base.displaySmall.copy(fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    headlineLarge = base.headlineLarge.copy(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    headlineSmall = base.headlineSmall.copy(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp),
    titleLarge = base.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleMedium = base.titleMedium.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    titleSmall = base.titleSmall.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    bodyLarge = base.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.1.sp),
    bodyMedium = base.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.15.sp),
    bodySmall = base.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.2.sp),
    labelLarge = base.labelLarge.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    labelMedium = base.labelMedium.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
    labelSmall = base.labelSmall.copy(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
)

/** Merge last: typography.titleLarge.merge(MoneyStyle) keeps prices in tabular figures. */
val MoneyStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum",
    letterSpacing = 0.sp,
)

private val EstoqueEmDiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun EstoqueEmDiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            val wallpaper = if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
            val brand = if (darkTheme) DarkColors else LightColors
            // Retain wallpaper neutrals while keeping solid, recognizable action colors.
            wallpaper.copy(
                primary = brand.primary, onPrimary = brand.onPrimary,
                primaryContainer = brand.primaryContainer, onPrimaryContainer = brand.onPrimaryContainer,
                secondary = brand.secondary, onSecondary = brand.onSecondary,
                secondaryContainer = brand.secondaryContainer, onSecondaryContainer = brand.onSecondaryContainer,
                tertiary = brand.tertiary, onTertiary = brand.onTertiary,
                tertiaryContainer = brand.tertiaryContainer, onTertiaryContainer = brand.onTertiaryContainer,
                errorContainer = brand.errorContainer, onErrorContainer = brand.onErrorContainer,
                surfaceTint = brand.surfaceTint,
            )
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, typography = EstoqueEmDiaTypography, shapes = EstoqueEmDiaShapes, content = content)
}

private fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

/** Style the current window only: camera dialogs keep their own dark system bars. */
@Composable
fun SolidSystemBars(statusBackground: Color, navigationBackground: Color) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = (view.parent as? DialogWindowProvider)?.window ?: view.context.activity()?.window ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = statusBackground.luminance() > 0.179f
            isAppearanceLightNavigationBars = navigationBackground.luminance() > 0.179f
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
    }
}
