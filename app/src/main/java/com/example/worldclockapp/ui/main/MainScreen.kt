package com.example.worldclockapp.ui.main

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.worldclockapp.CountryTimezone
import com.example.worldclockapp.TimeOfDay
import com.example.worldclockapp.TimezoneRepository
import com.example.worldclockapp.data.DefaultDataRepository
import com.example.worldclockapp.theme.WorldClockAppTheme
import kotlinx.coroutines.delay
import java.time.ZonedDateTime

@Composable
fun MainScreen(
  onItemClick: (NavKey) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(DefaultDataRepository()) },
) {
  WorldClockMainContent(modifier)
}

@Composable
fun WorldClockMainContent(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("WorldClockPrefs", android.content.Context.MODE_PRIVATE) }
    
    val defaultZoneId = "America/Argentina/Buenos_Aires"
    var selectedCountryZoneId by remember { 
        mutableStateOf(sharedPrefs.getString("selectedZoneId", defaultZoneId) ?: defaultZoneId)
    }
    var pinnedIds by remember { 
        mutableStateOf(sharedPrefs.getString("pinnedIds", "Asia/Tokyo,Europe/London,America/New_York") ?: "Asia/Tokyo,Europe/London,America/New_York")
    }

    LaunchedEffect(selectedCountryZoneId) {
        sharedPrefs.edit().putString("selectedZoneId", selectedCountryZoneId).apply()
    }
    LaunchedEffect(pinnedIds) {
        sharedPrefs.edit().putString("pinnedIds", pinnedIds).apply()
    }
    
    var isAppLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isAppLoaded = true
    }
    
    val startupAlpha by animateFloatAsState(
        targetValue = if (isAppLoaded) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing),
        label = "startupAlpha"
    )
    val startupOffsetY by animateFloatAsState(
        targetValue = if (isAppLoaded) 0f else 60f,
        animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing),
        label = "startupOffsetY"
    )
    var showSearchDialog by remember { mutableStateOf(false) }
    var ticker by remember { mutableStateOf(System.currentTimeMillis()) }

    // Update ticker every 500ms
    LaunchedEffect(Unit) {
        while (true) {
            delay(500L)
            ticker = System.currentTimeMillis()
        }
    }

    val selectedCountry = remember(selectedCountryZoneId) {
        TimezoneRepository.countries.find { it.zoneId == selectedCountryZoneId } ?: TimezoneRepository.countries[0]
    }

    val currentTime = remember(ticker, selectedCountry) {
        TimezoneRepository.getLocalTimeForZone(selectedCountry.zoneId)
    }

    val timeOfDay = remember(currentTime) {
        TimezoneRepository.getTimeOfDay(currentTime)
    }

    // Gradient background color scheme based on time of day
    val gradientColors = when (timeOfDay) {
        TimeOfDay.MORNING -> listOf(Color(0xFFF3C68F), Color(0xFFEDF5FA)) // Warm sunrise (less saturated)
        TimeOfDay.AFTERNOON -> listOf(Color(0xFF73BFE3), Color(0xFFFDF9DF)) // Sky Blue (less saturated)
        TimeOfDay.EVENING -> listOf(Color(0xFF8A5A96), Color(0xFFDCA18D)) // Sunset Twilight (less saturated)
        TimeOfDay.NIGHT -> listOf(Color(0xFF18222E), Color(0xFF2A3442), Color(0xFF51657A)) // Cosmic Dark (less saturated)
    }

    val color1 by animateColorAsState(targetValue = gradientColors[0], animationSpec = tween(1000), label = "c1")
    val color2 by animateColorAsState(targetValue = gradientColors[1], animationSpec = tween(1000), label = "c2")
    val color3 by animateColorAsState(
        targetValue = if (gradientColors.size > 2) gradientColors[2] else gradientColors[1],
        animationSpec = tween(1000),
        label = "c3"
    )

    val backgroundBrush = Brush.verticalGradient(listOf(color1, color2, color3))

    // Parse pinned countries
    val pinnedList = remember(pinnedIds) {
        val collator = java.text.Collator.getInstance(java.util.Locale("es", "ES"))
        if (pinnedIds.isBlank()) emptyList()
        else pinnedIds.split(",").mapNotNull { id ->
            TimezoneRepository.countries.find { it.zoneId == id }
        }.sortedWith { a, b -> collator.compare(a.country, b.country) }
    }

    val isPinned = pinnedList.contains(selectedCountry)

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
                .graphicsLayer {
                    alpha = startupAlpha
                    translationY = startupOffsetY
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Header
            Text(
                text = "Reloj Mundial",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )

            // Main Clock Container (Glassmorphic look)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                AnimatedContent(
                    targetState = selectedCountry,
                    transitionSpec = {
                        (slideInVertically(animationSpec = tween(500)) { height -> height } + fadeIn(animationSpec = tween(500))) togetherWith 
                        (slideOutVertically(animationSpec = tween(500)) { height -> -height } + fadeOut(animationSpec = tween(500)))
                    },
                    label = "country_transition"
                ) { targetCountry ->
                    // Leer ticker aquí fuerza a recomponer cada medio segundo (hace que el reloj avance)
                    val currentTick = ticker
                    val targetTime = TimezoneRepository.getLocalTimeForZone(targetCountry.zoneId)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Country Details
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = targetCountry.flag,
                                fontSize = 32.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = targetCountry.city,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = targetCountry.country,
                                    fontSize = 16.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Digital Clock Display
                        val timeParts = TimezoneRepository.formatTime(targetTime).split(":")
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${timeParts[0]}:${timeParts[1]}",
                                fontSize = 72.sp,
                                fontWeight = FontWeight.Light,
                                color = Color.White,
                                lineHeight = 72.sp
                            )
                            Text(
                                text = ":${timeParts[2]}",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Light,
                                color = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.padding(bottom = 12.dp, start = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Date
                        Text(
                            text = TimezoneRepository.formatDate(targetTime),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Difference with local
                        Text(
                            text = TimezoneRepository.getTimeDifferenceString(targetCountry.zoneId),
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Change Country Button
                Button(
                    onClick = { showSearchDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Buscar país",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Seleccionar País", color = Color.White, fontWeight = FontWeight.Bold)
                }

                // Pin / Favorite Button
                IconButton(
                    onClick = {
                        if (isPinned) {
                            // Unpin
                            pinnedIds = pinnedList.filter { it != selectedCountry }.joinToString(",") { it.zoneId }
                        } else {
                            // Pin
                            pinnedIds = if (pinnedIds.isBlank()) selectedCountry.zoneId else "$pinnedIds,${selectedCountry.zoneId}"
                        }
                    },
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = if (isPinned) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Guardar país",
                        tint = if (isPinned) Color(0xFFFF4081) else Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Pinned Countries Section
            if (pinnedList.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Países Guardados",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    pinnedList.forEach { country ->
                        val localTime = remember(ticker) {
                            TimezoneRepository.getLocalTimeForZone(country.zoneId)
                        }
                        val formattedLocalTime = TimezoneRepository.formatTime(localTime).substring(0, 5) // HH:mm
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    selectedCountryZoneId = country.zoneId
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = country.flag,
                                    fontSize = 28.sp,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = country.city,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = TimezoneRepository.getTimeDifferenceString(country.zoneId),
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                Text(
                                    text = formattedLocalTime,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                IconButton(
                                    onClick = {
                                        // Unpin
                                        pinnedIds = pinnedList.filter { it != country }.joinToString(",") { it.zoneId }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Quitar",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Desarrollado por @benj4.ww",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }

        // Search Dialog
        if (showSearchDialog) {
            Dialog(onDismissRequest = { showSearchDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Seleccionar País",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        var searchQuery by remember { mutableStateOf("") }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Buscar país o ciudad...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Limpiar")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        )

                        val filteredCountries = remember(searchQuery) {
                            if (searchQuery.isBlank()) {
                                TimezoneRepository.countries
                            } else {
                                TimezoneRepository.countries.filter {
                                    it.country.contains(searchQuery, ignoreCase = true) ||
                                    it.city.contains(searchQuery, ignoreCase = true)
                                }
                            }
                        }

                        if (filteredCountries.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No se encontraron resultados",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(filteredCountries) { country ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                selectedCountryZoneId = country.zoneId
                                                showSearchDialog = false
                                            }
                                            .padding(vertical = 12.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = country.flag,
                                            fontSize = 28.sp,
                                            modifier = Modifier.padding(end = 16.dp)
                                        )
                                        Column {
                                            Text(
                                                text = country.city,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = country.country,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MainScreen(data: List<String>, modifier: Modifier = Modifier) {
  Column(modifier) { data.forEach { Greeting(it) } }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(text = "Hello $name!", modifier = modifier)
}
