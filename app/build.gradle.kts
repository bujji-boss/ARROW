import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

/** Which test build this is, from -PcombinedTest=true, -PsttTest=true or -PassistantTest=true: id suffix and app name. */
val testBuild: Pair<String, String>? = listOf(
    "combinedTest" to ("combinedtest" to "ARROW Combined Test"),
    "sttTest" to ("stttest" to "ARROW STT Test"),
    "assistantTest" to ("assisttest" to "ARROW Assistant Test"),
).firstOrNull { project.findProperty(it.first) == "true" }?.second

val publicEdition = project.findProperty("publicEdition") == "true"
val billingTest = project.findProperty("billingTest") == "true"
require(!billingTest || publicEdition) { "Billing test requires public edition" }
val publicUrl = (project.findProperty("arrowPublicUrl") as? String ?: "").trimEnd('/')
if (publicEdition) {
    require(testBuild == null) { "Public beta and test flavors cannot be combined" }
    require(Regex("https://[A-Za-z0-9.-]+(?::[0-9]+)?").matches(publicUrl)) { "Configure a verified HTTPS ARROW public server first" }
}

android {
    namespace = "com.spacejump.app"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.arrow.personal.orange"
        minSdk = 29
        targetSdk = 35
        versionCode = if (billingTest) 245 else 244
        versionName = "1.3-arrow-android10-luxe-test"
        manifestPlaceholders["appLabel"] = "@string/app_name"
        buildConfigField("boolean", "PUBLIC_EDITION", publicEdition.toString())
        buildConfigField("boolean", "BILLING_TEST", billingTest.toString())
        buildConfigField("String", "ARROW_PUBLIC_URL", "\"${if (publicEdition) publicUrl else ""}\"")
        if (publicEdition) {
            applicationIdSuffix = if (billingTest) ".public.billingtest" else ".public"
            versionNameSuffix = if (billingTest) "-public-billing-test-home" else "-public-beta"
            manifestPlaceholders["appLabel"] = if (billingTest) "ARROW Plans Test" else "ARROW Public"
        }

        // Tools for testing (screen dump, speech test) show only in test and debug builds.
        buildConfigField("boolean", "DEV_TOOLS", (testBuild != null).toString())
        // The speech engine is native code; phones from the last several years are 64-bit ARM.
        ndk {
            abiFilters += "arm64-v8a"
            // Only for the emulator check in CI, which runs an x86_64 phone image.
            if (project.findProperty("emulatorAbi") == "true") abiFilters += "x86_64"
        }

        // A test build installs beside the real app, under its own id and name.
        testBuild?.let { (suffix, name) ->
            applicationIdSuffix = ".$suffix"
            versionNameSuffix = "-$suffix"
            manifestPlaceholders["appLabel"] = name
        }
    }

    val keystorePath = System.getenv("SIGNING_KEYSTORE_PATH")
    signingConfigs {
        if (keystorePath != null) {
            create("ci") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "DEV_TOOLS", "true")
        }
        release {
            // Shrunk (unused code and resources removed) to keep the APK small. Test builds were
            // shrunk the same way, so the release is built the way it was tested.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (keystorePath != null) signingConfigs.getByName("ci") else null
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Store the speech engine's native library compressed: a smaller download (it is unpacked
    // once on install).
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    buildFeatures {
        buildConfig = true
    }

    // The screenshot test draws Settings with the app's own layouts and theme.
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.32.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    // Tests only, not in the app: draws screens off the phone for the screenshot test.
    testImplementation("org.robolectric:robolectric:4.14.1")
}
