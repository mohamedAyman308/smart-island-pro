package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerItem
import com.example.data.model.PrayerSettings
import com.example.data.model.PrayerTimesUiData
import com.example.data.model.PrayerType
import com.example.data.repository.PrayerScheduleSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.prayerDataStore by preferencesDataStore(name = "smart_island_prayer")

class PrayerStorage(private val context: Context) {

    private object Keys {
        val METHOD_ID = intPreferencesKey("prayer_method_id")
        val NOTIFY_AT_TIME = booleanPreferencesKey("prayer_notify_at_time")
        val NOTIFY_TEN_BEFORE = booleanPreferencesKey("prayer_notify_ten_before")
        val ENABLED_PRAYERS = stringSetPreferencesKey("prayer_enabled_set")

        val CACHED_LOCATION_NAME = stringPreferencesKey("prayer_cached_loc")
        val CACHED_COUNTRY_NAME = stringPreferencesKey("prayer_cached_country")
        val CACHED_TZ = stringPreferencesKey("prayer_cached_tz")
        val CACHED_METHOD_ID = intPreferencesKey("prayer_cached_method")
        val CACHED_GREGORIAN = stringPreferencesKey("prayer_cached_gregorian")
        val CACHED_SUNRISE = stringPreferencesKey("prayer_cached_sunrise")
        val CACHED_HIJRI_JSON = stringPreferencesKey("prayer_cached_hijri")
        val CACHED_TODAY_JSON = stringPreferencesKey("prayer_cached_today")
        val CACHED_TOMORROW_FAJR_MS = longPreferencesKey("prayer_cached_tomorrow_fajr_ms")
        val CACHED_TOMORROW_FAJR_24 = stringPreferencesKey("prayer_cached_tomorrow_fajr_24")
        val CACHED_TOMORROW_FAJR_DISPLAY = stringPreferencesKey("prayer_cached_tomorrow_fajr_display")
        val CACHED_QIBLA_DEG = doublePreferencesKey("prayer_cached_qibla")
        val CACHED_LAT = doublePreferencesKey("prayer_cached_lat")
        val CACHED_LON = doublePreferencesKey("prayer_cached_lon")
        val CACHED_UPDATED_MS = longPreferencesKey("prayer_cached_updated")
    }

    val prayerSettingsFlow: Flow<PrayerSettings> = context.prayerDataStore.data.map { prefs ->
        val method = PrayerCalculationMethod.fromApiId(prefs[Keys.METHOD_ID] ?: PrayerCalculationMethod.UMM_AL_QURA.apiId)
        val enabledRaw = prefs[Keys.ENABLED_PRAYERS]
        val enabledSet = if (enabledRaw == null) {
            PrayerType.entries.toSet()
        } else {
            enabledRaw.mapNotNull { name -> runCatching { PrayerType.valueOf(name) }.getOrNull() }.toSet()
        }
        PrayerSettings(
            calculationMethod = method,
            notifyAtPrayerTime = prefs[Keys.NOTIFY_AT_TIME] ?: true,
            notifyTenMinutesBefore = prefs[Keys.NOTIFY_TEN_BEFORE] ?: true,
            enabledPrayers = enabledSet,
        )
    }

    suspend fun saveMethod(method: PrayerCalculationMethod) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.METHOD_ID] = method.apiId
        }
    }

    suspend fun setNotifyAtPrayerTime(enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.NOTIFY_AT_TIME] = enabled
        }
    }

    suspend fun setNotifyTenMinutesBefore(enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.NOTIFY_TEN_BEFORE] = enabled
        }
    }

    suspend fun saveEnabledPrayers(enabled: Set<PrayerType>) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.ENABLED_PRAYERS] = enabled.map { it.name }.toSet()
        }
    }

    suspend fun saveCachedSchedule(snapshot: PrayerScheduleSnapshot) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.CACHED_LOCATION_NAME] = snapshot.locationName
            prefs[Keys.CACHED_COUNTRY_NAME] = snapshot.countryName
            prefs[Keys.CACHED_TZ] = snapshot.timezoneId
            prefs[Keys.CACHED_METHOD_ID] = snapshot.method.apiId
            prefs[Keys.CACHED_GREGORIAN] = snapshot.gregorianDateDisplay
            prefs[Keys.CACHED_SUNRISE] = snapshot.sunriseDisplay
            prefs[Keys.CACHED_HIJRI_JSON] = JSONObject().apply {
                put("day", snapshot.hijriDate.day)
                put("monthNumber", snapshot.hijriDate.monthNumber)
                put("monthEn", snapshot.hijriDate.monthEn)
                put("monthAr", snapshot.hijriDate.monthAr)
                put("year", snapshot.hijriDate.year)
                put("weekdayEn", snapshot.hijriDate.weekdayEn)
                put("weekdayAr", snapshot.hijriDate.weekdayAr)
            }.toString()

            val prayersArray = JSONArray()
            snapshot.todayPrayers.forEach { p ->
                prayersArray.put(
                    JSONObject().apply {
                        put("type", p.type.name)
                        put("time24", p.time24)
                        put("timeDisplay", p.timeDisplay)
                        put("triggerAtMillis", p.triggerAtMillis)
                    }
                )
            }
            prefs[Keys.CACHED_TODAY_JSON] = prayersArray.toString()
            prefs[Keys.CACHED_TOMORROW_FAJR_MS] = snapshot.tomorrowFajr.triggerAtMillis
            prefs[Keys.CACHED_TOMORROW_FAJR_24] = snapshot.tomorrowFajr.time24
            prefs[Keys.CACHED_TOMORROW_FAJR_DISPLAY] = snapshot.tomorrowFajr.timeDisplay
            prefs[Keys.CACHED_QIBLA_DEG] = snapshot.qiblaBearingDeg
            prefs[Keys.CACHED_LAT] = snapshot.latitude
            prefs[Keys.CACHED_LON] = snapshot.longitude
            prefs[Keys.CACHED_UPDATED_MS] = snapshot.updatedAtMillis
        }
    }

    suspend fun loadCachedSchedule(): PrayerScheduleSnapshot? {
        val prefs = context.prayerDataStore.data.first()
        val todayRaw = prefs[Keys.CACHED_TODAY_JSON] ?: return null
        val hijriRaw = prefs[Keys.CACHED_HIJRI_JSON] ?: return null
        val tomorrowFajrMs = prefs[Keys.CACHED_TOMORROW_FAJR_MS] ?: return null
        return runCatching {
            val hj = JSONObject(hijriRaw)
            val hijri = HijriDateInfo(
                day = hj.optString("day"),
                monthNumber = hj.optInt("monthNumber", 1),
                monthEn = hj.optString("monthEn"),
                monthAr = hj.optString("monthAr"),
                year = hj.optString("year"),
                weekdayEn = hj.optString("weekdayEn"),
                weekdayAr = hj.optString("weekdayAr"),
            )
            val arr = JSONArray(todayRaw)
            val todayPrayers = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        PrayerItem(
                            type = PrayerType.valueOf(obj.getString("type")),
                            time24 = obj.getString("time24"),
                            timeDisplay = obj.getString("timeDisplay"),
                            triggerAtMillis = obj.getLong("triggerAtMillis"),
                        )
                    )
                }
            }
            if (todayPrayers.size < 5) return@runCatching null
            val tomorrowFajr = PrayerItem(
                type = PrayerType.FAJR,
                time24 = prefs[Keys.CACHED_TOMORROW_FAJR_24].orEmpty(),
                timeDisplay = prefs[Keys.CACHED_TOMORROW_FAJR_DISPLAY].orEmpty(),
                triggerAtMillis = tomorrowFajrMs,
            )
            PrayerScheduleSnapshot(
                locationName = prefs[Keys.CACHED_LOCATION_NAME].orEmpty(),
                countryName = prefs[Keys.CACHED_COUNTRY_NAME].orEmpty(),
                timezoneId = prefs[Keys.CACHED_TZ].orEmpty(),
                method = PrayerCalculationMethod.fromApiId(
                    prefs[Keys.CACHED_METHOD_ID] ?: PrayerCalculationMethod.UMM_AL_QURA.apiId
                ),
                gregorianDateDisplay = prefs[Keys.CACHED_GREGORIAN].orEmpty(),
                hijriDate = hijri,
                sunriseDisplay = prefs[Keys.CACHED_SUNRISE].orEmpty(),
                todayPrayers = todayPrayers,
                tomorrowFajr = tomorrowFajr,
                qiblaBearingDeg = prefs[Keys.CACHED_QIBLA_DEG] ?: 0.0,
                latitude = prefs[Keys.CACHED_LAT] ?: 0.0,
                longitude = prefs[Keys.CACHED_LON] ?: 0.0,
                updatedAtMillis = prefs[Keys.CACHED_UPDATED_MS] ?: 0L,
            )
        }.getOrNull()
    }
}
