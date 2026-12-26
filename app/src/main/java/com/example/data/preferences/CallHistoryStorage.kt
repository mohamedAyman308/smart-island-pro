package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MissedCallRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.callDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_island_calls")

class CallHistoryStorage(private val context: Context) {

    private object Keys {
        val MISSED_CALLS_JSON = stringPreferencesKey("missed_calls_json")
    }

    val missedCallsFlow: Flow<List<MissedCallRecord>> = context.callDataStore.data.map { prefs ->
        parseMissedCalls(prefs[Keys.MISSED_CALLS_JSON])
    }

    suspend fun saveMissedCalls(items: List<MissedCallRecord>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("callerName", item.callerName ?: "")
                    put("phoneNumber", item.phoneNumber ?: "")
                    put("packageName", item.packageName)
                    put("sourceAppName", item.sourceAppName)
                    put("timestampMillis", item.timestampMillis)
                }
            )
        }
        context.callDataStore.edit { it[Keys.MISSED_CALLS_JSON] = arr.toString() }
    }

    private fun parseMissedCalls(raw: String?): List<MissedCallRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val caller = obj.optString("callerName").takeIf { it.isNotBlank() }
                    val number = obj.optString("phoneNumber").takeIf { it.isNotBlank() }
                    add(
                        MissedCallRecord(
                            id = obj.getString("id"),
                            callerName = caller,
                            phoneNumber = number,
                            packageName = obj.optString("packageName", ""),
                            sourceAppName = obj.optString("sourceAppName", ""),
                            timestampMillis = obj.getLong("timestampMillis"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
