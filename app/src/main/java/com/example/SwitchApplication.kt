package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

/**
 * Global Switch Universal Application class.
 * Ensures Firebase and essential core services are initialized safely before any Activity or ViewModel instantiation.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
class SwitchApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (e: Throwable) {
            Log.w("SwitchApplication", "FirebaseApp initialization fallback: ${e.message}")
        }
    }
}
