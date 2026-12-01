package com.mpazpro3.app.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mpazpro3.app.R

object NotificacionHelper {

    private const val CHANNEL_ID = "mpazpro3_informes"
    private const val CHANNEL_NAME = "Informes pedagógicos"
    private const val CHANNEL_DESC = "Avisos de generación y validación de informes docentes"

    fun tienePermisoNotificaciones(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun crearCanalSiEsNecesario(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESC
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun mostrarNotificacionInformeValidado(
        context: Context,
        nombreEstudiante: String,
        nombreUnidad: String
    ): Boolean {
        if (!tienePermisoNotificaciones(context)) return false
        crearCanalSiEsNecesario(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo_escuela)
            .setContentTitle("Informe validado")
            .setContentText("El informe de $nombreEstudiante ($nombreUnidad) quedó en estado Validado.")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "El informe pedagógico de $nombreEstudiante correspondiente a \"$nombreUnidad\" fue validado por el docente."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context)
                .notify((nombreEstudiante + nombreUnidad).hashCode(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
