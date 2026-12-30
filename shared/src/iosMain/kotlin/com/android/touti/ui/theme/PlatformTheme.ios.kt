package com.android.touti.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

// The parameters are required by the expect declarations, but iOS has nothing to do with them

@Suppress("kotlin:S1172")
@Composable
internal actual fun dynamicColorScheme(darkTheme: Boolean): ColorScheme? = null

@Suppress("kotlin:S1172")
@Composable
internal actual fun SystemBarsEffect(colorScheme: ColorScheme, darkTheme: Boolean) = Unit
