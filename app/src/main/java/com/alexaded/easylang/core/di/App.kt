package com.alexaded.easylang.core.di

import android.app.Application
import androidx.room.Room
import com.alexaded.easylang.BuildConfig
import com.alexaded.easylang.core.prefs.UserPrefs
import com.alexaded.easylang.data.local.AppDatabase
import com.alexaded.easylang.data.remote.GeminiService

class App : Application() {
    lateinit var db: AppDatabase
        private set
    lateinit var gemini: GeminiService
        private set

    override fun onCreate() {
        super.onCreate()
        db = Room.databaseBuilder(this, AppDatabase::class.java, "easylang.db").build()
        gemini = GeminiService("gemini-1.5-flash", BuildConfig.GAI_API_KEY)
        UserPrefs.init(this)
    }
}
