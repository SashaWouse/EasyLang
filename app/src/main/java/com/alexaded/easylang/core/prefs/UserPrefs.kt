package com.alexaded.easylang.core.prefs

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("user_prefs")

@SuppressLint("StaticFieldLeak")
object UserPrefs {
    private lateinit var app: Context
    fun init(ctx: Context) { app = ctx.applicationContext }

    private val KEY_LANG_CODE = stringPreferencesKey("lang_code")
    private val KEY_LANG_NAME = stringPreferencesKey("lang_name")

    val language = app.dataStore.data.map { p ->
        (p[KEY_LANG_CODE] ?: "en") to (p[KEY_LANG_NAME] ?: "English")
    }

    suspend fun setLanguage(code: String, name: String) {
        app.dataStore.edit {
            it[KEY_LANG_CODE] = code
            it[KEY_LANG_NAME] = name
        }
    }
}
