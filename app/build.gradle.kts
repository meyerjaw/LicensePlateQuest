import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.getmecookies.licenseplatequest"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.getmecookies.licenseplatequest"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Keep test builds out of the real numbers. To check events on a device, build with
            // -PsendAnalytics (see ANALYTICS.md).
            buildConfigField("boolean", "SEND_ANALYTICS", "${project.hasProperty("sendAnalytics")}")
        }
        release {
            buildConfigField("boolean", "SEND_ANALYTICS", "true")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        // BuildConfig.DEBUG gates the debug-only "Seed sample data" action.
        buildConfig = true
    }
    testOptions {
        unitTests {
            // Robolectric needs the merged manifest + resources available to JVM unit tests.
            isIncludeAndroidResources = true
        }
    }
    // Make the exported Room schemas available to instrumented migration tests.
    sourceSets {
        getByName("androidTest") {
            assets.srcDirs(files("$projectDir/schemas"))
        }
    }
}

// google-services.json is git-ignored. Without it the app still builds; it just sends no analytics.
googleServices {
    missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.activity.compose)

    // Lifecycle
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Serialization / Coroutines
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // WorkManager
    implementation(libs.androidx.work.runtime.ktx)

    // Glance (home-screen app widget)
    implementation(libs.androidx.glance.appwidget)

    // Firebase Analytics (product analytics — see ANALYTICS.md). BoM pins the versions.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    // Test (JVM unit + Robolectric)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.androidx.work.testing)

    // Instrumented / Compose UI tests
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

// Room exports its schema JSONs during KSP. The androidTest assets bundle $projectDir/schemas for
// MigrationTestHelper, but the asset-merge task doesn't naturally wait for KSP — so the *first*
// build after a schema version bump can merge assets before the new N.json exists, failing the
// migration test with "Cannot find the schema file ... N.json". Make every androidTest asset merge
// depend on every KSP task so the exported schema is always present first.
afterEvaluate {
    tasks.matching { it.name.matches(Regex("merge.*AndroidTestAssets")) }.configureEach {
        dependsOn(tasks.matching { it.name.matches(Regex("ksp.*Kotlin")) })
    }
}
