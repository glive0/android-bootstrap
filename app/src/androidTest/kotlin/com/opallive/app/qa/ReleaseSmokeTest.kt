package com.opallive.app.qa

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.opallive.app.feature.event.DEC09_FUTURE_FEATURE_MESSAGE
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * End-to-end R8 releaseSmoke test for MainActivity launch, navigation, and DEC-09 Snackbar (OB-502 / AN-50).
 */
class ReleaseSmokeTest {
    @Test
    fun mainActivity_launchesToEvent_switchesTabs_andShowsDec09Snackbar() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        device.wakeUp()
        try {
            device.findObject(By.text("Wait"))?.click()
        } catch (_: Throwable) {
            // Ignore if no ANR dialog is present
        }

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

        val createEventButton =
            device.wait(Until.findObject(By.textContains("Create Event")), 5_000)
        assertNotNull("+ Create Event CTA must appear on Event screen", createEventButton)
        createEventButton.click()

        assertNotNull(
            "DEC-09 future feature Snackbar must appear",
            device.wait(Until.findObject(By.textContains(DEC09_FUTURE_FEATURE_MESSAGE)), 5_000),
        )

        val libraryTab = device.wait(Until.findObject(By.text("Library")), 5_000)
        assertNotNull("Library tab must be visible", libraryTab)
        libraryTab.click()
        assertNotNull(
            "Library screen content must appear",
            device.wait(Until.findObject(By.textContains("Your content, all in one place.")), 5_000),
        )

        val profileTab = device.wait(Until.findObject(By.text("Profile")), 5_000)
        assertNotNull("Profile tab must be visible", profileTab)
        profileTab.click()
        assertNotNull(
            "Profile screen content must appear",
            device.wait(Until.findObject(By.textContains("Your OpalLive account and preferences.")), 5_000),
        )

        val eventTab = device.wait(Until.findObject(By.text("Event")), 5_000)
        assertNotNull("Event tab must be visible", eventTab)
        eventTab.click()
        assertNotNull(
            "My Events header must reappear when returning to Event tab",
            device.wait(Until.findObject(By.textContains("My Events")), 5_000),
        )
    }
}
