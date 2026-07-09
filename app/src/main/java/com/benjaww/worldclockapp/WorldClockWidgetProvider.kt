package com.benjaww.worldclockapp

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class WorldClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences("WorldClockWidgetPrefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for (appWidgetId in appWidgetIds) {
            editor.remove("widget_$appWidgetId")
        }
        editor.apply()
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = context.getSharedPreferences("WorldClockWidgetPrefs", Context.MODE_PRIVATE)
            val zoneId = prefs.getString("widget_$appWidgetId", "America/Argentina/Buenos_Aires") ?: "America/Argentina/Buenos_Aires"
            
            val languageCode = context.getSharedPreferences("WorldClockPrefs", Context.MODE_PRIVATE).getString("languageCode", "es") ?: "es"
            val country = TimezoneRepository.getCountries(languageCode).find { it.zoneId == zoneId } ?: TimezoneRepository.getCountries(languageCode)[0]

            val appPrefs = context.getSharedPreferences("WorldClockPrefs", Context.MODE_PRIVATE)
            val timeFormat24h = appPrefs.getBoolean("timeFormat24h", true)
            val showSeconds = appPrefs.getBoolean("showSeconds", false)
            val format = when {
                timeFormat24h && showSeconds -> "HH:mm:ss"
                timeFormat24h && !showSeconds -> "HH:mm"
                !timeFormat24h && showSeconds -> "hh:mm:ss a"
                else -> "hh:mm a"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            views.setTextViewText(R.id.widget_country_city, "${country.flag} ${country.city}")
            views.setString(R.id.widget_clock, "setTimeZone", zoneId)
            views.setCharSequence(R.id.widget_clock, "setFormat12Hour", format)
            views.setCharSequence(R.id.widget_clock, "setFormat24Hour", format)

            // Intent to open app when clicked
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_clock, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
