package com.safenest.parent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur

fun Modifier.liquidGlass(
    cornerRadius: Int = 24,
    isDarkTheme: Boolean = false
): Modifier = composed {
    val bgColor = if (isDarkTheme) Color(0x331E1E1E) else Color(0x66FFFFFF)
    val borderColor1 = if (isDarkTheme) Color(0x22FFFFFF) else Color(0x66FFFFFF)
    val borderColor2 = if (isDarkTheme) Color(0x05FFFFFF) else Color(0x11FFFFFF)
    
    this
        .shadow(
            elevation = 16.dp,
            shape = RoundedCornerShape(cornerRadius.dp),
            spotColor = Color(0x1A000000),
            ambientColor = Color(0x0D000000)
        )
        .clip(RoundedCornerShape(cornerRadius.dp))
        .background(bgColor)
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(borderColor1, borderColor2)
            ),
            shape = RoundedCornerShape(cornerRadius.dp)
        )
}
