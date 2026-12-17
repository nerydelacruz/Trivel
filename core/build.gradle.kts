// =====================================================================
//  CORE: lo que comparten las dos apps (pasajero y piloto).
//  Mapa, buses 3D, fuentes, assets (.glb e imágenes del mapa).
//  "api" = la app que use core también ve estas librerías.
// =====================================================================
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

// Dirección del backend publicado (para la versión de Play Store).
// Va en local.properties:  servidor_trivel=wss://tu-servidor.com
val propsLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
val servidorProduccion: String? =
    providers.gradleProperty("servidor_trivel").orNull ?: propsLocales.getProperty("servidor_trivel")

// Al empaquetar para Play Store, sin servidor (o sin wss://) se detiene con un mensaje claro
if (gradle.startParameter.taskNames.any { it.contains("Release") }) {
    if (servidorProduccion.isNullOrBlank() || !servidorProduccion.startsWith("wss://")) {
        throw GradleException(
            "Falta el servidor de producción. Agrega en local.properties:  servidor_trivel=wss://tu-servidor.com"
        )
    }
}

android {
    namespace = "com.nery.trivel.core"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
        // Login con Google (las dos apps): ID de cliente *Web* de Google Cloud (local.properties: google_web_client_id=...)
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"${propsLocales.getProperty("google_web_client_id")?.trim() ?: ""}\"")
    }
    buildTypes {
        debug {
            // Emulador → tu Mac (10.0.2.2). En celular real: la IP de tu Mac, ej. "ws://192.168.1.20:8080"
            buildConfigField("String", "SERVIDOR_WS", "\"ws://10.0.2.2:8080\"")
        }
        release {
            buildConfigField("String", "SERVIDOR_WS", "\"${servidorProduccion ?: ""}\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true // SERVIDOR_WS, GOOGLE_WEB_CLIENT_ID
    }
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.ui.tooling.preview)
    api(libs.androidx.compose.material.icons.core)
    api(libs.androidx.compose.ui.text.google.fonts)
    api(libs.androidx.core.ktx)
    api(libs.play.services.location) // GPS (Fused Location Provider)
    api(libs.maps.compose)
    api(libs.lucide)
    api(libs.sceneview) // 3D (Filament) para la tarjeta con bus
    implementation(libs.androidx.activity.compose) // pedir permiso de ubicación desde Compose
    api(libs.okhttp) // WebSocket con el servidor (GPS de pilotos en vivo)
    implementation(libs.media3.exoplayer) // video de la bienvenida
    implementation(libs.media3.ui)
    // Login con Google (Credential Manager)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play)
    implementation(libs.googleid)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
