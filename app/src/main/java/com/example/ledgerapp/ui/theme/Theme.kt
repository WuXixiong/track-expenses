package com.example.ledgerapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = LedgerBlue,
    secondary = LedgerCoral,
    tertiary = LedgerMint,
    background = LedgerCream,
    surface = androidx.compose.ui.graphics.Color.White,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onBackground = LedgerInk,
    onSurface = LedgerInk,
)

private val DarkColors = darkColorScheme(
    primary = LedgerMint,
    secondary = LedgerCoral,
    tertiary = LedgerBlue,
)

@Composable
fun LedgerAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content,
    )
}
