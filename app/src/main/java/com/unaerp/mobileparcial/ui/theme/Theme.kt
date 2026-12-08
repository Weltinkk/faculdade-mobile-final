package com.unaerp.mobileparcial.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CoresClaras = lightColorScheme(
    primary = Roxo500,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = Roxo200,
    secondary = Teal700,
    tertiary = Teal200
)

private val CoresEscuras = darkColorScheme(
    primary = Roxo200,
    onPrimary = androidx.compose.ui.graphics.Color.Black,
    primaryContainer = Roxo700,
    secondary = Teal200,
    tertiary = Teal200
)

@Composable
fun TreinoTheme(
    temaEscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (temaEscuro) CoresEscuras else CoresClaras,
        content = content
    )
}
