plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.plant.lightlogger"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rutambh.lux"
        minSdk = 26
        targetSdk = 36
        versionCode = providers.gradleProperty("versionCode").orNull?.toIntOrNull()
            ?: System.getenv("VERSION_CODE")?.toIntOrNull()
            ?: 1
        versionName = providers.gradleProperty("versionName").orNull
            ?: System.getenv("VERSION_NAME")
            ?: "1.0.0"

        // Compose ships a small libandroidx.graphics.path.so; keep phone ABIs only.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }

        // The UI ships in English only; user-entered labels still support any script.
        resourceConfigurations += listOf("en")
    }

    flavorDimensions += "edition"
    productFlavors {
        create("lite") {
            dimension = "edition"
            versionNameSuffix = "-lite"
            buildConfigField("String", "EDITION", "\"lite\"")
            resValue("string", "app_name", "Light Logger - Lux Meter")
        }
        create("pro") {
            dimension = "edition"
            applicationIdSuffix = ".pro"
            versionNameSuffix = "-pro"
            buildConfigField("String", "EDITION", "\"pro\"")
            resValue("string", "app_name", "Light Logger Pro - Lux Meter")
        }
    }

    buildTypes {
        release {
            // Sign local release builds with debug key; CI signs the unsigned AAB once with the release keystore.
            if (providers.environmentVariable("CI").orNull != "true") {
                signingConfig = signingConfigs.getByName("debug")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            // The only native code is AndroidX's prebuilt, already-stripped path
            // library. Keep SYMBOL_TABLE so future native code yields a symbols zip.
            ndk.debugSymbolLevel = "SYMBOL_TABLE"
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        resources {
            excludes += "DebugProbesKt.bin"
            excludes += "kotlin-tooling-metadata.json"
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

val rootApkDir = rootProject.file("../apk")
tasks.configureEach {
    if (name.startsWith("package") && (name.endsWith("Release") || name.endsWith("Debug"))) {
        doLast {
            rootApkDir.mkdirs()
            val apkOutDir = layout.buildDirectory.dir("outputs/apk").get().asFile
            apkOutDir.walkTopDown()
                .filter { it.isFile && it.extension == "apk" && !it.name.endsWith("-unsigned.apk") }
                .forEach { apkFile ->
                    apkFile.copyTo(File(rootApkDir, apkFile.name), overwrite = true)
                }
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.05.00"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    testImplementation("junit:junit:4.13.2")
}
