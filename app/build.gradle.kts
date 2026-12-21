plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val buildNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
val releaseKeystore: String? = System.getenv("OPENSTICKER_KEYSTORE")

android {
    namespace = "com.bedinmanfredi.opensticker"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bedinmanfredi.opensticker"
        minSdk = 29
        targetSdk = 36
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
    }

    // Two distributions of the same app (same applicationId and signature, so one updates the other):
    // - github: APK published as a GitHub Release, with the update notice and crash reports sent to Sentry.
    // - play: App Bundle for Google Play, without both (Play handles updates and crashes) and without INTERNET.
    // Until launch on Play both exist; on launch day only "play" stays (see docs/dev/PLAY_STORE.md).
    flavorDimensions += "distribution"
    productFlavors {
        create("github") {
            dimension = "distribution"
            // Where crash reports go when the user chooses to send one.
            // Not a secret: a DSN only allows sending reports to the project, and is meant to ship inside apps.
            val sentryDsn = System.getenv("OPENSTICKER_SENTRY_DSN")
                ?: "https://18092165d26315a0b4c0411f9e42db94@o4512618838687744.ingest.de.sentry.io/4512618853761104"
            buildConfigField("String", "SENTRY_DSN", "\"$sentryDsn\"")
            buildConfigField("boolean", "UPDATE_CHECK", "true")
        }
        create("play") {
            dimension = "distribution"
            buildConfigField("String", "SENTRY_DSN", "\"\"")
            buildConfigField("boolean", "UPDATE_CHECK", "false")
        }
    }

    signingConfigs {
        create("release") {
            if (releaseKeystore != null) {
                storeFile = file(releaseKeystore)
                storePassword = System.getenv("OPENSTICKER_STORE_PASSWORD")
                keyAlias = System.getenv("OPENSTICKER_KEY_ALIAS")
                keyPassword = System.getenv("OPENSTICKER_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (releaseKeystore != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    // "Soggetto": finds the subject of a photo. The model comes from Google Play services, not in the APK.
    implementation("com.google.android.gms:play-services-mlkit-subject-segmentation:16.0.0-beta1")
    // ModuleInstall: asks Play services to download that model the first time it is needed.
    implementation("com.google.android.gms:play-services-base:18.5.0")
}
