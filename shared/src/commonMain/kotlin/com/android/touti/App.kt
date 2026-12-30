package com.android.touti

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import com.android.touti.resources.C
import com.android.touti.ui.theme.ToutiTheme

/** Root of the UI shared by the Android and iOS apps. */
@Composable
fun App(platformName: String) {
  ToutiTheme {
    // A surface container using the 'background' color from the theme
    Surface(
        modifier = Modifier.fillMaxSize().semantics { testTag = C.Tag.main_screen_container },
        color = MaterialTheme.colorScheme.background,
    ) {
      // The background goes behind the system bars, the content stays clear of them
      Greeting(platformName, Modifier.safeDrawingPadding())
    }
  }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(text = "Hello $name!", modifier = modifier.semantics { testTag = C.Tag.greeting })
}
