package com.keyguide.app

import android.app.Application
import com.keyguide.app.data.RepositoryFactory

class KeyGuideApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize repositories
        RepositoryFactory.getPreferencesRepository(this)
        RepositoryFactory.getProgressRepository(this)
    }
}