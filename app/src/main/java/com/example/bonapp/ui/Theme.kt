package com.example.bonapp.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Cream = Color(0xFFF5F0E6)       // fundo das telas
val Beige = Color(0xFFEFDEC1)       // cards e campos
val Green = Color(0xFF647452)       // verde principal
val Terracotta = Color(0xFFC98260)  // laranja dos corações e botão Excluir
val TextDark = Color(0xFF3B412B)    // texto

@Composable
fun BonAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green, onPrimary = Color.White,
            secondary = Terracotta, background = Cream, surface = Cream,
            onBackground = TextDark, onSurface = TextDark
        ),
        content = content
    )
}
