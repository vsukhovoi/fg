package com.fg.blockpuzzle.ui

import androidx.compose.ui.graphics.Color

val Background = Color(0xFF12141C)
val EmptyCell = Color(0xFF222634)
val TextPrimary = Color(0xFFF2F3F7)
val TextAccent = Color(0xFFFFC940)

private val blockColors = listOf(
    Color(0xFFE5484D), Color(0xFFF76B15), Color(0xFFFFC53D), Color(0xFF46A758),
    Color(0xFF12A594), Color(0xFF3E93F8), Color(0xFF8E6CEF), Color(0xFFE54FA0),
)

/** `color` is the board value, `kind.ordinal + 1`. */
fun blockColor(color: Int): Color = blockColors[(color - 1) % blockColors.size]
