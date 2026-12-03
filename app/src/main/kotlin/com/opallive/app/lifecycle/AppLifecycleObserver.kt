package com.opallive.app.lifecycle

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.opallive.app.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Observes ProcessLifecycleOwner foreground/background transitions.
 * Lifecycle ownership stays tied to application process lifetime via @ApplicationScope.
 */
@Singleton
class AppLifecycleObserver
    @Inject
    constructor(
        @param:ApplicationScope private val appScope: CoroutineScope,
    ) : DefaultLifecycleObserver {
        private val _isInForeground = MutableStateFlow(false)
        val isInForeground: StateFlow<Boolean> = _isInForeground.asStateFlow()

        override fun onStart(owner: LifecycleOwner) {
            appScope.launch {
                _isInForeground.value = true
            }
        }

        override fun onStop(owner: LifecycleOwner) {
            appScope.launch {
                _isInForeground.value = false
            }
        }
    }
