import com.opallive.build.VerifyModuleBoundariesTask
import org.gradle.api.artifacts.dsl.LockMode

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kover) apply false
}

buildscript {
    configurations.classpath {
        resolutionStrategy.activateDependencyLocking()
    }
}

subprojects {
    if (childProjects.isEmpty()) {
        apply(plugin = "org.jlleitschuh.gradle.ktlint")

        dependencyLocking {
            lockAllConfigurations()
            lockMode.set(LockMode.STRICT)
        }

        tasks.register<VerifyModuleBoundariesTask>("verifyModuleBoundaries") {
            group = "verification"
            description = "Verifies module boundaries for ${project.path}."
        }
    }
}

tasks.register("verifyModuleBoundaries") {
    group = "verification"
    description = "Verifies acyclic 5-module boundaries and prohibited streaming/camera exclusions."
    dependsOn(subprojects.filter { it.childProjects.isEmpty() }.map { "${it.path}:verifyModuleBoundaries" })
}
