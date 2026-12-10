package com.nery.trivel.piloto.servicio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.nery.trivel.core.gps.UbicacionGps
import com.nery.trivel.piloto.MainActivity
import com.nery.trivel.piloto.R
import com.nery.trivel.piloto.inicio.EnvioUbicacion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID

// =====================================================================
//  SERVICIO DE UBICACIÓN (segundo plano)
//  Servicio en primer plano: sigue mandando el GPS al servidor aunque el
//  piloto bloquee la pantalla o cambie de app. Muestra una notificación
//  fija "Compartiendo tu ubicación" con el botón "Terminar ruta".
//
//  Iniciar:  ServicioUbicacion.iniciar(context, "dorita")
//  Detener:  ServicioUbicacion.detener(context)   (o el botón de la notificación)
// =====================================================================

class ServicioUbicacion : Service() {

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var trabajoGps: Job? = null
    private var envio: EnvioUbicacion? = null
    private val busId = "bus-" + UUID.randomUUID().toString().take(8)   // nuevo en cada ruta
    private var rumbo = 0f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACCION_DETENER) {
            terminar()
            return START_NOT_STICKY
        }

        val linea = intent?.getStringExtra(EXTRA_LINEA) ?: return START_NOT_STICKY
        crearCanal()
        ServiceCompat.startForeground(
            this, ID_NOTIFICACION, notificacion(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION else 0,
        )

        // Si ya estaba enviando (por ejemplo, se volvió a abrir el mapa), no se duplica
        if (trabajoGps == null) {
            val nuevoEnvio = EnvioUbicacion().also { envio = it }
            trabajoGps = alcance.launch {
                UbicacionGps(this@ServicioUbicacion).actualizaciones().collect { ubicacion ->
                    // Rumbo: solo en movimiento (> ~4 km/h); detenido guarda el último
                    if (ubicacion.hasBearing() && ubicacion.speed > 1f) rumbo = ubicacion.bearing
                    nuevoEnvio.enviar(busId, linea, ubicacion, rumbo)
                }
            }
        }
        return START_STICKY
    }

    private fun terminar() {
        trabajoGps?.cancel()
        trabajoGps = null
        envio?.cerrar()   // el servidor quita el bus del mapa de los pasajeros
        envio = null
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        envio?.cerrar()
        alcance.cancel()
        super.onDestroy()
    }

    // ---- Notificación fija ----

    private fun crearCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL, "Ruta en curso", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Aviso mientras Trivel comparte la ubicación de tu bus"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    private fun notificacion(): Notification {
        val abrirApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val detener = PendingIntent.getService(
            this, 1,
            Intent(this, ServicioUbicacion::class.java).setAction(ACCION_DETENER),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion_ruta)
            .setContentTitle("Ruta en curso")
            .setContentText("Trivel está compartiendo la ubicación de tu bus")
            .setOngoing(true)
            .setContentIntent(abrirApp)
            .addAction(0, "Terminar ruta", detener)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    companion object {
        private const val CANAL = "ruta_en_curso"
        private const val ID_NOTIFICACION = 1001
        private const val EXTRA_LINEA = "linea"
        private const val ACCION_DETENER = "com.nery.trivel.piloto.DETENER_RUTA"

        /** Empieza a compartir la ubicación (llamar con el permiso de ubicación ya dado). */
        fun iniciar(context: Context, linea: String) {
            val intent = Intent(context, ServicioUbicacion::class.java).putExtra(EXTRA_LINEA, linea)
            ContextCompat.startForegroundService(context, intent)
        }

        /** Termina la ruta: deja de enviar y el bus desaparece del mapa de los pasajeros. */
        fun detener(context: Context) {
            context.startService(Intent(context, ServicioUbicacion::class.java).setAction(ACCION_DETENER))
        }
    }
}
