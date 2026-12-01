package com.mpazpro3.app.viewmodel

import androidx.lifecycle.ViewModel
import com.mpazpro3.app.data.MockData
import com.mpazpro3.app.model.Actividad
import com.mpazpro3.app.model.Asignacion
import com.mpazpro3.app.model.Asignatura
import com.mpazpro3.app.model.Contenido
import com.mpazpro3.app.model.EstadoAprobacion
import com.mpazpro3.app.model.EstadoAvance
import com.mpazpro3.app.model.EstadoValidacion
import com.mpazpro3.app.model.Estudiante
import com.mpazpro3.app.model.InformeDocente
import com.mpazpro3.app.model.Perfil
import com.mpazpro3.app.model.RecursoDidactico
import com.mpazpro3.app.model.RespuestaEstudiante
import com.mpazpro3.app.model.SeguimientoAvance
import com.mpazpro3.app.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class TipoAviso {
    INFO,
    EXITO,
    ADVERTENCIA,
    ERROR
}

data class AvisoUi(
    val mensaje: String,
    val tipo: TipoAviso = TipoAviso.INFO,
    val id: Long = System.currentTimeMillis()
)

class MpazProViewModel : ViewModel() {

    private val _usuarioActivo = MutableStateFlow<Usuario?>(null)
    val usuarioActivo: StateFlow<Usuario?> = _usuarioActivo.asStateFlow()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> = _errorLogin.asStateFlow()

    private val _avisoUi = MutableStateFlow<AvisoUi?>(null)
    val avisoUi: StateFlow<AvisoUi?> = _avisoUi.asStateFlow()

    private val _contenidos = MutableStateFlow<List<Contenido>>(MockData.contenidos)
    val contenidos: StateFlow<List<Contenido>> = _contenidos.asStateFlow()

    private val _recursos = MutableStateFlow<List<RecursoDidactico>>(MockData.recursos)
    val recursos: StateFlow<List<RecursoDidactico>> = _recursos.asStateFlow()

    private val _actividades = MutableStateFlow<List<Actividad>>(MockData.actividades)
    val actividades: StateFlow<List<Actividad>> = _actividades.asStateFlow()

    private val _asignaciones = MutableStateFlow<List<Asignacion>>(MockData.asignaciones)
    val asignaciones: StateFlow<List<Asignacion>> = _asignaciones.asStateFlow()

    private val _estudiantes = MutableStateFlow<List<Estudiante>>(MockData.estudiantes)
    val estudiantes: StateFlow<List<Estudiante>> = _estudiantes.asStateFlow()

    private val _seguimientos = MutableStateFlow<List<SeguimientoAvance>>(MockData.seguimientos)
    val seguimientos: StateFlow<List<SeguimientoAvance>> = _seguimientos.asStateFlow()

    private val _informes = MutableStateFlow<List<InformeDocente>>(emptyList())
    val informes: StateFlow<List<InformeDocente>> = _informes.asStateFlow()

    private val _contenidoSeleccionadoId = MutableStateFlow<String?>(null)
    val contenidoSeleccionadoId: StateFlow<String?> = _contenidoSeleccionadoId.asStateFlow()

    private val _estudianteSeleccionadoId = MutableStateFlow<String?>(null)
    val estudianteSeleccionadoId: StateFlow<String?> = _estudianteSeleccionadoId.asStateFlow()

    fun mostrarAviso(mensaje: String, tipo: TipoAviso = TipoAviso.INFO) {
        _avisoUi.value = AvisoUi(mensaje = mensaje, tipo = tipo)
    }

    fun limpiarAviso() {
        _avisoUi.value = null
    }

    fun login(usuarioStr: String, claveStr: String): Boolean {
        val encontrado = MockData.usuarios.find {
            it.usuario.equals(usuarioStr, ignoreCase = true) && it.clave == claveStr
        }
        return if (encontrado != null) {
            _usuarioActivo.value = encontrado
            _errorLogin.value = null
            true
        } else {
            _errorLogin.value = "Usuario o clave incorrecta"
            false
        }
    }

    fun limpiarErrorLogin() {
        _errorLogin.value = null
    }

    fun entrarModoDesarrollo(perfil: Perfil) {
        val usuarioPrueba = MockData.usuarios.find { it.perfil == perfil }
            ?: Usuario("DEV", "Usuario ${perfil.etiqueta}", perfil.name.lowercase(), "1234", perfil, "3° básico A")
        _usuarioActivo.value = usuarioPrueba
        _errorLogin.value = null
    }

    fun logout() {
        _usuarioActivo.value = null
        _errorLogin.value = null
        _avisoUi.value = null
        _contenidoSeleccionadoId.value = null
        _estudianteSeleccionadoId.value = null
    }

    fun seleccionarContenido(id: String) {
        _contenidoSeleccionadoId.value = id
    }

    fun seleccionarEstudiante(id: String) {
        _estudianteSeleccionadoId.value = id
    }

    fun estudiantePorId(id: String?): Estudiante? {
        return _estudiantes.value.find { it.id == id }
    }

    fun contenidoPorId(id: String?): Contenido? {
        return _contenidos.value.find { it.id == id }
    }

    fun actividadPorId(id: String): Actividad? {
        return _actividades.value.find { it.id == id }
    }

    fun recursosDe(contenidoId: String?): List<RecursoDidactico> {
        return _recursos.value.filter { it.contenidoId == contenidoId }
    }

    fun contenidosFiltrados(asignatura: Asignatura?, estado: EstadoAprobacion?): List<Contenido> {
        return _contenidos.value.filter { c ->
            (asignatura == null || c.asignatura == asignatura) &&
                (estado == null || c.estado == estado)
        }
    }

    fun aprobarContenido(contenidoId: String, observacion: String) {
        _contenidos.value = _contenidos.value.map { c ->
            if (c.id == contenidoId) {
                c.copy(estado = EstadoAprobacion.APROBADO, observacionUtp = observacion)
            } else {
                c
            }
        }
        mostrarAviso("Contenido aprobado por UTP.", TipoAviso.EXITO)
    }

    fun rechazarContenido(contenidoId: String, observacion: String) {
        _contenidos.value = _contenidos.value.map { c ->
            if (c.id == contenidoId) {
                c.copy(estado = EstadoAprobacion.RECHAZADO, observacionUtp = observacion)
            } else {
                c
            }
        }
        mostrarAviso("Contenido rechazado con observación.", TipoAviso.ADVERTENCIA)
    }

    fun asignacionesDelCurso(curso: String): List<Asignacion> {
        return _asignaciones.value.filter { it.curso == curso }
    }

    fun contenidosAsignadosAlCurso(curso: String): List<Contenido> {
        val asignados = asignacionesDelCurso(curso)
            .mapNotNull { asignacion -> contenidoPorId(asignacion.contenidoId) }
            .distinctBy { it.id }
        return asignados.ifEmpty { contenidosDisponiblesParaAsignar() }
    }

    fun contenidosDisponiblesParaAsignar(): List<Contenido> {
        return _contenidos.value.filter { it.estado == EstadoAprobacion.APROBADO }
    }

    fun asignarAlCurso(curso: String, contenidoIds: List<String>, maxIntentos: Int) {
        val actuales = _asignaciones.value.toMutableList()
        contenidoIds.forEach { contenidoId ->
            val idx = actuales.indexOfFirst { it.curso == curso && it.contenidoId == contenidoId }
            if (idx != -1) {
                actuales[idx] = actuales[idx].copy(maxIntentosEvaluacion = maxIntentos)
            } else {
                actuales.add(
                    Asignacion(
                        id = UUID.randomUUID().toString(),
                        curso = curso,
                        contenidoId = contenidoId,
                        maxIntentosEvaluacion = maxIntentos
                    )
                )
            }
        }
        _asignaciones.value = actuales
        mostrarAviso(
            "Se asignaron ${contenidoIds.size} contenido(s) a $curso (máx. $maxIntentos intentos).",
            TipoAviso.EXITO
        )
    }

    fun descargarResultados(curso: String) {
        val nombreCurso = curso.ifBlank { "3° básico A" }
        mostrarAviso("Resultados del curso $nombreCurso preparados para exportar.", TipoAviso.EXITO)
    }

    fun construirCsvResultados(curso: String, contenidoId: String? = _contenidoSeleccionadoId.value): String {
        val nombreCurso = curso.ifBlank { "3° básico A" }
        val contenido = contenidoPorId(contenidoId)
        val sb = StringBuilder()
        sb.appendLine("Curso,Estudiante,Contenido,AvanceGeneral(%),AvanceContenido(%),Respuestas,Correctas")
        _estudiantes.value
            .filter { it.curso == nombreCurso }
            .forEach { est ->
                val avanceGen = (progresoGeneral(est.id) * 100).toInt()
                val avanceCont = if (contenido != null) (progreso(est.id, contenido.id) * 100).toInt() else 0
                val resp = if (contenido != null) respuestasDe(est.id, contenido.id) else emptyList()
                val correctas = resp.count { it.esCorrecta }
                val nombreCont = contenido?.unidad ?: "General"
                sb.appendLine("\"$nombreCurso\",\"${est.nombreFicticio}\",\"$nombreCont\",$avanceGen,$avanceCont,${resp.size},$correctas")
            }
        return sb.toString()
    }

    fun progresoGeneral(estudianteId: String): Float {
        val curso = estudiantePorId(estudianteId)?.curso
        val asignados = if (!curso.isNullOrBlank()) asignacionesDelCurso(curso) else emptyList()
        if (asignados.isNotEmpty()) {
            val finalizados = asignados.count { asignacion ->
                _seguimientos.value.any {
                    it.estudianteId == estudianteId &&
                        it.contenidoId == asignacion.contenidoId &&
                        it.estado == EstadoAvance.FINALIZADO
                }
            }
            return finalizados.toFloat() / asignados.size.toFloat()
        }
        val contenidosEstudiante = _seguimientos.value.filter { it.estudianteId == estudianteId }
        if (contenidosEstudiante.isEmpty()) return 0f
        val finalizados = contenidosEstudiante.count { it.estado == EstadoAvance.FINALIZADO }
        return finalizados.toFloat() / contenidosEstudiante.size.toFloat()
    }

    fun contenidosDelEstudiante(usuario: Usuario?): List<Contenido> {
        val curso = usuario?.curso
        return if (curso.isNullOrBlank()) {
            _contenidos.value.filter { it.estado == EstadoAprobacion.APROBADO }
        } else {
            val asignacionesCurso = _asignaciones.value.filter { it.curso == curso }.map { it.contenidoId }
            _contenidos.value.filter { it.id in asignacionesCurso }
        }
    }

    fun progreso(estudianteId: String, contenidoId: String): Float {
        val seguimiento = _seguimientos.value.find { it.estudianteId == estudianteId && it.contenidoId == contenidoId }
        return when (seguimiento?.estado) {
            EstadoAvance.FINALIZADO -> 1f
            EstadoAvance.EN_PROGRESO -> 0.5f
            else -> 0f
        }
    }

    fun confirmarMaterialRevisado(estudianteId: String, contenidoId: String) {
        val seguimiento = _seguimientos.value.find { it.estudianteId == estudianteId && it.contenidoId == contenidoId }
        if (seguimiento == null) {
            val nuevo = SeguimientoAvance(
                estudianteId = estudianteId,
                contenidoId = contenidoId,
                estado = EstadoAvance.EN_PROGRESO
            )
            _seguimientos.value = _seguimientos.value + nuevo
        }
    }

    fun desafiosDe(contenidoId: String?): List<Actividad> {
        return _actividades.value.filter {
            it.contenidoId == contenidoId && !it.esEvaluacionFinal
        }.sortedBy { it.orden }
    }

    fun responderDesafio(estudianteId: String, actividad: Actividad, alternativaIndex: Int): Boolean {
        val alternativa = actividad.alternativas.getOrNull(alternativaIndex)
        val esCorrecta = alternativa?.esCorrecta == true

        val seguimiento = _seguimientos.value.find { it.estudianteId == estudianteId && it.contenidoId == actividad.contenidoId }
            ?: SeguimientoAvance(estudianteId = estudianteId, contenidoId = actividad.contenidoId, estado = EstadoAvance.EN_PROGRESO)

        val respuesta = RespuestaEstudiante(
            actividadId = actividad.id,
            alternativaElegida = alternativaIndex,
            esCorrecta = esCorrecta,
            numeroIntento = 1
        )

        val respuestasActualizadas = seguimiento.respuestas.filterNot { it.actividadId == actividad.id } + respuesta
        val seguimientoActualizado = seguimiento.copy(
            respuestas = respuestasActualizadas,
            estado = if (seguimiento.estado == EstadoAvance.FINALIZADO) EstadoAvance.FINALIZADO else EstadoAvance.EN_PROGRESO
        )

        _seguimientos.value = _seguimientos.value.filterNot {
            it.estudianteId == estudianteId && it.contenidoId == actividad.contenidoId
        } + seguimientoActualizado

        return esCorrecta
    }

    fun evaluacionFinalDe(contenidoId: String?): List<Actividad> {
        return _actividades.value.filter {
            it.contenidoId == contenidoId && it.esEvaluacionFinal
        }.sortedBy { it.orden }
    }

    fun intentosRestantes(estudianteId: String, contenidoId: String): Int {
        val usuario = _usuarioActivo.value
        val curso = usuario?.curso ?: "3° básico A"
        val asignacion = _asignaciones.value.find { it.curso == curso && it.contenidoId == contenidoId }
            ?: _asignaciones.value.find { it.contenidoId == contenidoId }
        val maxIntentos = asignacion?.maxIntentosEvaluacion ?: 2

        val seguimiento = _seguimientos.value.find { it.estudianteId == estudianteId && it.contenidoId == contenidoId }
        val intentosUsados = seguimiento?.intentosEvaluacionUsados ?: 0

        return (maxIntentos - intentosUsados).coerceAtLeast(0)
    }

    fun enviarEvaluacion(estudianteId: String, contenidoId: String, respuestasMap: Map<String, Int>) {
        val seguimiento = _seguimientos.value.find { it.estudianteId == estudianteId && it.contenidoId == contenidoId }
            ?: SeguimientoAvance(estudianteId = estudianteId, contenidoId = contenidoId)

        val nuevasRespuestas = respuestasMap.mapNotNull { (actividadId, altIndex) ->
            val actividad = actividadPorId(actividadId) ?: return@mapNotNull null
            val esCorrecta = actividad.alternativas.getOrNull(altIndex)?.esCorrecta == true
            RespuestaEstudiante(
                actividadId = actividadId,
                alternativaElegida = altIndex,
                esCorrecta = esCorrecta,
                numeroIntento = seguimiento.intentosEvaluacionUsados + 1
            )
        }

        val seguimientoActualizado = seguimiento.copy(
            respuestas = seguimiento.respuestas.filterNot { r -> respuestasMap.containsKey(r.actividadId) } + nuevasRespuestas,
            intentosEvaluacionUsados = seguimiento.intentosEvaluacionUsados + 1,
            estado = EstadoAvance.FINALIZADO
        )

        _seguimientos.value = _seguimientos.value.filterNot {
            it.estudianteId == estudianteId && it.contenidoId == contenidoId
        } + seguimientoActualizado
    }

    fun respuestasDe(estudianteId: String, contenidoId: String): List<RespuestaEstudiante> {
        return _seguimientos.value.find {
            it.estudianteId == estudianteId && it.contenidoId == contenidoId
        }?.respuestas.orEmpty()
    }

    fun generarInforme(estudianteId: String, contenidoIdParam: String? = null) {
        val usuario = _usuarioActivo.value
        if (usuario?.perfil != Perfil.DOCENTE) {
            mostrarAviso("Error: Solo el docente puede generar informes.", TipoAviso.ERROR)
            return
        }

        val contenidoId = contenidoIdParam ?: _contenidoSeleccionadoId.value
        if (contenidoId.isNullOrBlank()) {
            mostrarAviso("Aviso: Selecciona un contenido antes de generar el informe.", TipoAviso.ADVERTENCIA)
            return
        }

        val informeExistente = _informes.value.find {
            it.estudianteId == estudianteId && it.contenidoId == contenidoId
        }

        if (informeExistente?.estado == EstadoValidacion.VALIDADO) {
            mostrarAviso("Aviso: Este informe ya fue validado y no se puede regenerar.", TipoAviso.ADVERTENCIA)
            return
        }

        val seguimiento = _seguimientos.value.find {
            it.estudianteId == estudianteId && it.contenidoId == contenidoId
        }
        val respuestas = seguimiento?.respuestas.orEmpty()

        if (respuestas.isEmpty()) {
            mostrarAviso(
                "Aviso: El estudiante aún no tiene respuestas registradas para este contenido.",
                TipoAviso.ADVERTENCIA
            )
            return
        }

        val totalRespuestas = respuestas.size
        val correctas = respuestas.count { it.esCorrecta }
        val incorrectas = totalRespuestas - correctas
        val porcentaje = (correctas * 100) / totalRespuestas

        val rendimientoStr = "$correctas de $totalRespuestas correctas ($porcentaje%)"

        val fortalezas = mutableListOf<String>()
        val aspectosAReforzar = mutableListOf<String>()

        if (correctas > 0) {
            fortalezas.add("Respondió correctamente $correctas preguntas de la unidad.")
        }
        if (porcentaje >= 70) {
            fortalezas.add("Demuestra un buen nivel de comprensión en los conceptos evaluados.")
        }

        if (incorrectas > 0) {
            aspectosAReforzar.add("Se sugiere repasar y ejercitar los conceptos de las $incorrectas preguntas incorrectas.")
        }
        if (porcentaje < 70) {
            aspectosAReforzar.add("Reforzar la lectura comprensiva de los enunciados antes de contestar.")
        }

        if (fortalezas.isEmpty()) fortalezas.add("Participación activa en las actividades asignadas.")
        if (aspectosAReforzar.isEmpty()) aspectosAReforzar.add("Continuar practicando para afianzar el aprendizaje.")

        val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val nuevoInforme = InformeDocente(
            id = informeExistente?.id ?: UUID.randomUUID().toString(),
            estudianteId = estudianteId,
            contenidoId = contenidoId,
            rendimiento = rendimientoStr,
            fortalezas = fortalezas,
            aspectosAReforzar = aspectosAReforzar,
            fecha = fechaActual
        )

        val listaActualizada = _informes.value.toMutableList()
        if (informeExistente != null) {
            val index = listaActualizada.indexOf(informeExistente)
            if (index != -1) listaActualizada[index] = nuevoInforme
        } else {
            listaActualizada.add(nuevoInforme)
        }

        _informes.value = listaActualizada
        mostrarAviso("Informe generado en estado Borrador.", TipoAviso.EXITO)
    }

    fun validarInforme(informeId: String): Boolean {
        val usuario = _usuarioActivo.value
        if (usuario?.perfil != Perfil.DOCENTE) {
            mostrarAviso("Error: Solo el docente puede validar informes.", TipoAviso.ERROR)
            return false
        }

        val informeActual = _informes.value.find { it.id == informeId } ?: return false

        if (informeActual.estado == EstadoValidacion.VALIDADO) {
            mostrarAviso("Aviso: Este informe ya fue validado.", TipoAviso.INFO)
            return false
        }

        if (informeActual.estado == EstadoValidacion.BORRADOR) {
            val informeValidado = informeActual.copy(estado = EstadoValidacion.VALIDADO)
            val listaActualizada = _informes.value.toMutableList()
            val index = listaActualizada.indexOfFirst { it.id == informeId }
            if (index != -1) {
                listaActualizada[index] = informeValidado
                _informes.value = listaActualizada
                mostrarAviso("Informe validado correctamente por el docente.", TipoAviso.EXITO)
                return true
            }
        }
        return false
    }
}
