package com.example.sovenok.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

private val Context.localeDataStore by preferencesDataStore(name = "locale_prefs")

object LocaleManager {
    enum class Language(val code: String, val titleRu: String, val titleBe: String) {
        RU("ru", "Русский", "Руская"),
        BE("be", "Белорусский", "Беларуская");

        fun getTitle(): String = when (this) {
            RU -> titleRu
            BE -> titleBe
        }
    }

    private val KEY_LANG = stringPreferencesKey("app_language")

    fun getLanguageFlow(context: Context): Flow<Language> {
        return context.localeDataStore.data.map { prefs ->
            val code = prefs[KEY_LANG] ?: "ru"
            Language.values().find { it.code == code } ?: Language.RU
        }
    }

    suspend fun setLanguage(context: Context, lang: Language) {
        context.localeDataStore.edit { it[KEY_LANG] = lang.code }
    }

    private val sectionUiLanguages = mutableMapOf<String, MutableStateFlow<Language>>()
    
    private val sectionPdfLanguages = mutableMapOf<String, MutableStateFlow<Language>>()

    fun getSectionUiLanguage(categoryId: String): MutableStateFlow<Language> {
        return sectionUiLanguages.getOrPut(categoryId) { MutableStateFlow(Language.BE) }
    }

    fun getSectionPdfLanguage(categoryId: String): MutableStateFlow<Language> {
        return sectionPdfLanguages.getOrPut(categoryId) { MutableStateFlow(Language.BE) }
    }

    suspend fun loadSectionLanguage(context: Context, categoryId: String) {
        val key = stringPreferencesKey("section_ui_lang_$categoryId")
        context.localeDataStore.data.map { prefs ->
            prefs[key] ?: "be"
        }.collect { code ->
            getSectionUiLanguage(categoryId).value = Language.values().find { it.code == code } ?: Language.BE
        }
    }

    suspend fun setSectionUiLanguage(context: Context, categoryId: String, lang: Language) {
        getSectionUiLanguage(categoryId).value = lang
        val key = stringPreferencesKey("section_ui_lang_$categoryId")
        context.localeDataStore.edit { it[key] = lang.code }
    }

    suspend fun setSectionPdfLanguage(context: Context, categoryId: String, lang: Language) {
        getSectionPdfLanguage(categoryId).value = lang
        val key = stringPreferencesKey("section_pdf_lang_$categoryId")
        context.localeDataStore.edit { it[key] = lang.code }
    }
}
