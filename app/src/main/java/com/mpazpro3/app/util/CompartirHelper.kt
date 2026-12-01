package com.mpazpro3.app.util

import android.content.Context
import android.content.Intent
import com.mpazpro3.app.model.Contenido
import com.mpazpro3.app.model.Estudiante
import com.mpazpro3.app.model.InformeDocente

object CompartirHelper {

    fun formatearInformeTexto(
        estudiante: Estudiante?,
        contenido: Contenido?,
        informe: InformeDocente
    ): String {
        val sb = StringBuilder()
        sb.appendLine("MPAZ PRO 3° — Informe Pedagógico")
        sb.appendLine("================================")
        sb.appendLine("Estudiante: ${estudiante?.nombreFicticio ?: informe.estudianteId}")
        estudiante?.curso?.let { sb.appendLine("Curso: $it") }
        if (contenido != null) {
            sb.appendLine("Asignatura: ${contenido.asignatura.etiqueta}")
            sb.appendLine("Unidad: ${contenido.unidad}")
        }
        sb.appendLine("Fecha: ${informe.fecha}")
        sb.appendLine("Estado: ${informe.estado.etiqueta}")
        sb.appendLine()
        sb.appendLine("Rendimiento:")
        sb.appendLine(informe.rendimiento)
        sb.appendLine()
        sb.appendLine("Fortalezas:")
        informe.fortalezas.forEach { sb.appendLine("• $it") }
        sb.appendLine()
        sb.appendLine("Aspectos a reforzar:")
        informe.aspectosAReforzar.forEach { sb.appendLine("• $it") }
        sb.appendLine()
        sb.appendLine("Nota: Informe de uso docente. No constituye un diagnóstico ni define consecuencias académicas.")
        return sb.toString()
    }

    fun compartirInforme(
        context: Context,
        estudiante: Estudiante?,
        contenido: Contenido?,
        informe: InformeDocente
    ) {
        val texto = formatearInformeTexto(estudiante, contenido, informe)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Informe pedagógico - ${estudiante?.nombreFicticio ?: "Estudiante"}")
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        val chooser = Intent.createChooser(intent, "Compartir informe pedagógico")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun compartirTexto(context: Context, titulo: String, texto: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, titulo)
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        val chooser = Intent.createChooser(intent, titulo)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
