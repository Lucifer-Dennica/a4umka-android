package com.example.sovenok.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.vocabDataStore by preferencesDataStore(name = "vocab_prefs")

object VocabPrefs {
    private val KEY_CONFUSING = stringPreferencesKey("confusing_words")

    suspend fun readConfusingOnce(ctx: Context): Set<String> {
        val raw = ctx.vocabDataStore.data.map { it[KEY_CONFUSING] ?: "" }.first()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    suspend fun writeConfusing(ctx: Context, set: Set<String>) {
        ctx.vocabDataStore.edit { it[KEY_CONFUSING] = set.joinToString(",") }
    }
}
