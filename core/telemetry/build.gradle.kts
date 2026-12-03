plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.opallive.core.telemetry"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        lintConfig = rootProject.file("lint.xml")
    }
}

dependencies {
    implementation(libs.coroutines.core)
    testImplementation(libs.junit)
}
