import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
    alias(libs.plugins.googleServices)
}

composeCompiler {
    reportsDestination =
        layout.buildDirectory.dir("compose_compiler")

    metricsDestination =
        layout.buildDirectory.dir("compose_compiler")
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    js(IR) {
        browser {
            commonWebpackConfig {
                outputFileName = "composeApp.js"
                cssSupport {
                    enabled = true
                }
            }
        }
        binaries.executable()
    }


    sourceSets {

        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)

            //Firebase
            implementation(project.dependencies.platform(libs.android.firebase.bom))
            implementation(libs.firebase.database)
            implementation(libs.firebase.messaging)

            implementation(libs.kotlinx.coroutines.play.services)

            //DI
            implementation(libs.koin.android)
            implementation(libs.koin.androidx.compose)

            implementation(libs.coil.gif)
            implementation (libs.coil.compose)

            // YouTube
            implementation(libs.core.youtubeplayer)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.firebase.database)
            implementation(libs.kotlinx.coroutines.core)
            implementation(compose.materialIconsExtended)

            //Ktor
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)

            //Coil
            implementation(libs.coil3.compose)
            implementation(libs.coil3.network.ktor3)

            //DI
            api(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.androidx.lifecycle.viewmodel)

            //Navigation
            implementation(libs.navigation.compose)

            //Date
            implementation(libs.kotlinx.datetime)

            //Firebase
            implementation(libs.firebase.auth)
            implementation(libs.firebase.firestore)
            implementation(libs.firebase.storage)

            //fileKit
            implementation(libs.filekit.core)
            implementation(libs.filekit.dialogs)
            implementation(libs.filekit.dialogs.compose)



            //Project modules
            implementation(project(":module_main:di_main"))
            implementation(project(":module_main:presentation_main"))

            implementation(project(":module_auth:di_auth"))
            implementation(project(":module_auth:presentation_auth"))
            implementation(project(":module_auth:domain_auth"))
            implementation(project(":module_auth:data_auth"))
            implementation(project(":module_common"))



        }


        val jsMain by getting

        jsMain.dependencies {
            implementation(libs.html.core)
            implementation(npm("os-browserify", "0.2.1"))
            implementation(npm("path-browserify", "1.0.1"))
        }

    }
}

android {
    namespace = "org.korchagin.kmp"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "org.korchagin.kmp"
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}



