package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.smartMessagesDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_island_messages")

class SmartMessagesStorage(private val context: Context) {

    private object Keys {
        val PINNED_SENDERS = stringSetPreferencesKey("pinned_sender_keys")
    }

    val pinnedSendersFlow: Flow<Set<String>> = context.smartMessagesDataStore.data.map { prefs ->
        prefs[Keys.PINNED_SENDERS] ?: emptySet()
    }

    suspend fun togglePinSender(senderKey: String) {
        if (senderKey.isBlank()) return
        context.smartMessagesDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_SENDERS] ?: emptySet()
            prefs[Keys.PINNED_SENDERS] = if (senderKey in current) current - senderKey else current + senderKey
        }
    }
}
