// =====================================================================
//  TRIVEL PILOT: la app de los pilotos.
//  Usa lo compartido de core/ (mapa, buses, fuente).
// =====================================================================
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
    namespace = "com.nery.trivel.piloto"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.nery.trivel.piloto" // distinto al de pasajeros: así conviven en el celular
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.0.1" // lo que ven los testers · versionCode sube +1 en cada subida a Play
        val props = Properties().apply {
            load(rootProject.file("local.properties").inputStream())
        }
        manifestPlaceholders["MAPS_API_KEY"] = props.getProperty("google_maps") ?: ""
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
                enable = false // sin R8 por ahora: SceneView, ML Kit y CameraX funcionan igual que en debug
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // CameraX: cámara propia con marco de tarjeta (DPI, licencia) y de rostro (selfie)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)
    implementation(libs.camerax.mlkit) // une CameraX con ML Kit (contorno del rostro en vivo)
    // Google Places: buscar lugares de Guatemala ("Sale de" / "Va a")
    implementation(libs.places)
    // ML Kit (Google): revisa en el teléfono las fotos del registro
    implementation(libs.mlkit.texto)              // lee el texto del documento
    implementation(libs.mlkit.rostros)            // busca rostros (selfie y foto del documento)
    implementation("com.google.android.gms:play-services-location:21.3.0")
    debugImplementation(libs.androidx.compose.ui.tooling)
}
