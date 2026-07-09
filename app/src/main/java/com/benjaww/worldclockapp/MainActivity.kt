package com.benjaww.worldclockapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.benjaww.worldclockapp.theme.WorldClockAppTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Clear cached locator to force a new location request when app is opened
    val sharedPrefs = getSharedPreferences("WorldClockPrefs", Context.MODE_PRIVATE)
    sharedPrefs.edit().remove("lastGridLocator").apply()

    enableEdgeToEdge()
    setContent {
      WorldClockAppTheme { Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { MainNavigation() } }
    }
  }
}
