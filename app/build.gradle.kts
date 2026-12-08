import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        FileInputStream(keystorePropertiesFile).use { load(it) }
    }
}

/**
 * Local-only configuration. `local.properties` is gitignored, so API hosts and
 * development signing secrets never enter the repository.
 *
 * Supported keys:
 *   xolo.apiBaseUrl            shared fallback for both build types
 *   xolo.apiBaseUrl.debug      debug override (defaults to the local Postman host)
 *   xolo.apiBaseUrl.release    release override (must be HTTPS)
 *   xolo.signingSecret         development-only X-Signature secret (debug builds only)
 *   xolo.signingSecret.release optional release signing secret (defaults to empty)
 */
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        FileInputStream(file).use { load(it) }
    }
}

fun localConfig(key: String, fallback: String = ""): String {
    val value = localProperties.getProperty(key)?.trim()
    return if (value.isNullOrEmpty()) fallback else value
}

fun buildConfigString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    // `in` is a reserved Kotlin keyword, so Kotlin source escapes it as `in`;
    // the compiled namespace and installed applicationId are identical.
    namespace = "in.aksharanvay.tictactoe"
    compileSdk = 36

    defaultConfig {
        applicationId = "in.aksharanvay.tictactoe"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = false
        }

        buildConfigField("String", "APP_SLUG", buildConfigString("tic-tac-toe"))
        buildConfigField("String", "DEVELOPER_ACCOUNT", buildConfigString("AksharAnvay"))
        buildConfigField("String", "PLATFORM", buildConfigString("android"))
        buildConfigField("String", "STORE_PACKAGE_NAME", buildConfigString("in.aksharanvay.tictactoe"))
        buildConfigField(
            "String",
            "PRIVACY_POLICY_URL",
            buildConfigString("https://app.aksharanvay.in/legal/tic-tac-toe/privacy-policy")
        )
        buildConfigField(
            "String",
            "TERMS_URL",
            buildConfigString("https://app.aksharanvay.in/legal/tic-tac-toe/terms-of-service")
        )
        buildConfigField("String", "API_BASE_URL", buildConfigString(""))
        buildConfigField("String", "API_KEY", buildConfigString(""))
        buildConfigField("String", "API_SIGNING_SECRET", buildConfigString(""))
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Keep the registered package for both build types so the single
            // google-services.json (which registers `in.aksharanvay.tictactoe`)
            // resolves for debug builds too.
            versionNameSuffix = "-debug"
            isMinifyEnabled = false

            val debugBaseUrl = localConfig(
                "xolo.apiBaseUrl.debug",
                localConfig("xolo.apiBaseUrl", "http://127.0.0.1:8000")
            )
            buildConfigField("String", "API_BASE_URL", buildConfigString(debugBaseUrl))
            buildConfigField(
                "String",
                "API_KEY",
                buildConfigString(localConfig("xolo.apiKey"))
            )
            buildConfigField(
                "String",
                "API_SIGNING_SECRET",
                buildConfigString(localConfig("xolo.signingSecret"))
            )
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }

            val releaseBaseUrl = localConfig(
                "xolo.apiBaseUrl.release",
                localConfig("xolo.apiBaseUrl", "https://app.aksharanvay.in")
            )
            buildConfigField("String", "API_BASE_URL", buildConfigString(releaseBaseUrl))
            val releaseApiKey = localConfig("xolo.apiKey.release", localConfig("xolo.apiKey"))
            buildConfigField("String", "API_KEY", buildConfigString(releaseApiKey))
            val releaseSecret = localConfig("xolo.signingSecret.release")
            buildConfigField("String", "API_SIGNING_SECRET", buildConfigString(releaseSecret))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-Xjvm-default=all")
    }

    buildFeatures {
        buildConfig = true
        viewBinding = false
    }

    androidResources {
        noCompress += "wav"
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = true
        warningsAsErrors = false
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.activity:activity-ktx:1.8.2")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

    // Firebase Cloud Messaging only. No analytics or crash reporting: AGENTS.md
    // forbids adding trackers that the app does not need.
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    implementation("com.google.firebase:firebase-messaging")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
