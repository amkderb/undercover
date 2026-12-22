package com.ace.undercover

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Ink = Color(0xFF100A1A)
val InkDeep = Color(0xFF090612)
val InkTop = Color(0xFF1C1030)
val Card = Color(0xFF231438)
val CardEdge = Color(0xFF3D2763)
val Gold = Color(0xFFF0C060)
val GoldDeep = Color(0xFFB8862E)
val Crimson = Color(0xFFC22B45)
val CrimsonDeep = Color(0xFF2A1020)
val Cream = Color(0xFFF5EBDD)
val Muted = Color(0xFFB6A6C9)

val PlayerColors = listOf(
    Color(0xFFF0C060),
    Color(0xFF6FD8C2),
    Color(0xFFE8708F),
    Color(0xFF8FB4FF),
    Color(0xFFF29A5B),
    Color(0xFFB78CF2),
    Color(0xFF7BD88F),
    Color(0xFFF0E060),
    Color(0xFF5FD3F3),
    Color(0xFFFF8AD8),
    Color(0xFFC7E36A),
    Color(0xFFE06060)
)

fun playerColor(index: Int): Color =
    PlayerColors[((index % PlayerColors.size) + PlayerColors.size) % PlayerColors.size]

private val NoirScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Ink,
    secondary = Crimson,
    onSecondary = Cream,
    background = Ink,
    onBackground = Cream,
    surface = Card,
    onSurface = Cream,
    surfaceVariant = CardEdge,
    onSurfaceVariant = Muted,
    outline = CardEdge
)

private val NoirTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Black,
        fontSize = 32.sp,
        letterSpacing = 2.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Black,
        fontSize = 25.sp,
        letterSpacing = 1.5.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = 1.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        letterSpacing = 0.8.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 1.2.sp
    )
)

@Composable
fun UndercoverTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NoirScheme,
        typography = NoirTypography,
        content = content
    )
}

@Composable
fun NoirBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(InkTop, Ink, InkDeep)))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x2EF0C060), Color.Transparent),
                        radius = 950f
                    )
                )
        )
        content()
    }
}
