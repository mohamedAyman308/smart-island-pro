package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.FavoriteTeam
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.footballFavsDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_island_football_favs")

class FootballFavoritesStorage(private val context: Context) {

    private object Keys {
        val FAVORITE_TEAMS_JSON = stringPreferencesKey("favorite_teams_json")
    }

    val favoriteTeamsFlow: Flow<List<FavoriteTeam>> = context.footballFavsDataStore.data.map { prefs ->
        parseTeams(prefs[Keys.FAVORITE_TEAMS_JSON])
    }

    suspend fun saveFavoriteTeams(items: List<FavoriteTeam>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("shortName", item.shortName)
                    put("logoUrl", item.logoUrl ?: "")
                    put("leagueSlug", item.leagueSlug)
                    put("leagueName", item.leagueName)
                }
            )
        }
        context.footballFavsDataStore.edit { it[Keys.FAVORITE_TEAMS_JSON] = arr.toString() }
    }

    private fun parseTeams(raw: String?): List<FavoriteTeam> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        add(
                            FavoriteTeam(
                                id = id,
                                name = name,
                                shortName = obj.optString("shortName").ifBlank { name.take(3).uppercase() },
                                logoUrl = obj.optString("logoUrl").takeIf { it.isNotBlank() },
                                leagueSlug = obj.optString("leagueSlug").ifBlank { "all" },
                                leagueName = obj.optString("leagueName").ifBlank { "Worldwide" },
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}
