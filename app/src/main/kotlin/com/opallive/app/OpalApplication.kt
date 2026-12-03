package com.opallive.app

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import com.opallive.app.lifecycle.AppLifecycleObserver
import com.opallive.core.telemetry.DiagnosticBuffer
import com.opallive.core.telemetry.SafeUncaughtExceptionHandler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Hilt application root for OpalLive Android Bootstrap.
 */
@HiltAndroidApp
class OpalApplication : Application() {
    @Inject
    lateinit var lifecycleObserver: AppLifecycleObserver

    @Inject
    lateinit var diagnosticBuffer: DiagnosticBuffer

    override fun onCreate() {
        super.onCreate()
        SafeUncaughtExceptionHandler.installOnce(diagnosticBuffer)
        ProcessLifecycleOwner.get().lifecycle.addObserver(lifecycleObserver)
    }
}
