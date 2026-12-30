package com.android.touti.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Colors picked from the user's wallpaper, or null where the platform does not support it. */
@Composable internal expect fun dynamicColorScheme(darkTheme: Boolean): ColorScheme?

/** Makes the system bars match the theme, where the platform allows it. */
@Composable internal expect fun SystemBarsEffect(colorScheme: ColorScheme, darkTheme: Boolean)
