package com.android.touti

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Entry point called from Swift (see iosApp/iosApp/ContentView.swift). */
@Suppress("FunctionName")
fun MainViewController(): UIViewController = ComposeUIViewController { App("iOS") }
