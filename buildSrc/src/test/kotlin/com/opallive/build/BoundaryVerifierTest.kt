package com.opallive.build

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BoundaryVerifierTest {

    @Test
    fun `allowed project edges pass and forbidden edges fail`() {
        assertTrue(
            BoundaryVerifier.verifyProjectEdges(
                ":app",
                setOf(":core:designsystem", ":core:navigation", ":core:telemetry", ":core:model"),
            ).isEmpty(),
        )
        assertTrue(BoundaryVerifier.verifyProjectEdges(":core:model", emptySet()).isEmpty())

        assertTrue(BoundaryVerifier.verifyProjectEdges(":core:designsystem", setOf(":core:model")).isNotEmpty())
        assertTrue(BoundaryVerifier.verifyProjectEdges(":core:navigation", setOf(":app")).isNotEmpty())
        assertTrue(BoundaryVerifier.verifyProjectEdges(":core:model", setOf(":core:telemetry")).isNotEmpty())
    }

    @Test
    fun `prohibited coordinates fail and safe coordinates pass`() {
        assertNotNull(BoundaryVerifier.checkCoordinate("com.github.pedroSG94.RootEncoder", "library"))
        assertNotNull(BoundaryVerifier.checkCoordinate("androidx.camera", "camera-core"))
        assertNotNull(BoundaryVerifier.checkCoordinate("com.vendor", "rtmp-client"))
        assertNotNull(BoundaryVerifier.checkCoordinate("org.vendor.srt", "transport"))
        assertNotNull(BoundaryVerifier.checkCoordinate("io.vendor", "whip"))

        assertNull(BoundaryVerifier.checkCoordinate("org.jetbrains.kotlinx", "kotlinx-serialization-json"))
    }

    @Test
    fun `source lexical check catches imports and fqns while ignoring comments and redactor strings`() {
        val redactorCode = """
            package com.opallive.core.telemetry
            // Comment mentioning rtmp://user:pass@host/app and com.pedro.rtplibrary
            /* KDoc mentioning androidx.camera.core.Preview and srt://host:9000 */
            object SensitiveDataRedactor {
                private val rtmpRegex = Regex("rtmp://[^\\s]+")
                private val srtSample = ""${'"'}srt://live.example.com:9000?streamid=abc""${'"'}
            }
        """.trimIndent()
        assertTrue(BoundaryVerifier.checkSourceFile(File("SensitiveDataRedactor.kt"), redactorCode).isEmpty())

        val badImport = """
            package com.opallive.app
            import com.pedro.library.rtmp.RtmpCamera2
            class Bad
        """.trimIndent()
        assertTrue(BoundaryVerifier.checkSourceFile(File("Bad.kt"), badImport).isNotEmpty())

        val badFqn = """
            package com.opallive.app
            fun test() { val x = android.hardware.camera2.CameraManager::class }
        """.trimIndent()
        assertTrue(BoundaryVerifier.checkSourceFile(File("BadFqn.kt"), badFqn).isNotEmpty())

        val badProtocolPkg = """
            package com.opallive.app
            import com.vendor.whip.WhipClient
            class BadWhip
        """.trimIndent()
        assertTrue(BoundaryVerifier.checkSourceFile(File("BadWhip.kt"), badProtocolPkg).isNotEmpty())
    }

    @Test
    fun `manifest check catches camera and record audio permissions including sdk-23`() {
        val temp = File.createTempFile("manifest", ".xml")
        try {
            temp.writeText(
                """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <uses-permission android:name="android.permission.CAMERA" />
                    <uses-permission-sdk-23 android:name="android.permission.RECORD_AUDIO" />
                </manifest>
                """.trimIndent(),
            )
            val violations = BoundaryVerifier.checkManifestXml(temp)
            assertEquals(2, violations.size)
            assertTrue(violations.any { it.contains("CAMERA") && it.contains("uses-permission") })
            assertTrue(violations.any { it.contains("RECORD_AUDIO") && it.contains("uses-permission-sdk-23") })
        } finally {
            temp.delete()
        }
    }
}
