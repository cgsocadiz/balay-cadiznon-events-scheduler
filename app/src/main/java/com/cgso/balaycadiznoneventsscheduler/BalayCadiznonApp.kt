package com.cgso.balaycadiznoneventsscheduler

import android.app.Application
import com.cgso.balaycadiznoneventsscheduler.data.repository.AppUpdateRepository
import com.cgso.balaycadiznoneventsscheduler.data.repository.AuthRepository
import com.cgso.balaycadiznoneventsscheduler.data.repository.EventRepository
import com.cgso.balaycadiznoneventsscheduler.data.repository.VenueRepository
import com.cgso.balaycadiznoneventsscheduler.util.ApkDownloaderInstaller
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings

class AppContainer(isFirebaseAvailable: Boolean) {
    val authRepository = AuthRepository(isFirebaseAvailable)
    val venueRepository = VenueRepository(isFirebaseAvailable)
    val eventRepository = EventRepository(isFirebaseAvailable)
    val appUpdateRepository = AppUpdateRepository(isFirebaseAvailable)
}

class BalayCadiznonApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        ApkDownloaderInstaller.clearCachedApks(this)
        val isFirebaseAvailable = initializeFirebaseSafely()
        container = AppContainer(isFirebaseAvailable)
    }

    private fun initializeFirebaseSafely(): Boolean {
        val apps = FirebaseApp.getApps(this)
        val initialized = if (apps.isNotEmpty()) {
            true
        } else {
            runCatching { FirebaseApp.initializeApp(this) != null }.getOrDefault(false)
        }

        if (initialized) {
            runCatching {
                Firebase.firestore.firestoreSettings = firestoreSettings {
                    setLocalCacheSettings(persistentCacheSettings {})
                }
            }
        }
        return initialized
    }
}
