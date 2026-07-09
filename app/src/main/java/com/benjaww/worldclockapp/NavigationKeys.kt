package com.benjaww.worldclockapp

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey
@Serializable data class Screensaver(val selectedZoneId: String) : NavKey
@Serializable data object Settings : NavKey
