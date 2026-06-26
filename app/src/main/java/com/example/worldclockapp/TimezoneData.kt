package com.example.worldclockapp

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CountryTimezone(
    val country: String,
    val city: String,
    val flag: String,
    val zoneId: String
)

enum class TimeOfDay {
    MORNING, AFTERNOON, EVENING, NIGHT
}

object TimezoneRepository {
    val countries: List<CountryTimezone> by lazy {
        val list = mutableListOf<CountryTimezone>()
        val isoCountries = Locale.getISOCountries()
        for (countryCode in isoCountries) {
            val locale = Locale("es", countryCode)
            val countryName = locale.displayCountry
            
            // Generar emoji de la bandera a partir del código ISO (ej. "US" -> 🇺🇸)
            val flagOffset = 0x1F1E6
            val asciiOffset = 0x41
            val firstChar = Character.codePointAt(countryCode, 0) - asciiOffset + flagOffset
            val secondChar = Character.codePointAt(countryCode, 1) - asciiOffset + flagOffset
            val flag = String(Character.toChars(firstChar)) + String(Character.toChars(secondChar))

            // Obtener zonas horarias para el país usando la API de ICU (requiere API 24+)
            val timezones = android.icu.util.TimeZone.getAvailableIDs(countryCode)
            if (timezones != null && timezones.isNotEmpty()) {
                // Tomamos la primera zona horaria principal del país
                val zoneId = timezones[0]
                // Extraer la ciudad del ID (ej. America/Buenos_Aires -> Buenos Aires)
                var city = zoneId.substringAfterLast("/").replace("_", " ")
                if (city.isEmpty() || city.contains("Etc")) {
                    city = countryName
                }
                list.add(CountryTimezone(countryName, city, flag, zoneId))
            }
        }
        val collator = java.text.Collator.getInstance(Locale("es", "ES"))
        list.sortedWith { a, b -> collator.compare(a.country, b.country) }
    }

    fun getLocalTimeForZone(zoneIdStr: String): ZonedDateTime {
        val zoneId = try {
            ZoneId.of(zoneIdStr)
        } catch (e: Exception) {
            ZoneId.systemDefault()
        }
        return ZonedDateTime.now(zoneId)
    }

    fun formatTime(zonedDateTime: ZonedDateTime): String {
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        return zonedDateTime.format(formatter)
    }

    fun formatDate(zonedDateTime: ZonedDateTime): String {
        // Formatos en español e.g., "viernes, 26 de junio"
        val formatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("es", "ES"))
        return zonedDateTime.format(formatter).replaceFirstChar { it.uppercase() }
    }

    fun getTimeDifferenceString(zoneIdStr: String): String {
        val targetZone = try { ZoneId.of(zoneIdStr) } catch (e: Exception) { ZoneId.systemDefault() }
        val systemZone = ZoneId.systemDefault()
        
        val instant = Instant.now()
        val targetOffset = targetZone.rules.getOffset(instant)
        val systemOffset = systemZone.rules.getOffset(instant)
        
        val diffInSeconds = targetOffset.totalSeconds - systemOffset.totalSeconds
        val diffInHours = diffInSeconds / 3600.0
        
        return when {
            diffInHours == 0.0 -> "Misma hora que local"
            diffInHours > 0.0 -> {
                val formattedHours = if (diffInHours % 1 == 0.0) diffInHours.toInt().toString() else String.format(Locale.US, "%.1f", diffInHours)
                "$formattedHours h adelante"
            }
            else -> {
                val absHours = -diffInHours
                val formattedHours = if (absHours % 1 == 0.0) absHours.toInt().toString() else String.format(Locale.US, "%.1f", absHours)
                "$formattedHours h atrás"
            }
        }
    }

    fun getTimeOfDay(zonedDateTime: ZonedDateTime): TimeOfDay {
        val hour = zonedDateTime.hour
        return when (hour) {
            in 6..11 -> TimeOfDay.MORNING      // 06:00 - 11:59
            in 12..17 -> TimeOfDay.AFTERNOON  // 12:00 - 17:59
            in 18..20 -> TimeOfDay.EVENING    // 18:00 - 20:59
            else -> TimeOfDay.NIGHT            // 21:00 - 05:59
        }
    }
}
