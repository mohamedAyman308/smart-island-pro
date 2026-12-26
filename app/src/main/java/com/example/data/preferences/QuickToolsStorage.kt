package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.QuickReminder
import com.example.data.model.ScheduleEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.toolsDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_island_tools")

class QuickToolsStorage(private val context: Context) {

    private object Keys {
        val REMINDERS_JSON = stringPreferencesKey("reminders_json")
        val EVENTS_JSON = stringPreferencesKey("events_json")
    }

    val remindersFlow: Flow<List<QuickReminder>> = context.toolsDataStore.data.map { prefs ->
        parseReminders(prefs[Keys.REMINDERS_JSON])
    }

    val eventsFlow: Flow<List<ScheduleEvent>> = context.toolsDataStore.data.map { prefs ->
        parseEvents(prefs[Keys.EVENTS_JSON])
    }

    suspend fun saveReminders(items: List<QuickReminder>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("triggerAtMillis", item.triggerAtMillis)
                    put("triggered", item.triggered)
                }
            )
        }
        context.toolsDataStore.edit { it[Keys.REMINDERS_JSON] = arr.toString() }
    }

    suspend fun saveEvents(items: List<ScheduleEvent>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("timeLabel", item.timeLabel)
                }
            )
        }
        context.toolsDataStore.edit { it[Keys.EVENTS_JSON] = arr.toString() }
    }

    private fun parseReminders(raw: String?): List<QuickReminder> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        QuickReminder(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            triggerAtMillis = obj.getLong("triggerAtMillis"),
                            triggered = obj.optBoolean("triggered", false),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseEvents(raw: String?): List<ScheduleEvent> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        ScheduleEvent(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            timeLabel = obj.getString("timeLabel"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
