package com.mpazpro3.app

import com.mpazpro3.app.model.Actividad
import com.mpazpro3.app.model.Alternativa
import com.mpazpro3.app.model.Dificultad
import com.mpazpro3.app.model.EstadoValidacion
import com.mpazpro3.app.model.Perfil
import com.mpazpro3.app.viewmodel.MpazProViewModel
import com.mpazpro3.app.viewmodel.TipoAviso
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MpazProViewModelTest {

    @Test
    fun loginValidoEInvalido() {
        val vm = MpazProViewModel()

        val ok = vm.login("docente.3basicoA@mpazpro3.cl", "docente123")
        assertTrue(ok)
        assertEquals(Perfil.DOCENTE, vm.usuarioActivo.value?.perfil)

        vm.logout()
        val fallo = vm.login("docente.3basicoA@mpazpro3.cl", "claveMala")
        assertFalse(fallo)
        assertNotNull(vm.errorLogin.value)
    }

    @Test
    fun generarInformeSoloDocente() {
        val vm = MpazProViewModel()
        vm.entrarModoDesarrollo(Perfil.ESTUDIANTE)
        vm.seleccionarContenido("C2")

        vm.generarInforme("EST-001")

        assertTrue(vm.informes.value.isEmpty())
        assertEquals(TipoAviso.ERROR, vm.avisoUi.value?.tipo)
    }

    @Test
    fun generarInformeAvisaSiNoTieneRespuestas() {
        val vm = MpazProViewModel()
        vm.entrarModoDesarrollo(Perfil.DOCENTE)
        vm.seleccionarContenido("C2")

        vm.generarInforme("EST-001")

        assertTrue(vm.informes.value.isEmpty())
        assertEquals(TipoAviso.ADVERTENCIA, vm.avisoUi.value?.tipo)
        assertTrue(vm.avisoUi.value?.mensaje?.contains("no tiene respuestas") == true)
    }

    @Test
    fun generarInformeUsaContenidoSeleccionadoYValida() {
        val vm = MpazProViewModel()
        val actividadC1 = Actividad(
            id = "A_C1",
            contenidoId = "C1",
            enunciado = "Pregunta de prueba",
            alternativas = listOf(
                Alternativa("Correcta", true),
                Alternativa("Incorrecta", false)
            ),
            dificultad = Dificultad.FACIL,
            orden = 1
        )

        // Estudiante responde en C1 (no en C2)
        vm.responderDesafio("EST-001", actividadC1, 0)

        // Docente revisa C1 y genera el informe
        vm.entrarModoDesarrollo(Perfil.DOCENTE)
        vm.aprobarContenido("C1", "Aprobado para prueba")
        vm.asignarAlCurso("3° básico A", listOf("C1"), 3)
        vm.seleccionarContenido("C1")
        vm.generarInforme("EST-001")

        val informe = vm.informes.value.firstOrNull()
        assertNotNull(informe)
        assertEquals("C1", informe?.contenidoId)
        assertEquals(EstadoValidacion.BORRADOR, informe?.estado)

        // Validar informe (Borrador -> Validado)
        val validado = vm.validarInforme(informe!!.id)
        assertTrue(validado)
        assertEquals(EstadoValidacion.VALIDADO, vm.informes.value.first().estado)

        // Intentar regenerar un informe ya validado debe avisar y no regenerar
        vm.generarInforme("EST-001")
        assertEquals(TipoAviso.ADVERTENCIA, vm.avisoUi.value?.tipo)
        assertTrue(vm.avisoUi.value?.mensaje?.contains("ya fue validado") == true)
    }
}
