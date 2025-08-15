package com.alexaded.easylang.core.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object UserPrefs {
    private lateinit var store: DataStore<Preferences>

    /** Call once from Application.onCreate() */
    fun init(appContext: Context) {
        if (::store.isInitialized) return
        store = PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { appContext.preferencesDataStoreFile("user_prefs") }
        )
    }

    private val KEY_LANG_CODE = stringPreferencesKey("lang_code")
    private val KEY_LANG_NAME = stringPreferencesKey("lang_name")

    val language: Flow<Pair<String, String>>
        get() = store.data.map { p ->
            (p[KEY_LANG_CODE] ?: "en") to (p[KEY_LANG_NAME] ?: "English")
        }

    suspend fun setLanguage(code: String, name: String) {
        store.edit {
            it[KEY_LANG_CODE] = code
            it[KEY_LANG_NAME] = name
        }
    }
}
