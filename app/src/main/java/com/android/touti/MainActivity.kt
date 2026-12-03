package com.android.touti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.touti.ui.theme.ToutiTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent { App("Android") }
  }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
  ToutiTheme { Greeting("Android") }
}
