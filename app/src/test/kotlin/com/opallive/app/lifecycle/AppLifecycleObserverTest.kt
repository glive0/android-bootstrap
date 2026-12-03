package com.opallive.app.lifecycle

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppLifecycleObserverTest {
    @Test
    fun `observer emits foreground and background transitions on process start and stop`() =
        runTest {
            val appScope = TestScope(testScheduler)
            val observer = AppLifecycleObserver(appScope)
            val owner =
                object : LifecycleOwner {
                    override val lifecycle: Lifecycle = LifecycleRegistry.createUnsafe(this)
                }

            observer.isInForeground.test {
                assertFalse(awaitItem())

                observer.onStart(owner)
                appScope.advanceUntilIdle()
                assertTrue(awaitItem())

                observer.onStop(owner)
                appScope.advanceUntilIdle()
                assertFalse(awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }
}
