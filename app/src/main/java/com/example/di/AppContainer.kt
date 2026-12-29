package com.example.di

import android.content.Context
import com.example.academy.data.AcademyProgressRepository
import com.example.data.local.db.AlQuranDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.AlQuranRepository
import com.example.data.repository.BundledQuranLoader

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AlQuranDatabase by lazy {
        AlQuranDatabase.getInstance(appContext)
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val bundledQuranLoader: BundledQuranLoader by lazy {
        BundledQuranLoader(
            context = appContext,
            database = database
        )
    }

    val quranRepository: AlQuranRepository by lazy {
        AlQuranRepository(
            database = database,
            quranDao = database.quranDao(),
            translationDao = database.translationDao(),
            userDataDao = database.userDataDao(),
            mediaDao = database.mediaAndContentDao(),
            bundledLoader = bundledQuranLoader
        )
    }

    val academyRepository: AcademyProgressRepository by lazy {
        AcademyProgressRepository(database.academyDao())
    }

    val utilitiesRepository: com.example.utilities.data.UtilitiesRepository by lazy {
        com.example.utilities.data.UtilitiesRepository(database.utilitiesDao())
    }
}
