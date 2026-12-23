package com.example.sovenok.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collect

private val Context.localeDataStore by preferencesDataStore(name = "locale_prefs")

object LocaleManager {
    val uiLanguage = MutableStateFlow(Language.BE)
    private val KEY_LANG = stringPreferencesKey("app_language")

    enum class Language(val code: String, val titleRu: String, val titleBe: String) {
        RU("ru", "Русский", "Руская"),
        BE("be", "Белорусский", "Беларуская");

        fun getTitle(): String = when (this) {
            RU -> titleRu
            BE -> titleBe
        }
    }

    private val KEY_SECTION_LANG = stringPreferencesKey("section_language")

    suspend fun loadSectionLanguage(context: Context) {
        context.localeDataStore.data.map { prefs ->
            prefs[KEY_SECTION_LANG] ?: "be"
        }.collect { code ->
            uiLanguage.value = Language.values().find { it.code == code } ?: Language.BE
        }
    }

    suspend fun setSectionLanguage(context: Context, lang: Language) {
        uiLanguage.value = lang
        context.localeDataStore.edit { it[KEY_SECTION_LANG] = lang.code }
    }

    fun getLanguageFlow(context: Context): Flow<Language> {
        return context.localeDataStore.data.map { prefs ->
            val code = prefs[KEY_LANG] ?: "ru"
            Language.values().find { it.code == code } ?: Language.RU
        }
    }

    suspend fun setLanguage(context: Context, lang: Language) {
        context.localeDataStore.edit { prefs -> prefs[KEY_LANG] = lang.code }
    }
}
