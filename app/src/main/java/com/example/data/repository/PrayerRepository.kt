package com.example.data.repository

import android.content.Context
import android.location.Geocoder
import android.os.Build
import android.text.format.DateFormat
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerItem
import com.example.data.model.PrayerTimesUiData
import com.example.data.model.PrayerType
import com.example.data.remote.AlAdhanDayData
import com.example.data.remote.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class PrayerScheduleSnapshot(
    val locationName: String,
    val countryName: String,
    val timezoneId: String,
    val method: PrayerCalculationMethod,
    val gregorianDateDisplay: String,
    val hijriDate: HijriDateInfo,
    val sunriseDisplay: String,
    val todayPrayers: List<PrayerItem>,
    val tomorrowFajr: PrayerItem,
    val qiblaBearingDeg: Double,
    val latitude: Double,
    val longitude: Double,
    val updatedAtMillis: Long,
) {
    fun toUiData(nowMillis: Long = System.currentTimeMillis()): PrayerTimesUiData {
        val nextToday = todayPrayers.firstOrNull { it.triggerAtMillis > nowMillis }
        val next = nextToday ?: tomorrowFajr
        val updatedPrayers = todayPrayers.map { item ->
            item.copy(isNext = nextToday?.type == item.type)
        }
        val prevMillis = if (nextToday != null) {
            val idx = todayPrayers.indexOfFirst { it.type == nextToday.type }
            if (idx > 0) todayPrayers[idx - 1].triggerAtMillis else dayStartMillis(nowMillis, timezoneId)
        } else {
            todayPrayers.lastOrNull()?.triggerAtMillis ?: nowMillis
        }
        val windowDuration = (next.triggerAtMillis - prevMillis).coerceAtLeast(1_000L)
        val remaining = (next.triggerAtMillis - nowMillis).coerceAtLeast(0L)

        return PrayerTimesUiData(
            locationName = locationName,
            countryName = countryName,
            timezoneId = timezoneId,
            method = method,
            gregorianDateDisplay = gregorianDateDisplay,
            hijriDate = hijriDate,
            sunriseDisplay = sunriseDisplay,
            prayers = updatedPrayers,
            nextPrayer = next,
            timeUntilNextMs = remaining,
            currentWindowDurationMs = windowDuration,
            qiblaBearingDeg = qiblaBearingDeg,
            latitude = latitude,
            longitude = longitude,
            updatedAtMillis = updatedAtMillis,
        )
    }

    private fun dayStartMillis(nowMillis: Long, tzId: String): Long {
        val tz = runCatching { TimeZone.getTimeZone(tzId) }.getOrDefault(TimeZone.getDefault())
        return Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

class PrayerRepository(private val context: Context) {

    suspend fun fetchPrayerTimes(
        latitude: Double,
        longitude: Double,
        method: PrayerCalculationMethod,
        explicitCity: String? = null,
        explicitCountry: String? = null,
        languageCode: String = "en",
    ): Result<PrayerScheduleSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val deviceTz = TimeZone.getDefault()
            val tzId = deviceTz.id
            val todayCal = Calendar.getInstance(deviceTz)
            val tomorrowCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }

            val pathFmt = SimpleDateFormat("dd-MM-yyyy", Locale.US).apply {
                timeZone = deviceTz
            }
            val todayPath = pathFmt.format(todayCal.time)
            val tomorrowPath = pathFmt.format(tomorrowCal.time)

            val todayResp = NetworkClient.prayerApi.getTimings(
                dateDdMmYyyy = todayPath,
                latitude = latitude,
                longitude = longitude,
                method = method.apiId,
                timezoneString = tzId,
            )
            val todayData = todayResp.data ?: error("Empty prayer timings response from AlAdhan")

            val resolvedTzId = todayData.meta?.timezone?.takeIf { it.isNotBlank() } ?: tzId
            val resolvedTz = TimeZone.getTimeZone(resolvedTzId)

            val tomorrowResp = runCatching {
                NetworkClient.prayerApi.getTimings(
                    dateDdMmYyyy = tomorrowPath,
                    latitude = latitude,
                    longitude = longitude,
                    method = method.apiId,
                    timezoneString = resolvedTzId,
                )
            }.getOrNull()

            val todayPrayers = parseFivePrayers(todayData, todayCal, resolvedTz)
            val tomorrowFajr = tomorrowResp?.data?.let { data ->
                parseSinglePrayer(
                    type = PrayerType.FAJR,
                    rawTime = data.timings?.fajr.orEmpty(),
                    dayCal = tomorrowCal,
                    tz = resolvedTz,
                )
            } ?: todayPrayers.first().let {
                it.copy(triggerAtMillis = it.triggerAtMillis + 24 * 60 * 60_000L)
            }

            val resolvedPlace = if (!explicitCity.isNullOrBlank()) {
                explicitCity to explicitCountry.orEmpty()
            } else {
                reverseGeocodeCity(latitude, longitude, languageCode)
            }

            val hijriDto = todayData.date?.hijri
            val hijri = HijriDateInfo(
                day = hijriDto?.day.orEmpty().ifBlank { "--" },
                monthNumber = hijriDto?.month?.number ?: 1,
                monthEn = hijriDto?.month?.en.orEmpty(),
                monthAr = hijriDto?.month?.ar.orEmpty(),
                year = hijriDto?.year.orEmpty(),
                weekdayEn = hijriDto?.weekday?.en.orEmpty(),
                weekdayAr = hijriDto?.weekday?.ar.orEmpty(),
            )

            val gregorianFmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.forLanguageTag(languageCode)).apply {
                timeZone = resolvedTz
            }
            val gregorianDisplay = gregorianFmt.format(todayCal.time)
            val sunriseFormatted = formatPrayerTimeDisplay(
                cleanTime24(todayData.timings?.sunrise.orEmpty()),
                resolvedTz,
                languageCode,
            )

            PrayerScheduleSnapshot(
                locationName = resolvedPlace.first,
                countryName = resolvedPlace.second,
                timezoneId = resolvedTzId,
                method = method,
                gregorianDateDisplay = gregorianDisplay,
                hijriDate = hijri,
                sunriseDisplay = sunriseFormatted,
                todayPrayers = todayPrayers,
                tomorrowFajr = tomorrowFajr,
                qiblaBearingDeg = computeQiblaBearing(latitude, longitude),
                latitude = latitude,
                longitude = longitude,
                updatedAtMillis = System.currentTimeMillis(),
            )
        }
    }

    private fun parseFivePrayers(
        data: AlAdhanDayData,
        dayCal: Calendar,
        tz: TimeZone,
    ): List<PrayerItem> {
        val timings = data.timings ?: error("Missing prayer timings block")
        return listOf(
            parseSinglePrayer(PrayerType.FAJR, timings.fajr, dayCal, tz),
            parseSinglePrayer(PrayerType.DHUHR, timings.dhuhr, dayCal, tz),
            parseSinglePrayer(PrayerType.ASR, timings.asr, dayCal, tz),
            parseSinglePrayer(PrayerType.MAGHRIB, timings.maghrib, dayCal, tz),
            parseSinglePrayer(PrayerType.ISHA, timings.isha, dayCal, tz),
        )
    }

    private fun parseSinglePrayer(
        type: PrayerType,
        rawTime: String,
        dayCal: Calendar,
        tz: TimeZone,
    ): PrayerItem {
        val clean24 = cleanTime24(rawTime)
        val parts = clean24.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 0
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, dayCal.get(Calendar.YEAR))
            set(Calendar.MONTH, dayCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, dayCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val display = formatCalendarTime(cal, tz)
        return PrayerItem(
            type = type,
            time24 = String.format(Locale.US, "%02d:%02d", hour, minute),
            timeDisplay = display,
            triggerAtMillis = cal.timeInMillis,
        )
    }

    private fun cleanTime24(raw: String): String {
        val trimmed = raw.substringBefore(" ").trim()
        val match = Regex("""(\d{1,2}):(\d{2})""").find(trimmed)
        return if (match != null) {
            val h = match.groupValues[1].padStart(2, '0')
            val m = match.groupValues[2].padStart(2, '0')
            "$h:$m"
        } else {
            "00:00"
        }
    }

    private fun formatPrayerTimeDisplay(clean24: String, tz: TimeZone, languageCode: String): String {
        val parts = clean24.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
        }
        return formatCalendarTime(cal, tz, languageCode)
    }

    private fun formatCalendarTime(
        cal: Calendar,
        tz: TimeZone,
        languageCode: String = Locale.getDefault().language,
    ): String {
        val use24Hour = DateFormat.is24HourFormat(context)
        val pattern = if (use24Hour) "HH:mm" else "h:mm a"
        return SimpleDateFormat(pattern, Locale.forLanguageTag(languageCode)).apply {
            timeZone = tz
        }.format(cal.time)
    }

    private suspend fun reverseGeocodeCity(
        lat: Double,
        lon: Double,
        languageCode: String,
    ): Pair<String, String> {
        if (!Geocoder.isPresent()) {
            return String.format(Locale.US, "%.2f, %.2f", lat, lon) to ""
        }
        val geocoder = Geocoder(context, Locale.forLanguageTag(languageCode))
        val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3_000L) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(list: MutableList<android.location.Address>) {
                            if (cont.isActive) cont.resume(list)
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(emptyList())
                        }
                    })
                }
            }.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            runCatching { geocoder.getFromLocation(lat, lon, 1).orEmpty() }.getOrDefault(emptyList())
        }
        val addr = addresses.firstOrNull()
        val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
            ?: String.format(Locale.US, "%.2f, %.2f", lat, lon)
        val country = addr?.countryName.orEmpty()
        return city to country
    }

    companion object {
        private const val KAABA_LAT_RAD = 21.422487 * Math.PI / 180.0
        private const val KAABA_LON_RAD = 39.826206 * Math.PI / 180.0

        /**
         * Computes true Qibla clockwise bearing in degrees (0..360, where 0 = North, 90 = East)
         * using spherical great-circle formula toward Al-Masjid al-Haram, Makkah.
         */
        fun computeQiblaBearing(latitude: Double, longitude: Double): Double {
            val phi = Math.toRadians(latitude)
            val lambda = Math.toRadians(longitude)
            val deltaLambda = KAABA_LON_RAD - lambda
            val y = sin(deltaLambda)
            val x = cos(phi) * tan(KAABA_LAT_RAD) - sin(phi) * cos(deltaLambda)
            val deg = Math.toDegrees(atan2(y, x))
            return (deg + 360.0) % 360.0
        }
    }
}
