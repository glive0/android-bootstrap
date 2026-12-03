package com.opallive.build

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class VerifyModuleBoundariesTaskTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `allowed five-module graph and positive protocol strings pass`() {
        val root = createFiveModuleProject(
            appDeps = """
                implementation(project(":core:designsystem"))
                implementation(project(":core:navigation"))
                implementation(project(":core:telemetry"))
                implementation(project(":core:model"))
            """.trimIndent(),
        )
        val redactor = File(root, "core/telemetry/src/main/kotlin/com/opallive/core/telemetry/SensitiveDataRedactor.kt")
        redactor.parentFile.mkdirs()
        redactor.writeText(
            """
            package com.opallive.core.telemetry
            // Comment mentioning rtmp://user:pass@host/app and com.pedro.rtplibrary
            /* KDoc mentioning androidx.camera.core.Preview and srt://host:9000 */
            object SensitiveDataRedactor {
                private val rtmpRegex = Regex("rtmp://[^\\s]+")
                private val srtSample = ""${'"'}srt://live.example.com:9000?streamid=abc""${'"'}
            }
            """.trimIndent(),
        )

        val result = runner(root).build()
        assertEquals(TaskOutcome.SUCCESS, result.task(":verifyModuleBoundaries")?.outcome)
    }

    @Test
    fun `prohibited project dependency edges fail for core to app, core to sibling core, and core-model`() {
        val coreToAppRoot = createFiveModuleProject(
            navigationDeps = """implementation(project(":app"))""",
        )
        val coreToAppResult = runner(coreToAppRoot).buildAndFail()
        assertTrue(coreToAppResult.output.contains("Forbidden project edge: ':core:navigation' -> ':app'"))

        val coreToSiblingRoot = createFiveModuleProject(
            designSystemDeps = """implementation(project(":core:model"))""",
        )
        val coreToSiblingResult = runner(coreToSiblingRoot).buildAndFail()
        assertTrue(coreToSiblingResult.output.contains("Forbidden project edge: ':core:designsystem' -> ':core:model'"))

        val modelDepRoot = createFiveModuleProject(
            modelDeps = """implementation(project(":core:telemetry"))""",
        )
        val modelDepResult = runner(modelDepRoot).buildAndFail()
        assertTrue(modelDepResult.output.contains("Forbidden project edge: ':core:model' -> ':core:telemetry'"))
    }

    @Test
    fun `prohibited direct and transitive coordinates and classes fail across all categories`() {
        val root = createFiveModuleProject(
            appDeps = """
                implementation("com.safe:wrapper:1.0.0")
                implementation("androidx.camera:camera-core:1.4.0")
                implementation("com.vendor:camera2-helper:1.0.0")
                implementation("com.vendor:rtmp-client:1.0.0")
                implementation("org.vendor.srt:transport:1.0.0")
                implementation("io.vendor:whip:1.0.0")
            """.trimIndent(),
            useLocalRepo = true,
        )
        val repo = File(root, "maven-repo")
        // Transitive prohibited dependency: com.safe:wrapper -> com.github.pedroSG94.RootEncoder:library
        writeJarArtifact(
            repo = repo,
            group = "com.github.pedroSG94.RootEncoder",
            artifact = "library",
            version = "1.0.0",
            classEntry = "com/pedro/FakeRtmpCamera.class",
        )
        writeJarArtifact(
            repo = repo,
            group = "com.safe",
            artifact = "wrapper",
            version = "1.0.0",
            classEntry = "com/safe/Wrapper.class",
        )
        writePomArtifact(
            repo = repo,
            group = "com.safe",
            artifact = "wrapper",
            version = "1.0.0",
            dependenciesXml = """
                <dependency>
                  <groupId>com.github.pedroSG94.RootEncoder</groupId>
                  <artifactId>library</artifactId>
                  <version>1.0.0</version>
                  <scope>compile</scope>
                </dependency>
            """.trimIndent(),
        )
        // Direct CameraX, Camera2 class, RTMP, SRT, WHIP artifacts
        writeJarArtifact(repo, "androidx.camera", "camera-core", "1.4.0", "androidx/camera/core/Preview.class")
        writeJarArtifact(repo, "com.vendor", "camera2-helper", "1.0.0", "android/hardware/camera2/CameraManager.class")
        writeJarArtifact(repo, "com.vendor", "rtmp-client", "1.0.0", "com/vendor/rtmp/RtmpClient.class")
        writeJarArtifact(repo, "org.vendor.srt", "transport", "1.0.0", "org/vendor/srt/SrtTransport.class")
        writeJarArtifact(repo, "io.vendor", "whip", "1.0.0", "io/vendor/whip/WhipClient.class")

        val result = runner(root).buildAndFail()
        assertTrue(result.output.contains("com.github.pedroSG94.RootEncoder:library"))
        assertTrue(result.output.contains("com/pedro/FakeRtmpCamera.class"))
        assertTrue(result.output.contains("androidx.camera:camera-core"))
        assertTrue(result.output.contains("androidx/camera/core/Preview.class"))
        assertTrue(result.output.contains("android/hardware/camera2/CameraManager.class"))
        assertTrue(result.output.contains("com.vendor:rtmp-client"))
        assertTrue(result.output.contains("org.vendor.srt:transport"))
        assertTrue(result.output.contains("io.vendor:whip"))
    }

    @Test
    fun `prohibited manifest permissions including uses-permission-sdk-23 fail`() {
        val root = createFiveModuleProject()
        val manifest = File(root, "app/src/main/AndroidManifest.xml")
        manifest.parentFile.mkdirs()
        manifest.writeText(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="android.permission.CAMERA" />
                <uses-permission-sdk-23 android:name="android.permission.RECORD_AUDIO" />
            </manifest>
            """.trimIndent(),
        )

        val result = runner(root).buildAndFail()
        assertTrue(result.output.contains("android.permission.CAMERA"))
        assertTrue(result.output.contains("android.permission.RECORD_AUDIO"))
        assertTrue(result.output.contains("uses-permission-sdk-23"))
    }

    @Test
    fun `dependency resolution failure fails verifyModuleBoundaries with module and config`() {
        val root = createFiveModuleProject(
            appDeps = """implementation("com.missing:nonexistent:9.9.9")""",
            useLocalRepo = true,
        )

        val result = runner(root).buildAndFail()
        assertTrue(result.output.contains("[:app:"))
        assertTrue(result.output.contains("Failed to resolve"))
    }

    @Test
    fun `corrupt archive fails verifyModuleBoundaries with module and config`() {
        val root = createFiveModuleProject(
            appDeps = """implementation("com.corrupt:broken:1.0.0")""",
            useLocalRepo = true,
        )
        val repo = File(root, "maven-repo")
        writePomArtifact(repo, "com.corrupt", "broken", "1.0.0")
        val jar = File(repo, "com/corrupt/broken/1.0.0/broken-1.0.0.jar")
        jar.parentFile.mkdirs()
        jar.writeText("not-a-valid-zip-archive")

        val result = runner(root).buildAndFail()
        assertTrue(result.output.contains("[:app:"))
        assertTrue(result.output.contains("Failed to inspect artifact archive 'broken-1.0.0.jar'"))
    }

    private fun runner(root: File): GradleRunner =
        GradleRunner.create()
            .withProjectDir(root)
            .withArguments("verifyModuleBoundaries", "--stacktrace")

    private fun createFiveModuleProject(
        appDeps: String = "",
        designSystemDeps: String = "",
        navigationDeps: String = "",
        modelDeps: String = "",
        useLocalRepo: Boolean = false,
    ): File {
        val root = tempFolder.newFolder()
        val buildSrcClasses = File("build/classes/kotlin/main").absolutePath.replace("\\", "/")

        File(root, "settings.gradle.kts").writeText(
            """
            rootProject.name = "test-boundaries"
            include(":app", ":core:designsystem", ":core:navigation", ":core:telemetry", ":core:model")
            """.trimIndent(),
        )

        val repoBlock =
            if (useLocalRepo) {
                """repositories { maven { url = uri("${File(root, "maven-repo").absolutePath.replace("\\", "/")}") } }"""
            } else {
                ""
            }

        File(root, "build.gradle.kts").writeText(
            """
            import com.opallive.build.VerifyModuleBoundariesTask

            buildscript {
                dependencies {
                    classpath(files("$buildSrcClasses"))
                }
            }

            subprojects {
                if (childProjects.isEmpty()) {
                    apply(plugin = "java-library")
                    $repoBlock
                    tasks.register<VerifyModuleBoundariesTask>("verifyModuleBoundaries")
                }
            }

            tasks.register("verifyModuleBoundaries") {
                dependsOn(subprojects.filter { it.childProjects.isEmpty() }.map { "${'$'}{it.path}:verifyModuleBoundaries" })
            }
            """.trimIndent(),
        )

        listOf("app", "core/designsystem", "core/navigation", "core/telemetry", "core/model").forEach { dir ->
            File(root, dir).mkdirs()
            val deps =
                when (dir) {
                    "app" -> appDeps
                    "core/designsystem" -> designSystemDeps
                    "core/navigation" -> navigationDeps
                    "core/model" -> modelDeps
                    else -> ""
                }
            File(root, "$dir/build.gradle.kts").writeText(
                if (deps.isBlank()) "" else "dependencies {\n$deps\n}",
            )
        }
        return root
    }

    private fun writePomArtifact(
        repo: File,
        group: String,
        artifact: String,
        version: String,
        dependenciesXml: String = "",
    ) {
        val dir = File(repo, "${group.replace('.', '/')}/$artifact/$version").apply { mkdirs() }
        val depsSection = if (dependenciesXml.isBlank()) "" else "<dependencies>$dependenciesXml</dependencies>"
        File(dir, "$artifact-$version.pom").writeText(
            """
            <project xmlns="http://maven.apache.org/POM/4.0.0">
              <modelVersion>4.0.0</modelVersion>
              <groupId>$group</groupId>
              <artifactId>$artifact</artifactId>
              <version>$version</version>
              $depsSection
            </project>
            """.trimIndent(),
        )
    }

    private fun writeJarArtifact(
        repo: File,
        group: String,
        artifact: String,
        version: String,
        classEntry: String,
    ) {
        writePomArtifact(repo, group, artifact, version)
        val dir = File(repo, "${group.replace('.', '/')}/$artifact/$version").apply { mkdirs() }
        val jar = File(dir, "$artifact-$version.jar")
        ZipOutputStream(jar.outputStream()).use { zos ->
            zos.putNextEntry(ZipEntry(classEntry))
            zos.write(byteArrayOf(0xCA.toByte(), 0xFE.toByte(), 0xBA.toByte(), 0xBE.toByte()))
            zos.closeEntry()
        }
    }
}
