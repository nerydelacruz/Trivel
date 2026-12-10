package com.nery.trivel.feature.mapa.ui.marcadores

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.nery.trivel.feature.mapa.ui.LineaMapaPrueba

// =====================================================================
//  ÍCONOS DE LOS BUSES EN EL MAPA
//  Carga las imágenes de assets/mapa/imagenes (vienen a 4x) y arma cada
//  ícono una sola vez: carrito + nombre, burbuja, punto y grupo.
//  Sigue diseno/mapa/ESPECIFICACION_MAPA.md, secciones 2 y 4.
// =====================================================================

/** Un ícono listo para el marcador y el punto que debe caer sobre la coordenada. */
class IconoMapa(val descriptor: BitmapDescriptor, val ancla: Offset)

/** Dónde va el nombre respecto al carrito (orden en que se prueban). */
enum class PosicionEtiqueta(val abajo: Boolean, val extraDp: Float) {
    Arriba(false, 0f), Abajo(true, 0f), ArribaLejos(false, 26f), AbajoLejos(true, 26f),
}

class IconosBuses(private val context: Context) {
    private val densidad = context.resources.displayMetrics.density
    private val escalaTexto = densidad * context.resources.configuration.fontScale
    private val cache = HashMap<String, IconoMapa>()
    private val imagenes = HashMap<String, Bitmap>()

    private fun dp(v: Float) = v * densidad

    // ---------- Medidas de la etiqueta (sección 4) ----------
    private val pinturaTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 12f * escalaTexto
        color = 0xFF1B1D22.toInt()
        typeface = if (Build.VERSION.SDK_INT >= 28) Typeface.create(Typeface.SANS_SERIF, 800, false) else Typeface.DEFAULT_BOLD
    }
    private val pinturaFondo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        setShadowLayer(dp(4f), 0f, dp(3f), 0x24000000)   // sombra 0, 3 dp, desenfoque 8 dp, negro 14 %
    }
    private val pinturaPunto = Paint(Paint.ANTI_ALIAS_FLAG)

    private val altoEtiqueta: Float
        get() = pinturaTexto.fontMetrics.let { it.descent - it.ascent } + dp(8f)

    private fun anchoEtiqueta(nombre: String) = dp(8f) + dp(8f) + dp(5f) + pinturaTexto.measureText(nombre) + dp(10f)

    /**
     * Rectángulo de la etiqueta en píxeles, relativo al ancla del bus (0, 0).
     * Sirve para ver si dos etiquetas chocan.
     */
    fun rectEtiqueta(nombre: String, posicion: PosicionEtiqueta): RectF {
        val w = anchoEtiqueta(nombre)
        val h = altoEtiqueta
        val separacion = dp(20f + posicion.extraDp)
        val top = if (posicion.abajo) separacion else -separacion - h
        return RectF(-w / 2f, top, w / 2f, top + h)
    }

    // ---------- Carga de imágenes ----------
    /** Lee una imagen de assets/mapa/imagenes y la deja del tamaño en pantalla (vienen a 4x). */
    private fun imagen(ruta: String): Bitmap = imagenes.getOrPut(ruta) {
        val original = context.assets.open("mapa/imagenes/$ruta").use { BitmapFactory.decodeStream(it) }
        val w = (original.width / 4f * densidad).toInt().coerceAtLeast(1)
        val h = (original.height / 4f * densidad).toInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(original, w, h, true)
    }

    private fun dosCifras(i: Int) = i.toString().padStart(2, '0')

    // ---------- Nivel cerca: carrito + nombre en un solo bitmap ----------
    fun carrito(linea: LineaMapaPrueba, direccion: Int, posicion: PosicionEtiqueta): IconoMapa =
        cache.getOrPut("carrito/${linea.clave}/$direccion/$posicion") {
            val bus = imagen("${linea.carpeta}/carrito/carrito_${dosCifras(direccion)}.webp")
            // Ancla del carrito: (0.5, 0.574) = el suelo bajo el centro del bus.
            val sueloX = bus.width * 0.5f
            val sueloY = bus.height * 0.574f
            val rectBus = RectF(-sueloX, -sueloY, bus.width - sueloX, bus.height - sueloY)
            val rectNombre = rectEtiqueta(linea.nombre, posicion)

            // Lienzo que cubre carrito + etiqueta + margen para la sombra.
            val margen = dp(8f)
            val total = RectF(rectBus).apply { union(rectNombre); inset(-margen, -margen) }
            val bitmap = Bitmap.createBitmap(total.width().toInt() + 1, total.height().toInt() + 1, Bitmap.Config.ARGB_8888)
            val lienzo = Canvas(bitmap)
            lienzo.translate(-total.left, -total.top)   // (0, 0) = suelo del bus

            lienzo.drawBitmap(bus, rectBus.left, rectBus.top, null)

            // Etiqueta blanca con punto de color y nombre.
            val radio = dp(12f)
            lienzo.drawRoundRect(rectNombre, radio, radio, pinturaFondo)
            pinturaPunto.color = linea.color.toArgb()
            val centroY = rectNombre.centerY()
            lienzo.drawCircle(rectNombre.left + dp(8f) + dp(4f), centroY, dp(4f), pinturaPunto)
            val fm = pinturaTexto.fontMetrics
            lienzo.drawText(linea.nombre, rectNombre.left + dp(8f + 8f + 5f), centroY - (fm.ascent + fm.descent) / 2f, pinturaTexto)

            IconoMapa(
                BitmapDescriptorFactory.fromBitmap(bitmap),
                Offset(-total.left / bitmap.width, -total.top / bitmap.height),
            )
        }

    // ---------- Nivel medio: burbuja con flechita ----------
    fun burbuja(linea: LineaMapaPrueba, direccion: Int?): IconoMapa {
        val archivo = if (direccion == null) "burbuja_sin_rumbo" else "burbuja_${dosCifras(direccion)}"
        return cache.getOrPut("burbuja/${linea.clave}/$archivo") {
            IconoMapa(BitmapDescriptorFactory.fromBitmap(imagen("${linea.carpeta}/burbuja/$archivo.webp")), Offset(0.5f, 0.5f))
        }
    }

    // ---------- Nivel lejos: punto de color (bus solo) ----------
    fun punto(linea: LineaMapaPrueba): IconoMapa = cache.getOrPut("punto/${linea.clave}") {
        IconoMapa(BitmapDescriptorFactory.fromBitmap(imagen("${linea.carpeta}/punto.webp")), Offset(0.5f, 0.5f))
    }

    // ---------- Grupo con número ----------
    fun grupo(cantidad: Int): IconoMapa {
        // Círculo de 44 dp hasta 9 buses, 52 dp de 10 a 99 y 60 dp de 100 en adelante.
        val circuloDp = when { cantidad <= 9 -> 44f; cantidad <= 99 -> 52f; else -> 60f }
        val texto = cantidad.toString()
        return cache.getOrPut("grupo/$circuloDp/$texto") {
            val base = imagen("comunes/grupo_base.webp")          // 60 dp con un círculo de 52 dp
            val lado = (base.width * circuloDp / 52f).toInt()
            val bitmap = Bitmap.createScaledBitmap(base, lado, lado, true).copy(Bitmap.Config.ARGB_8888, true)
            val pintura = Paint(pinturaTexto).apply {
                color = android.graphics.Color.WHITE
                textSize = 14f * escalaTexto
                textAlign = Paint.Align.CENTER
            }
            val fm = pintura.fontMetrics
            Canvas(bitmap).drawText(texto, lado / 2f, lado / 2f - (fm.ascent + fm.descent) / 2f, pintura)
            IconoMapa(BitmapDescriptorFactory.fromBitmap(bitmap), Offset(0.5f, 0.5f))
        }
    }
}
