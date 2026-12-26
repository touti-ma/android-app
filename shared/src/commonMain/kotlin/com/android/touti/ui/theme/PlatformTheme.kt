package com.android.touti.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Colors picked from the user's wallpaper, or null where the platform does not support it. */
@Composable internal expect fun dynamicColorScheme(darkTheme: Boolean): ColorScheme?

/** Keeps the icons of the system bars readable on the theme, where the platform allows it. */
@Composable internal expect fun SystemBarsEffect(darkTheme: Boolean)
