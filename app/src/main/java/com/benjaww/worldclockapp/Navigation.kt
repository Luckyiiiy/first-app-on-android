package com.benjaww.worldclockapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.benjaww.worldclockapp.ui.main.MainScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          MainScreen(onItemClick = { navKey -> backStack.add(navKey) }, modifier = Modifier.fillMaxSize())
        }
        entry<Screensaver> {
          val key = it as Screensaver
          com.benjaww.worldclockapp.ui.screensaver.ScreensaverScreen(
            selectedZoneId = key.selectedZoneId,
            onBackClick = { backStack.removeLastOrNull() }
          )
        }
        entry<Settings> {
          com.benjaww.worldclockapp.ui.settings.SettingsScreen(
            onBackClick = { backStack.removeLastOrNull() }
          )
        }
      },
  )
}
