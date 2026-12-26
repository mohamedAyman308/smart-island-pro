package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.ChargingEmojiStyle
import com.example.data.model.ControlTileId
import com.example.data.model.IslandShapeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_island_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ISLAND_WIDTH_SCALE = floatPreferencesKey("island_width_scale")
        val ISLAND_TOP_OFFSET = intPreferencesKey("island_top_offset")
        val ISLAND_CLOCK_OFFSET = intPreferencesKey("island_clock_offset")
        val ISLAND_SHAPE_STYLE = stringPreferencesKey("island_shape_style")
        val CHARGING_EMOJI_STYLE = stringPreferencesKey("charging_emoji_style")
        val LOW_BATTERY_THRESHOLD = intPreferencesKey("low_battery_threshold")
        val SHOW_WHATSAPP = booleanPreferencesKey("show_whatsapp")
        val SHOW_TELEGRAM = booleanPreferencesKey("show_telegram")
        val SHOW_MESSAGING_APPS = booleanPreferencesKey("show_messaging_apps")
        val SHOW_X = booleanPreferencesKey("show_x")
        val PINNED_MATCH_ID = stringPreferencesKey("pinned_match_id")
        val SAVED_CITY = stringPreferencesKey("saved_city_name")
        val SAVED_COUNTRY = stringPreferencesKey("saved_country_name")
        val SAVED_LAT = doublePreferencesKey("saved_lat")
        val SAVED_LON = doublePreferencesKey("saved_lon")
        val CONTROL_ORDER = stringPreferencesKey("control_center_order")
        val CONTROL_HIDDEN = stringPreferencesKey("control_center_hidden")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { raw ->
            runCatching { AppThemeMode.valueOf(raw) }.getOrNull()
        } ?: AppThemeMode.DARK

        val savedOrder = decodeControlOrder(prefs[Keys.CONTROL_ORDER])
        val hiddenSet = decodeHiddenControls(prefs[Keys.CONTROL_HIDDEN])

        val savedLang = prefs[Keys.LANGUAGE]?.takeIf { it == "ar" || it == "en" } ?: "en"

        AppSettings(
            languageCode = savedLang,
            themeMode = theme,
            islandWidthScale = prefs[Keys.ISLAND_WIDTH_SCALE] ?: 1.0f,
            islandTopOffsetDp = prefs[Keys.ISLAND_TOP_OFFSET] ?: 4,
            islandClockOffsetDp = prefs[Keys.ISLAND_CLOCK_OFFSET] ?: 76,
            islandShapeStyle = prefs[Keys.ISLAND_SHAPE_STYLE]?.let { raw ->
                runCatching { IslandShapeStyle.valueOf(raw) }.getOrNull()
            } ?: IslandShapeStyle.WATER_DROP,
            chargingEmojiStyle = prefs[Keys.CHARGING_EMOJI_STYLE]?.let { raw ->
                runCatching { ChargingEmojiStyle.valueOf(raw) }.getOrNull()
            } ?: ChargingEmojiStyle.AUTO,
            lowBatteryThreshold = prefs[Keys.LOW_BATTERY_THRESHOLD] ?: 20,
            showWhatsApp = prefs[Keys.SHOW_WHATSAPP] ?: true,
            showTelegram = prefs[Keys.SHOW_TELEGRAM] ?: true,
            showMessagingApps = prefs[Keys.SHOW_MESSAGING_APPS] ?: true,
            showX = prefs[Keys.SHOW_X] ?: true,
            pinnedMatchId = prefs[Keys.PINNED_MATCH_ID],
            savedCityName = prefs[Keys.SAVED_CITY],
            savedCountryName = prefs[Keys.SAVED_COUNTRY],
            savedLat = prefs[Keys.SAVED_LAT],
            savedLon = prefs[Keys.SAVED_LON],
            controlCenterOrder = savedOrder,
            hiddenControlTiles = hiddenSet,
        )
    }

    suspend fun setLanguage(code: String) {
        val safe = if (code == "ar") "ar" else "en"
        context.dataStore.edit { it[Keys.LANGUAGE] = safe }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setIslandWidthScale(scale: Float) {
        context.dataStore.edit { it[Keys.ISLAND_WIDTH_SCALE] = scale.coerceIn(0.8f, 1.35f) }
    }

    suspend fun setIslandTopOffsetDp(offsetDp: Int) {
        context.dataStore.edit { it[Keys.ISLAND_TOP_OFFSET] = offsetDp.coerceIn(0, 48) }
    }

    suspend fun setIslandClockOffsetDp(offsetDp: Int) {
        context.dataStore.edit { it[Keys.ISLAND_CLOCK_OFFSET] = offsetDp.coerceIn(0, 220) }
    }

    suspend fun setIslandShapeStyle(style: IslandShapeStyle) {
        context.dataStore.edit { it[Keys.ISLAND_SHAPE_STYLE] = style.name }
    }

    suspend fun setChargingEmojiStyle(style: ChargingEmojiStyle) {
        context.dataStore.edit { it[Keys.CHARGING_EMOJI_STYLE] = style.name }
    }

    suspend fun setLowBatteryThreshold(threshold: Int) {
        context.dataStore.edit { it[Keys.LOW_BATTERY_THRESHOLD] = threshold.coerceIn(5, 40) }
    }

    suspend fun setShowWhatsApp(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_WHATSAPP] = enabled }
    }

    suspend fun setShowTelegram(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TELEGRAM] = enabled }
    }

    suspend fun setShowMessagingApps(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_MESSAGING_APPS] = enabled }
    }

    suspend fun setShowX(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_X] = enabled }
    }

    suspend fun setPinnedMatchId(matchId: String?) {
        context.dataStore.edit {
            if (matchId == null) it.remove(Keys.PINNED_MATCH_ID)
            else it[Keys.PINNED_MATCH_ID] = matchId
        }
    }

    suspend fun saveLocation(city: String, country: String, lat: Double, lon: Double) {
        context.dataStore.edit {
            it[Keys.SAVED_CITY] = city
            it[Keys.SAVED_COUNTRY] = country
            it[Keys.SAVED_LAT] = lat
            it[Keys.SAVED_LON] = lon
        }
    }

    suspend fun saveControlCenterOrder(order: List<ControlTileId>) {
        context.dataStore.edit {
            it[Keys.CONTROL_ORDER] = order.joinToString(",") { item -> item.name }
        }
    }

    suspend fun saveHiddenControlTiles(hidden: Set<ControlTileId>) {
        context.dataStore.edit {
            it[Keys.CONTROL_HIDDEN] = hidden.joinToString(",") { item -> item.name }
        }
    }

    suspend fun resetControlCenterLayout() {
        context.dataStore.edit {
            it.remove(Keys.CONTROL_ORDER)
            it.remove(Keys.CONTROL_HIDDEN)
        }
    }

    private fun decodeControlOrder(raw: String?): List<ControlTileId> {
        if (raw.isNullOrBlank()) return ControlTileId.DEFAULT_ORDER
        val parsed = raw.split(",")
            .mapNotNull { name -> runCatching { ControlTileId.valueOf(name.trim()) }.getOrNull() }
            .distinct()
        val missing = ControlTileId.DEFAULT_ORDER.filterNot { it in parsed }
        return parsed + missing
    }

    private fun decodeHiddenControls(raw: String?): Set<ControlTileId> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(",")
            .mapNotNull { name -> runCatching { ControlTileId.valueOf(name.trim()) }.getOrNull() }
            .toSet()
    }
}
