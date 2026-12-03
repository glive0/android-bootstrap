package com.opallive.app.qa

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * UI Automator 2.4.1 launch and primary-tab navigation smoke test (OB-501 / AN-47).
 */
class OpalUiAutomatorTest {
    @Test
    fun coldLaunch_opensMyEvents_andSwitchesPrimaryTabs() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        device.wakeUp()
        runCatching { device.findObject(By.text("Wait"))?.click() }
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val launchIntent =
            context.packageManager
                .getLaunchIntentForPackage(context.packageName)
                ?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }

        assertNotNull("Launch intent must exist", launchIntent)
        context.startActivity(launchIntent)
        device.wait(Until.hasObject(By.pkg(context.packageName).depth(0)), 10_000)

        assertNotNull(
            "My Events header must appear on launch",
            device.wait(Until.findObject(By.textContains("My Events")), 10_000),
        )

        device.findObject(By.text("Library"))?.click()
        assertNotNull(
            "Library screen content must appear",
            device.wait(Until.findObject(By.textContains("Your content, all in one place.")), 5_000),
        )

        device.findObject(By.text("Profile"))?.click()
        assertNotNull(
            "Profile screen content must appear",
            device.wait(Until.findObject(By.textContains("Your OpalLive account and preferences.")), 5_000),
        )

        device.findObject(By.text("Event"))?.click()
        assertNotNull(
            "My Events must reappear",
            device.wait(Until.findObject(By.textContains("My Events")), 5_000),
        )
    }
}
