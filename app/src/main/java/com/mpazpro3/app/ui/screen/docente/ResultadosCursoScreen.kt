package com.mpazpro3.app.ui.screen.docente

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mpazpro3.app.model.Contenido
import com.mpazpro3.app.navigation.Rutas
import com.mpazpro3.app.ui.components.AvisoBanner
import com.mpazpro3.app.ui.components.BarraSuperior
import com.mpazpro3.app.ui.components.SelectorDesplegable
import com.mpazpro3.app.util.CompartirHelper
import com.mpazpro3.app.viewmodel.MpazProViewModel
import com.mpazpro3.app.viewmodel.TipoAviso

@Composable
fun ResultadosCursoScreen(navController: NavHostController, viewModel: MpazProViewModel) {
    val context = LocalContext.current
    val usuario by viewModel.usuarioActivo.collectAsState()
    val estudiantes by viewModel.estudiantes.collectAsState()
    val contenidos by viewModel.contenidos.collectAsState()
    val asignaciones by viewModel.asignaciones.collectAsState()
    val seguimientos by viewModel.seguimientos.collectAsState()
    val contenidoSeleccionadoId by viewModel.contenidoSeleccionadoId.collectAsState()
    val avisoUi by viewModel.avisoUi.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val curso = usuario?.curso.orEmpty().ifBlank { "3° básico A" }
    val contenidosDisponibles = remember(contenidos, asignaciones, curso) {
        viewModel.contenidosAsignadosAlCurso(curso)
    }

    LaunchedEffect(contenidosDisponibles, contenidoSeleccionadoId) {
        if (contenidoSeleccionadoId == null || contenidosDisponibles.none { it.id == contenidoSeleccionadoId }) {
            contenidosDisponibles.firstOrNull()?.let { viewModel.seleccionarContenido(it.id) }
        }
    }

    LaunchedEffect(avisoUi?.id) {
        avisoUi?.let { snackbarHostState.showSnackbar(it.mensaje) }
    }

    val contenidoActual = contenidosDisponibles.find { it.id == contenidoSeleccionadoId }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                val csv = viewModel.construirCsvResultados(curso, contenidoActual?.id)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
                viewModel.mostrarAviso("Archivo CSV guardado en el dispositivo.", TipoAviso.EXITO)
            } catch (e: Exception) {
                viewModel.mostrarAviso("No se pudo guardar el archivo: ${e.message}", TipoAviso.ERROR)
            }
        }
    }

    Scaffold(
        topBar = { BarraSuperior("Resultados del curso", navController) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AvisoBanner(aviso = avisoUi, onCerrar = { viewModel.limpiarAviso() })

            SelectorDesplegable<Contenido>(
                etiqueta = "Contenido que estás revisando",
                opciones = contenidosDisponibles,
                seleccion = contenidoActual,
                textoDe = { "${it.asignatura.etiqueta}: ${it.unidad}" },
                onSeleccion = { viewModel.seleccionarContenido(it.id) },
                textoVacio = "Selecciona un contenido",
                error = if (contenidoActual == null) "Selecciona un contenido" else null,
                iconoInicio = Icons.AutoMirrored.Filled.MenuBook,
                mostrarIconoValido = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        viewModel.descargarResultados(curso)
                        exportCsvLauncher.launch("resultados_${curso.replace(" ", "_")}.csv")
                    }
                ) {
                    Icon(imageVector = Icons.Filled.Download, contentDescription = null)
                    Text(" Exportar CSV")
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val csv = viewModel.construirCsvResultados(curso, contenidoActual?.id)
                        CompartirHelper.compartirTexto(context, "Resultados $curso", csv)
                    }
                ) {
                    Icon(imageVector = Icons.Filled.Share, contentDescription = null)
                    Text(" Compartir")
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(estudiantes, key = { it.id }) { estudiante ->
                    val avanceGeneral = remember(seguimientos, asignaciones, estudiante.id) {
                        viewModel.progresoGeneral(estudiante.id)
                    }
                    val avanceContenido = remember(seguimientos, estudiante.id, contenidoActual?.id) {
                        contenidoActual?.let { viewModel.progreso(estudiante.id, it.id) } ?: 0f
                    }
                    val respuestasCont = remember(seguimientos, estudiante.id, contenidoActual?.id) {
                        contenidoActual?.let { viewModel.respuestasDe(estudiante.id, it.id).size } ?: 0
                    }
                    val avanceAnimado by animateFloatAsState(targetValue = avanceContenido, label = "avanceContenido")

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                contenidoActual?.let { viewModel.seleccionarContenido(it.id) }
                                viewModel.seleccionarEstudiante(estudiante.id)
                                navController.navigate(Rutas.DOCENTE_INFORME)
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(estudiante.nombreFicticio, style = MaterialTheme.typography.titleSmall)
                            LinearProgressIndicator(progress = { avanceAnimado }, modifier = Modifier.fillMaxWidth())
                            Text(
                                "Contenido actual: ${(avanceAnimado * 100).toInt()}% ($respuestasCont resp.) · General: ${(avanceGeneral * 100).toInt()}% · Toca para informe",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
