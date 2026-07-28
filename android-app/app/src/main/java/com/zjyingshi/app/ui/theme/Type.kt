package com.zjyingshi.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 字体规范 */
val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = OnSurface),
    titleLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, color = OnSurface),
    bodyLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = OnSurface),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = OnSurfaceVariant)
)
