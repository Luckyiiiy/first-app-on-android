package com.benjaww.worldclockapp.ui.settings

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.benjaww.worldclockapp.TimeOfDay
import com.benjaww.worldclockapp.TimezoneRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("WorldClockPrefs", Context.MODE_PRIVATE) }

    // Read current values
    var languageCode by remember { mutableStateOf(sharedPrefs.getString("languageCode", "es") ?: "es") }
    var timeFormat24h by remember { mutableStateOf(sharedPrefs.getBoolean("timeFormat24h", true)) }
    var showSeconds by remember { mutableStateOf(sharedPrefs.getBoolean("showSeconds", false)) }
    var screensaverKeepScreenOn by remember { mutableStateOf(sharedPrefs.getBoolean("screensaverKeepScreenOn", true)) }
    var backgroundTheme by remember { mutableStateOf(sharedPrefs.getString("backgroundTheme", "dynamic") ?: "dynamic") }
    var showGridLocator by remember { mutableStateOf(sharedPrefs.getBoolean("showGridLocator", false)) }
    var lastGridLocator by remember { mutableStateOf(sharedPrefs.getString("lastGridLocator", "") ?: "") }
    
    val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                showGridLocator = true
                sharedPrefs.edit().putBoolean("showGridLocator", true).apply()
                com.benjaww.worldclockapp.LocationHelper.updateGridLocator(context) { locator ->
                    lastGridLocator = locator
                }
            } else {
                showGridLocator = false
                sharedPrefs.edit().putBoolean("showGridLocator", false).apply()
            }
        }
    )
    val selectedCountryZoneId = remember { sharedPrefs.getString("selectedZoneId", "UTC") ?: "UTC" }

    // Dynamic background setup (same as MainScreen for visual continuity)
    val timeOfDay = remember(selectedCountryZoneId) {
        val targetTime = TimezoneRepository.getLocalTimeForZone(selectedCountryZoneId)
        TimezoneRepository.getTimeOfDay(targetTime)
    }

    val gradientColors = when (backgroundTheme) {
        "light" -> listOf(Color(0xFFF3C68F), Color(0xFFEDF5FA)) // Warm morning / light theme
        "dark" -> listOf(Color(0xFF18222E), Color(0xFF2A3442), Color(0xFF51657A)) // Cosmic Dark theme
        else -> { // "dynamic"
            when (timeOfDay) {
                TimeOfDay.MORNING -> listOf(Color(0xFFF3C68F), Color(0xFFEDF5FA))
                TimeOfDay.AFTERNOON -> listOf(Color(0xFF73BFE3), Color(0xFFFDF9DF))
                TimeOfDay.EVENING -> listOf(Color(0xFF8A5A96), Color(0xFFDCA18D))
                TimeOfDay.NIGHT -> listOf(Color(0xFF18222E), Color(0xFF2A3442), Color(0xFF51657A))
            }
        }
    }

    val color1 by animateColorAsState(targetValue = gradientColors[0], animationSpec = tween(1000), label = "c1")
    val color2 by animateColorAsState(targetValue = gradientColors[1], animationSpec = tween(1000), label = "c2")
    val color3 by animateColorAsState(
        targetValue = if (gradientColors.size > 2) gradientColors[2] else gradientColors[1],
        animationSpec = tween(1000),
        label = "c3"
    )

    val backgroundBrush = Brush.verticalGradient(listOf(color1, color2, color3))

    // Translations helper
    val isEnglish = languageCode == "en"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar with back navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = if (isEnglish) "Back" else "Volver",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (isEnglish) "Settings" else "Configuraciones",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Glassmorphic settings container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Section: App Preferences
                SettingsSectionHeader(title = if (isEnglish) "App Preferences" else "Preferencias de la App")

                // Language selection row
                var showLanguageMenu by remember { mutableStateOf(false) }
                SettingsOptionRow(
                    icon = "🌐",
                    title = if (isEnglish) "Language" else "Idioma",
                    description = if (isEnglish) "Choose application language" else "Elige el idioma de la aplicación",
                    control = {
                        Box {
                            TextButton(
                                onClick = { showLanguageMenu = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                            ) {
                                Text(
                                    text = if (isEnglish) "English 🇬🇧" else "Español 🇪🇸",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            DropdownMenu(
                                expanded = showLanguageMenu,
                                onDismissRequest = { showLanguageMenu = false },
                                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Español 🇪🇸") },
                                    onClick = {
                                        languageCode = "es"
                                        sharedPrefs.edit().putString("languageCode", "es").apply()
                                        showLanguageMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("English 🇬🇧") },
                                    onClick = {
                                        languageCode = "en"
                                        sharedPrefs.edit().putString("languageCode", "en").apply()
                                        showLanguageMenu = false
                                    }
                                )
                            }
                        }
                    }
                )

                // Background/Theme selection row
                var showThemeMenu by remember { mutableStateOf(false) }
                val themeLabel = when (backgroundTheme) {
                    "light" -> if (isEnglish) "Light Mode ☀️" else "Modo Claro ☀️"
                    "dark" -> if (isEnglish) "Dark Mode 🌙" else "Modo Oscuro 🌙"
                    else -> if (isEnglish) "Dynamic 🌀" else "Dinámico 🌀"
                }
                SettingsOptionRow(
                    icon = "🎨",
                    title = if (isEnglish) "Background Theme" else "Fondo de Pantalla",
                    description = if (isEnglish) "Set default background style" else "Estilo del fondo de pantalla",
                    control = {
                        Box {
                            TextButton(
                                onClick = { showThemeMenu = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                            ) {
                                Text(
                                    text = themeLabel,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            DropdownMenu(
                                expanded = showThemeMenu,
                                onDismissRequest = { showThemeMenu = false },
                                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (isEnglish) "Dynamic 🌀" else "Dinámico 🌀") },
                                    onClick = {
                                        backgroundTheme = "dynamic"
                                        sharedPrefs.edit().putString("backgroundTheme", "dynamic").apply()
                                        showThemeMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isEnglish) "Light Mode ☀️" else "Modo Claro ☀️") },
                                    onClick = {
                                        backgroundTheme = "light"
                                        sharedPrefs.edit().putString("backgroundTheme", "light").apply()
                                        showThemeMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isEnglish) "Dark Mode 🌙" else "Modo Oscuro 🌙") },
                                    onClick = {
                                        backgroundTheme = "dark"
                                        sharedPrefs.edit().putString("backgroundTheme", "dark").apply()
                                        showThemeMenu = false
                                    }
                                )
                            }
                        }
                    }
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                // Section: Time Formatting
                SettingsSectionHeader(title = if (isEnglish) "Time & Date" else "Fecha y Hora")

                // 24h format switch
                SettingsOptionRow(
                    icon = "⏱️",
                    title = if (isEnglish) "24-Hour Format" else "Formato 24 Horas",
                    description = if (isEnglish) "Use 24h clock instead of AM/PM" else "Usa formato militar en vez de AM/PM",
                    control = {
                        Switch(
                            checked = timeFormat24h,
                            onCheckedChange = { checked ->
                                timeFormat24h = checked
                                sharedPrefs.edit().putBoolean("timeFormat24h", checked).apply()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color.White.copy(alpha = 0.4f),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.Black.copy(alpha = 0.2f)
                            )
                        )
                    }
                )

                // Show Seconds switch
                SettingsOptionRow(
                    icon = "⏳",
                    title = if (isEnglish) "Show Seconds" else "Mostrar Segundos",
                    description = if (isEnglish) "Display seconds in clocks" else "Muestra los segundos en los relojes",
                    control = {
                        Switch(
                            checked = showSeconds,
                            onCheckedChange = { checked ->
                                showSeconds = checked
                                sharedPrefs.edit().putBoolean("showSeconds", checked).apply()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color.White.copy(alpha = 0.4f),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.Black.copy(alpha = 0.2f)
                            )
                        )
                    }
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                // Section: Screensaver Options
                SettingsSectionHeader(title = if (isEnglish) "Screensaver" else "Protector de Pantalla")

                // Keep screen on switch
                SettingsOptionRow(
                    icon = "💡",
                    title = if (isEnglish) "Keep Screen On" else "Mantener Pantalla Activa",
                    description = if (isEnglish) "Prevent screen timeout during screensaver" else "Evita que la pantalla se apague",
                    control = {
                        Switch(
                            checked = screensaverKeepScreenOn,
                            onCheckedChange = { checked ->
                                screensaverKeepScreenOn = checked
                                sharedPrefs.edit().putBoolean("screensaverKeepScreenOn", checked).apply()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color.White.copy(alpha = 0.4f),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.Black.copy(alpha = 0.2f)
                            )
                        )
                    }
                )

                // Grid Locator switch
                SettingsOptionRow(
                    icon = "📡",
                    title = if (isEnglish) "Grid Locator" else "Grid Locator",
                    description = if (isEnglish) {
                        if (lastGridLocator.isNotEmpty()) "Show your location grid ($lastGridLocator)" else "Show your location grid on screensaver"
                    } else {
                        if (lastGridLocator.isNotEmpty()) "Muestra el grid de tu ubicación ($lastGridLocator)" else "Muestra el grid de tu ubicación en el salvapantallas"
                    },
                    control = {
                        Switch(
                            checked = showGridLocator,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                                        context,
                                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                    
                                    if (hasPermission) {
                                        showGridLocator = true
                                        sharedPrefs.edit().putBoolean("showGridLocator", true).apply()
                                        com.benjaww.worldclockapp.LocationHelper.updateGridLocator(context) { locator ->
                                            lastGridLocator = locator
                                        }
                                    } else {
                                        locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                } else {
                                    showGridLocator = false
                                    sharedPrefs.edit().putBoolean("showGridLocator", false).apply()
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color.White.copy(alpha = 0.4f),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.Black.copy(alpha = 0.2f)
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White.copy(alpha = 0.9f)
    )
}

@Composable
fun SettingsOptionRow(
    icon: String,
    title: String,
    description: String,
    control: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon/Emoji container
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.15f))
                .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = icon, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Label Column
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = description,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f),
                lineHeight = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Control item
        control()
    }
}
