package com.opallive.build

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.tasks.TaskAction
import java.io.File

/**
 * Verifies module dependency edges, prohibited dependencies/archives, Kotlin imports/FQNs, and manifests.
 */
abstract class VerifyModuleBoundariesTask : DefaultTask() {

    private val skippedOptionalConfigurations = setOf(
        "androidApis",
    )

    private fun isInternalBuildOutputConfiguration(configName: String): Boolean =
        configName.startsWith("hiltCompileOnly") || configName.startsWith("hiltAggregateDeps")

    @TaskAction
    fun verify() {
        val violations = mutableListOf<String>()
        val sub = project
        val modulePath = sub.path
        val projectDeps = mutableSetOf<String>()

        sub.configurations.filter { it.isCanBeResolved }.forEach { config ->
            config.allDependencies.withType(ProjectDependency::class.java).forEach { dep ->
                if (dep.path != modulePath) {
                    projectDeps += dep.path
                }
            }
            if (config.name in skippedOptionalConfigurations) {
                return@forEach
            }

            val allComponents =
                try {
                    config.incoming.resolutionResult.allComponents
                } catch (e: Exception) {
                    throw GradleException(
                        "[$modulePath:${config.name}] Failed to resolve dependency graph: ${e.message}",
                        e,
                    )
                }

            allComponents.forEach { comp ->
                val id = comp.id
                if (id is ModuleComponentIdentifier) {
                    BoundaryVerifier.checkCoordinate(id.group, id.module)?.let {
                        violations += "[$modulePath:${config.name}] $it"
                    }
                }
            }

            if (isInternalBuildOutputConfiguration(config.name)) {
                return@forEach
            }

            val resolvedFiles =
                try {
                    config.incoming.artifactView {
                        componentFilter { it is ModuleComponentIdentifier }
                    }.files.files
                } catch (e: Exception) {
                    throw GradleException(
                        "[$modulePath:${config.name}] Failed to resolve artifact files: ${e.message}",
                        e,
                    )
                }

            resolvedFiles
                .filter { it.name != "android.jar" }
                .forEach { file ->
                    val archiveViolations =
                        try {
                            BoundaryVerifier.checkArtifactArchive(file)
                        } catch (e: Exception) {
                            throw GradleException(
                                "[$modulePath:${config.name}] Failed to inspect artifact archive '${file.name}': ${e.message}",
                                e,
                            )
                        }
                    archiveViolations.forEach {
                        violations += "[$modulePath:${config.name}] $it"
                    }
                }
        }

        violations += BoundaryVerifier.verifyProjectEdges(modulePath, projectDeps)

        val mainSrcDir = File(sub.projectDir, "src/main")
        if (mainSrcDir.exists()) {
            mainSrcDir.walkTopDown().filter { it.isFile }.forEach { file ->
                if (file.extension.equals("kt", true) || file.extension.equals("java", true)) {
                    violations += BoundaryVerifier.checkSourceFile(file, file.readText())
                        .map { "[$modulePath] $it" }
                } else if (file.name == "AndroidManifest.xml") {
                    violations += BoundaryVerifier.checkManifestXml(file)
                        .map { "[$modulePath] $it" }
                }
            }
        }

        val mergedManifestDir = File(sub.layout.buildDirectory.asFile.get(), "intermediates/merged_manifest")
        if (mergedManifestDir.exists()) {
            mergedManifestDir.walkTopDown()
                .filter { it.isFile && it.name == "AndroidManifest.xml" }
                .forEach { mf ->
                    violations += BoundaryVerifier.checkManifestXml(mf)
                        .map { "[$modulePath:mergedManifest] $it" }
                }
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                "Module boundary verification failed (${violations.size} violation(s)):\n" +
                    violations.distinct().joinToString("\n") { " - $it" },
            )
        }
    }
}
