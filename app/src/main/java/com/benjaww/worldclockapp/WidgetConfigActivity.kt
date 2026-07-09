package com.benjaww.worldclockapp

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.benjaww.worldclockapp.theme.WorldClockAppTheme

class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Set result CANCELED in case user backs out
        setResult(Activity.RESULT_CANCELED)
        
        val intent = intent
        val extras = intent.extras
        if (extras != null) {
            appWidgetId = extras.getInt(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
        }
        
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setContent {
            WorldClockAppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    WidgetConfigScreen(onCountrySelected = { zoneId ->
                        saveWidgetConfig(this, appWidgetId, zoneId)
                        
                        // Update widget right away
                        val appWidgetManager = AppWidgetManager.getInstance(this)
                        WorldClockWidgetProvider.updateAppWidget(this, appWidgetManager, appWidgetId)
                        
                        // Return OK
                        val resultValue = Intent()
                        resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        setResult(Activity.RESULT_OK, resultValue)
                        finish()
                    })
                }
            }
        }
    }
    
    private fun saveWidgetConfig(context: Context, appWidgetId: Int, zoneId: String) {
        val prefs = context.getSharedPreferences("WorldClockWidgetPrefs", Context.MODE_PRIVATE)
        prefs.edit().putString("widget_$appWidgetId", zoneId).apply()
    }
}

@Composable
fun WidgetConfigScreen(onCountrySelected: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val sharedPrefs = remember { context.getSharedPreferences("WorldClockPrefs", Context.MODE_PRIVATE) }
        val languageCode = sharedPrefs.getString("languageCode", "es") ?: "es"

        Text(
            text = if (languageCode == "en") "Select Country for Widget" else "Seleccionar País para el Widget",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        val countries = TimezoneRepository.getCountries(languageCode)
        
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(countries) { country ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCountrySelected(country.zoneId) }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = country.flag,
                        fontSize = 32.sp,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    Column {
                        Text(
                            text = country.city,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = country.country,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider()
            }
        }
    }
}
