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

        // 1) Init DataStore (no Context kept inside UserPrefs)
        UserPrefs.init(applicationContext)

        // 2) Init Room with applicationContext
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "easylang.db"
        ).build()

        // 3) Init Gemini client
        gemini = GeminiService(
            model = "gemini-1.5-flash",
            apiKey = BuildConfig.GAI_API_KEY
        )
    }
}
