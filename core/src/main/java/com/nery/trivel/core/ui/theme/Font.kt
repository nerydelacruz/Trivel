package com.nery.trivel.core.ui.theme

import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.nery.trivel.core.R

private val proveedor = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val nombre = GoogleFont("Outfit")

// Fuente de toda la app. Para cambiarla, solo se cambia el nombre de arriba.
val FuenteApp = FontFamily(
    Font(googleFont = nombre, fontProvider = proveedor, weight = FontWeight.Light),
    Font(googleFont = nombre, fontProvider = proveedor, weight = FontWeight.Normal),
    Font(googleFont = nombre, fontProvider = proveedor, weight = FontWeight.Medium),
    Font(googleFont = nombre, fontProvider = proveedor, weight = FontWeight.SemiBold),
    Font(googleFont = nombre, fontProvider = proveedor, weight = FontWeight.Bold),
)
