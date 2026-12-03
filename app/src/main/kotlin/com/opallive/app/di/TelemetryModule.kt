package com.opallive.app.di

import com.opallive.core.telemetry.CrashReporter
import com.opallive.core.telemetry.DiagnosticBuffer
import com.opallive.core.telemetry.ErrorReporter
import com.opallive.core.telemetry.LocalCrashReporter
import com.opallive.core.telemetry.LocalErrorReporter
import com.opallive.core.telemetry.LocalTimingHooks
import com.opallive.core.telemetry.OpalLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TelemetryModule {
    @Provides
    @Singleton
    fun provideDiagnosticBuffer(): DiagnosticBuffer = DiagnosticBuffer()

    @Provides
    @Singleton
    fun provideOpalLogger(buffer: DiagnosticBuffer): OpalLogger = OpalLogger(buffer = buffer)

    @Provides
    @Singleton
    fun provideErrorReporter(logger: OpalLogger): ErrorReporter = LocalErrorReporter(logger = logger)

    @Provides
    @Singleton
    fun provideCrashReporter(buffer: DiagnosticBuffer): CrashReporter = LocalCrashReporter(buffer = buffer)

    @Provides
    @Singleton
    fun provideTimingHooks(logger: OpalLogger): LocalTimingHooks = LocalTimingHooks(logger = logger)
}
