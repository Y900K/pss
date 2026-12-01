package com.example

import android.app.Application
import com.example.data.CrashShieldHandler

/**
 * Custom Application entry point for PSU Pulse.
 * Installs the sanitized global Crash Recovery Shield before any Activity or ViewModel launches.
 */
class PsuPulseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashShieldHandler.install(this)
    }
}
