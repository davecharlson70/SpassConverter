
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val keystorePropertiesFile = rootProject.file("local.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        load(keystorePropertiesFile.inputStream())
    }
}

val hasSigningConfig =
    keystoreProperties.containsKey("RELEASE_STORE_FILE") &&
    keystoreProperties.containsKey("RELEASE_STORE_PASSWORD") &&
    keystoreProperties.containsKey("RELEASE_KEY_ALIAS") &&
    keystoreProperties.containsKey("RELEASE_KEY_PASSWORD")

android {
    namespace = "com.stanley.spassconverter"

    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    if (hasSigningConfig) {
        signingConfigs {
            create("release") {
                storeFile = file(
                    keystoreProperties["RELEASE_STORE_FILE"] as String
                )
                storeType = "pkcs12"
                storePassword =
                    keystoreProperties["RELEASE_STORE_PASSWORD"] as String
                keyAlias =
                    keystoreProperties["RELEASE_KEY_ALIAS"] as String
                keyPassword =
                    keystoreProperties["RELEASE_KEY_PASSWORD"] as String
            }
        }
    }

    defaultConfig {
        applicationId = "com.stanley.spassconverter"
        minSdk = 26
        targetSdk = 36

        versionCode = providers.gradleProperty("APP_VERSION_CODE")
            .orElse("2").get().toInt()

        versionName = providers.gradleProperty("APP_VERSION_NAME")
            .orElse("1.0.1").get()

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            if (hasSigningConfig) {
                signingConfig = signingConfigs.getByName("release")
            }

            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
