package com.zionhuang.music.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.google.material.color.dynamiccolor.DynamicScheme
import com.google.material.color.hct.Hct
import com.google.material.color.scheme.SchemeTonalSpot
import com.google.material.color.score.Score

val DefaultThemeColor = Color(0xFF4285F4)

@Composable
fun InnerTuneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = remember(darkTheme, pureBlack, themeColor) {
        if (themeColor == DefaultThemeColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context).pureBlack(pureBlack)
            else dynamicLightColorScheme(context)
        } else {
            SchemeTonalSpot(Hct.fromInt(themeColor.toArgb()), darkTheme, 0.0)
                .toColorScheme()
                .pureBlack(darkTheme && pureBlack)
        }
    }

    // MauriMusic 3D: azul noche profundo, cian luminoso, dorado y esmeralda
    // del logo, con contraste alto para texto blanco sobre superficies azules.
    val mauriScheme = colorScheme.copy(
        primary = Color(0xFF19D3FF), onPrimary = Color(0xFF001018),
        primaryContainer = Color(0xFF0E4FA8), onPrimaryContainer = Color.White,
        inversePrimary = Color(0xFF005B7A),
        secondary = Color(0xFFFFC44D), onSecondary = Color(0xFF241600),
        secondaryContainer = Color(0xFF17457F), onSecondaryContainer = Color(0xFFFFE9B8),
        tertiary = Color(0xFF2EE6A8), onTertiary = Color(0xFF00251A),
        tertiaryContainer = Color(0xFF0B4A3A), onTertiaryContainer = Color(0xFFC8FFE9),
        background = Color(0xFF020A1C), onBackground = Color.White,
        surface = Color(0xFF071A3D), onSurface = Color.White,
        surfaceVariant = Color(0xFF0D2D63), onSurfaceVariant = Color(0xFFD9EFFF),
        surfaceTint = Color(0xFF19D3FF),
        inverseSurface = Color(0xFFE8F6FF), inverseOnSurface = Color(0xFF06204A),
        error = Color(0xFFFF7A7A), onError = Color(0xFF2B0000),
        errorContainer = Color(0xFF5C1414), onErrorContainer = Color(0xFFFFD9D9),
        surfaceContainer = Color(0xFF0A2350), surfaceContainerHigh = Color(0xFF12336E),
        surfaceContainerHighest = Color(0xFF1A448C), surfaceContainerLow = Color(0xFF061633),
        surfaceContainerLowest = Color(0xFF020A1C), surfaceBright = Color(0xFF2456A8),
        surfaceDim = Color(0xFF030F28), outline = Color(0xFF4FD8FF), outlineVariant = Color(0xFF2A5FA8),
        scrim = Color(0xFF00040F)
    )
    MaterialTheme(
        colorScheme = mauriScheme,
        shapes = Shapes(extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(14.dp), medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(28.dp), extraLarge = RoundedCornerShape(36.dp)),
        typography = MaterialTheme.typography,
        content = content
    )
}

fun Bitmap.extractThemeColor(): Color {
    val colorsToPopulation = Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .swatches
        .associate { it.rgb to it.population }
    val rankedColors = Score.score(colorsToPopulation)
    return Color(rankedColors.first())
}

fun DynamicScheme.toColorScheme() = ColorScheme(
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    primaryContainer = Color(primaryContainer),
    onPrimaryContainer = Color(onPrimaryContainer),
    inversePrimary = Color(inversePrimary),
    secondary = Color(secondary),
    onSecondary = Color(onSecondary),
    secondaryContainer = Color(secondaryContainer),
    onSecondaryContainer = Color(onSecondaryContainer),
    tertiary = Color(tertiary),
    onTertiary = Color(onTertiary),
    tertiaryContainer = Color(tertiaryContainer),
    onTertiaryContainer = Color(onTertiaryContainer),
    background = Color(background),
    onBackground = Color(onBackground),
    surface = Color(surface),
    onSurface = Color(onSurface),
    surfaceVariant = Color(surfaceVariant),
    onSurfaceVariant = Color(onSurfaceVariant),
    surfaceTint = Color(primary),
    inverseSurface = Color(inverseSurface),
    inverseOnSurface = Color(inverseOnSurface),
    error = Color(error),
    onError = Color(onError),
    errorContainer = Color(errorContainer),
    onErrorContainer = Color(onErrorContainer),
    outline = Color(outline),
    outlineVariant = Color(outlineVariant),
    scrim = Color(scrim),
    surfaceBright = Color(surfaceBright),
    surfaceDim = Color(surfaceDim),
    surfaceContainer = Color(surfaceContainer),
    surfaceContainerHigh = Color(surfaceContainerHigh),
    surfaceContainerHighest = Color(surfaceContainerHighest),
    surfaceContainerLow = Color(surfaceContainerLow),
    surfaceContainerLowest = Color(surfaceContainerLowest)
)

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
