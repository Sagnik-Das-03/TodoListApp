package com.sd.todolistapp.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val LightColors = lightColorScheme(
    primary = Color(0xFF1F6FEB),
    onPrimary = Color.White,
    background = Color(0xFFF1F5FC),
    onBackground = Color(0xFF121A2B),
    surface = Color.White,
    onSurface = Color(0xFF121A2B),
    surfaceVariant = Color(0xFFDCE5F5),
    onSurfaceVariant = Color(0xFF55617A),
    outline = Color(0xFF8D9AB5)
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF7DB2FF),
    onPrimary = Color(0xFF06234F),
    background = Color(0xFF0D131F),
    onBackground = Color(0xFFEDF2FD),
    surface = Color(0xFF192235),
    onSurface = Color(0xFFEDF2FD),
    surfaceVariant = Color(0xFF28344D),
    onSurfaceVariant = Color(0xFFA5B2CC),
    outline = Color(0xFF6C7A97)
)
