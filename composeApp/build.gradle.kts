import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    //SQLDelight Version 2.3.2
    id("app.cash.sqldelight") version "2.3.2"
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    jvm()

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            //SQLite Android
            implementation("app.cash.sqldelight:android-driver:2.3.2")
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            //VoyagerVersion
            val voyagerVersion = "1.0.1"
            //VoyagerNavigator
            implementation("cafe.adriel.voyager:voyager-navigator:${voyagerVersion}")
            //VoyagerScreenmodel
            implementation("cafe.adriel.voyager:voyager-screenmodel:${voyagerVersion}")
            //VoyagerTransitions
            implementation("cafe.adriel.voyager:voyager-transitions:${voyagerVersion}")

            //SQLDelight Corrutinas
            implementation("app.cash.sqldelight:coroutines-extensions:2.3.2")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)

            //SQLite Desktop
            implementation("app.cash.sqldelight:sqlite-driver:2.3.2")
        }
    }
}

android {
    namespace = "com.example.bibliotecaprestamolibros"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.example.bibliotecaprestamolibros"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(libs.compose.uiTooling)
}

compose.desktop {
    application {
        mainClass = "com.example.bibliotecaprestamolibros.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.example.bibliotecaprestamolibros"
            packageVersion = "1.0.0"
        }
    }
}

sqldelight {
    databases {
        create("LibraryDatabase") {
            packageName.set("com.example.bibliotecaprestamolibros.database")
        }
    }
}