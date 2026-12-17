import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Firma para Play Store: firma/keystore.properties (fuera de git, ver firma/)
val firma = Properties().apply {
    val archivo = rootProject.file("firma/keystore.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}

android {
    namespace = "com.nery.trivel"
    compileSdk {
        version = release(37) // SceneView 4.79 y Compose 1.12 piden compilar con Android 37
    }

    defaultConfig {
        applicationId = "com.nery.trivel"
        minSdk = 24
        targetSdk = 36
        versionCode = 5
        versionName = "0.0.5" // lo que ven los testers · versionCode sube +1 en cada subida a Play
        val props = Properties().apply {
            load(rootProject.file("local.properties").inputStream())
        }
        manifestPlaceholders["MAPS_API_KEY"] = props.getProperty("google_maps") ?: ""
        // Login con Google: ID de cliente *Web* de Google Cloud (local.properties: google_web_client_id=...)
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"${props.getProperty("google_web_client_id")?.trim() ?: ""}\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (firma.getProperty("storeFile") != null) {
            create("release") {
                storeFile = rootProject.file(firma.getProperty("storeFile"))
                storePassword = firma.getProperty("storePassword")
                keyAlias = firma.getProperty("keyAlias")
                keyPassword = firma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true // GOOGLE_WEB_CLIENT_ID
    }
}

dependencies {
    implementation(project(":core")) // mapa, buses 3D, fuentes, assets
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // Login con Google (Credential Manager)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play)
    implementation(libs.googleid)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
