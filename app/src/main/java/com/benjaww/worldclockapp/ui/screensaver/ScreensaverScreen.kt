package com.benjaww.worldclockapp.ui.screensaver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.Instant
import com.benjaww.worldclockapp.TimezoneRepository

import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import android.content.res.Configuration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

@Composable
fun ScreensaverScreen(
    selectedZoneId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("WorldClockPrefs", android.content.Context.MODE_PRIVATE) }
    val screensaverKeepScreenOn = remember { sharedPrefs.getBoolean("screensaverKeepScreenOn", true) }
    val timeFormat24h = remember { sharedPrefs.getBoolean("timeFormat24h", true) }
    val showSeconds = remember { sharedPrefs.getBoolean("showSeconds", false) }
    val languageCode = remember { sharedPrefs.getString("languageCode", "es") ?: "es" }
    val showGridLocator = remember { sharedPrefs.getBoolean("showGridLocator", false) }
    var gridLocator by remember { mutableStateOf(sharedPrefs.getString("lastGridLocator", "") ?: "") }

    LaunchedEffect(showGridLocator) {
        if (showGridLocator) {
            com.benjaww.worldclockapp.LocationHelper.updateGridLocator(context) { locator ->
                gridLocator = locator
            }
        }
    }

    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(showSeconds) {
        while (true) {
            currentTime = System.currentTimeMillis()
            val delayMillis = if (showSeconds) 500L else {
                60000L - (System.currentTimeMillis() % 60000L)
            }
            delay(delayMillis)
        }
    }

    DisposableEffect(screensaverKeepScreenOn) {
        view.keepScreenOn = screensaverKeepScreenOn
        val window = (context as? Activity)?.window
        if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        }
        
        onDispose {
            view.keepScreenOn = false
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    val nowInstant = Instant.ofEpochMilli(currentTime)
    val localDateTime = ZonedDateTime.ofInstant(nowInstant, ZoneId.systemDefault())
    val selectedDateTime = try {
        ZonedDateTime.ofInstant(nowInstant, ZoneId.of(selectedZoneId))
    } catch (e: Exception) {
        ZonedDateTime.ofInstant(nowInstant, ZoneId.systemDefault())
    }

    val localTimeStr = TimezoneRepository.formatTime(localDateTime, timeFormat24h, showSeconds)
    val localDateStr = TimezoneRepository.formatDate(localDateTime, languageCode)
    
    val selectedTimeStr = TimezoneRepository.formatTime(selectedDateTime, timeFormat24h, showSeconds)
    
    val selectedDateStr = try {
        TimezoneRepository.formatDate(selectedDateTime, languageCode)
    } catch (e: Exception) {
        ""
    }

    val selectedCountry = remember(selectedZoneId, languageCode) {
        TimezoneRepository.getCountries(languageCode).find { it.zoneId == selectedZoneId }?.country ?: if (languageCode == "en") "UNKNOWN" else "DESCONOCIDO"
    }

    val timezoneStr = remember(selectedZoneId) {
        if (selectedZoneId == "UTC") {
            ""
        } else {
            try {
                val offset = ZoneId.of(selectedZoneId).rules.getOffset(java.time.Instant.now())
                if (offset.id == "Z") "GMT" else "GMT${offset.id}"
            } catch (e: Exception) { "" }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onBackClick
            ),
        contentAlignment = Alignment.Center
    ) {
        val configuration = LocalConfiguration.current
        val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

        if (isPortrait) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxHeight().padding(vertical = 16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.weight(1f)) {
                    Text(
                        text = localTimeStr,
                        fontSize = 112.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "LOCAL",
                        fontSize = 22.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = localDateStr,
                        fontSize = 28.sp,
                        color = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                if (showGridLocator) {
                    val locatorText = if (gridLocator.isEmpty()) {
                        if (languageCode == "en") "LOC: Locating..." else "LOC: Buscando..."
                    } else {
                        "LOC: $gridLocator"
                    }
                    Text(
                        text = locatorText,
                        fontSize = 20.sp,
                        color = Color.White.copy(alpha = 0.4f),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    HorizontalDivider(
                        modifier = Modifier
                            .width(100.dp)
                            .padding(vertical = 16.dp),
                        thickness = 2.dp,
                        color = Color.White.copy(alpha = 0.2f)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedTimeStr,
                        fontSize = 112.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = selectedCountry.uppercase(),
                        fontSize = 22.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = selectedDateStr,
                        fontSize = 28.sp,
                        color = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (timezoneStr.isNotEmpty()) {
                        Text(
                            text = timezoneStr,
                            fontSize = 18.sp,
                            color = Color.White.copy(alpha = 0.3f),
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = localTimeStr,
                        fontSize = 112.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "LOCAL",
                        fontSize = 22.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = localDateStr,
                        fontSize = 28.sp,
                        color = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                if (showGridLocator) {
                    val locatorText = if (gridLocator.isEmpty()) {
                        if (languageCode == "en") "Locating..." else "Buscando..."
                    } else {
                        gridLocator
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        VerticalDivider(
                            modifier = Modifier.height(35.dp),
                            thickness = 2.dp,
                            color = Color.White.copy(alpha = 0.2f)
                        )
                        Text(
                            text = locatorText,
                            fontSize = 20.sp,
                            color = Color.White.copy(alpha = 0.4f),
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(35.dp),
                            thickness = 2.dp,
                            color = Color.White.copy(alpha = 0.2f)
                        )
                    }
                } else {
                    VerticalDivider(
                        modifier = Modifier
                            .height(100.dp)
                            .padding(horizontal = 16.dp),
                        thickness = 2.dp,
                        color = Color.White.copy(alpha = 0.2f)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedTimeStr,
                        fontSize = 112.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = selectedCountry.uppercase(),
                        fontSize = 22.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = selectedDateStr,
                        fontSize = 28.sp,
                        color = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (timezoneStr.isNotEmpty()) {
                        Text(
                            text = timezoneStr,
                            fontSize = 18.sp,
                            color = Color.White.copy(alpha = 0.3f),
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
