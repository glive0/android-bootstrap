package com.opallive.app.lifecycle

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppLifecycleObserverTest {
    @Test
    fun `observer registration drives foreground and background transitions via LifecycleRegistry without blocking`() =
        runTest {
            val appScope = TestScope(StandardTestDispatcher(testScheduler))
            val observer = AppLifecycleObserver(appScope)
            lateinit var registry: LifecycleRegistry
            val owner =
                object : LifecycleOwner {
                    override val lifecycle: Lifecycle
                        get() = registry
                }
            registry = LifecycleRegistry.createUnsafe(owner)

            registry.addObserver(observer)
            assertEquals(1, registry.observerCount)

            observer.isInForeground.test {
                assertFalse(awaitItem())

                // Drive ON_START through LifecycleRegistry; state updates asynchronously on appScope
                registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
                assertFalse(observer.isInForeground.value)
                appScope.advanceUntilIdle()
                assertTrue(awaitItem())

                // Drive ON_STOP through LifecycleRegistry; state updates asynchronously on appScope
                registry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
                assertTrue(observer.isInForeground.value)
                appScope.advanceUntilIdle()
                assertFalse(awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }
}
