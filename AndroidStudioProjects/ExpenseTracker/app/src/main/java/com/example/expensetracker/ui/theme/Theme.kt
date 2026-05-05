package com.example.expensetracker.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary      = AccentGreen,
    onPrimary    = Color.Black,
    background   = BgDark,
    surface      = SurfaceDark,
    onBackground = TextPrimary,
    onSurface    = TextPrimary,
    outline      = BorderColor,
    error        = ExpenseRed,
)

@Composable
fun ExpenseTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = Typography,
        content     = content
    )
}