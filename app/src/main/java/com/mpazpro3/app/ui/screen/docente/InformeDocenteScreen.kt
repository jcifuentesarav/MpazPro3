package com.mpazpro3.app.ui.screen.docente

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mpazpro3.app.model.Contenido
import com.mpazpro3.app.model.EstadoValidacion
import com.mpazpro3.app.ui.components.AvisoBanner
import com.mpazpro3.app.ui.components.BarraSuperior
import com.mpazpro3.app.ui.components.SelectorDesplegable
import com.mpazpro3.app.util.CompartirHelper
import com.mpazpro3.app.util.NotificacionHelper
import com.mpazpro3.app.viewmodel.MpazProViewModel
import com.mpazpro3.app.viewmodel.TipoAviso

@Composable
fun InformeDocenteScreen(navController: NavHostController, viewModel: MpazProViewModel) {
    val context = LocalContext.current
    val usuario by viewModel.usuarioActivo.collectAsState()
    val estudianteId by viewModel.estudianteSeleccionadoId.collectAsState()
    val contenidoSeleccionadoId by viewModel.contenidoSeleccionadoId.collectAsState()
    val contenidos by viewModel.contenidos.collectAsState()
    val asignaciones by viewModel.asignaciones.collectAsState()
    val seguimientos by viewModel.seguimientos.collectAsState()
    val informes by viewModel.informes.collectAsState()
    val avisoUi by viewModel.avisoUi.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val curso = usuario?.curso.orEmpty().ifBlank { "3° básico A" }
    val contenidosDisponibles = remember(contenidos, asignaciones, curso) {
        viewModel.contenidosAsignadosAlCurso(curso)
    }

    LaunchedEffect(contenidosDisponibles, contenidoSeleccionadoId) {
        if (contenidoSeleccionadoId == null && contenidosDisponibles.isNotEmpty()) {
            viewModel.seleccionarContenido(contenidosDisponibles.first().id)
        }
    }

    LaunchedEffect(avisoUi?.id) {
        avisoUi?.let { snackbarHostState.showSnackbar(it.mensaje) }
    }

    val estudiante = viewModel.estudiantePorId(estudianteId)
    val contenidoActual = contenidos.find { it.id == contenidoSeleccionadoId }
    val informe = remember(informes, estudianteId, contenidoSeleccionadoId) {
        informes.find { it.estudianteId == estudianteId && it.contenidoId == contenidoSeleccionadoId }
    }
    val respuestasContenido = remember(seguimientos, estudianteId, contenidoSeleccionadoId) {
        if (estudianteId != null && contenidoSeleccionadoId != null) {
            viewModel.respuestasDe(estudianteId!!, contenidoSeleccionadoId!!)
        } else {
            emptyList()
        }
    }

    var permisoNotifConcedido by remember {
        mutableStateOf(NotificacionHelper.tienePermisoNotificaciones(context))
    }
    var notificacionPendiente by remember { mutableStateOf<Pair<String, String>?>(null) }

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoNotifConcedido = concedido
        val pendiente = notificacionPendiente
        notificacionPendiente = null
        if (concedido) {
            if (pendiente != null) {
                NotificacionHelper.mostrarNotificacionInformeValidado(
                    context = context,
                    nombreEstudiante = pendiente.first,
                    nombreUnidad = pendiente.second
                )
            } else {
                viewModel.mostrarAviso("Permiso de notificaciones activado.", TipoAviso.EXITO)
            }
        } else {
            viewModel.mostrarAviso(
                "Permiso de notificaciones denegado. Puedes activarlo en Ajustes del sistema.",
                TipoAviso.ADVERTENCIA
            )
        }
    }

    Scaffold(
        topBar = { BarraSuperior("Informe pedagógico", navController) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AvisoBanner(aviso = avisoUi, onCerrar = { viewModel.limpiarAviso() })

            Text(estudiante?.nombreFicticio ?: "Estudiante", style = MaterialTheme.typography.titleLarge)
            Text(
                "Informe de uso docente. No constituye un diagnóstico ni define consecuencias académicas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SelectorDesplegable<Contenido>(
                etiqueta = "Contenido del informe",
                opciones = contenidosDisponibles,
                seleccion = contenidoActual,
                textoDe = { "${it.asignatura.etiqueta}: ${it.unidad}" },
                onSeleccion = { viewModel.seleccionarContenido(it.id) },
                textoVacio = "Selecciona un contenido",
                error = if (contenidoActual == null) "Selecciona un contenido" else null,
                iconoInicio = Icons.AutoMirrored.Filled.MenuBook,
                mostrarIconoValido = true
            )

            Text(
                text = "Respuestas registradas en este contenido: ${respuestasContenido.size}",
                style = MaterialTheme.typography.labelMedium,
                color = if (respuestasContenido.isEmpty()) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.secondary
                }
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permisoNotifConcedido) {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                ) {
                    Icon(imageVector = Icons.Filled.NotificationsActive, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Activar permiso de notificaciones")
                }
            }

            AnimatedContent(
                targetState = informe,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(350)) + scaleIn(initialScale = 0.96f, animationSpec = tween(350)))
                        .togetherWith(fadeOut(animationSpec = tween(220)) + scaleOut(targetScale = 0.96f))
                },
                label = "estadoInforme"
            ) { informeVisible ->
                if (informeVisible == null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    "Todavía no hay un informe generado para este contenido.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (respuestasContenido.isEmpty()) {
                                    Text(
                                        "El estudiante aún no registra respuestas en esta unidad.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val estId = estudianteId
                                if (estId != null) {
                                    viewModel.generarInforme(estId, contenidoSeleccionadoId)
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Filled.Assessment, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generar informe")
                        }
                    }
                } else {
                    val esValidado = informeVisible.estado == EstadoValidacion.VALIDADO

                    val cardColor by animateColorAsState(
                        targetValue = if (esValidado) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        animationSpec = tween(durationMillis = 500),
                        label = "colorTarjetaInforme"
                    )

                    val badgeBgColor by animateColorAsState(
                        targetValue = if (esValidado) {
                            Color(0xFF2E7D32)
                        } else {
                            Color(0xFFE65100)
                        },
                        animationSpec = tween(durationMillis = 500),
                        label = "colorBadgeInforme"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(animationSpec = tween(350))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AnimatedContent(
                                    targetState = informeVisible.estado,
                                    transitionSpec = {
                                        (fadeIn(tween(350)) + scaleIn(initialScale = 0.88f, animationSpec = tween(350)))
                                            .togetherWith(fadeOut(tween(200)) + scaleOut(targetScale = 0.92f))
                                    },
                                    label = "badgeEstadoValidacion"
                                ) { estado ->
                                    Surface(
                                        color = badgeBgColor,
                                        contentColor = Color.White,
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (estado == EstadoValidacion.VALIDADO) {
                                                    Icons.Filled.Verified
                                                } else {
                                                    Icons.Filled.EditNote
                                                },
                                                contentDescription = null
                                            )
                                            Text(
                                                text = estado.etiqueta,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }

                                Text("Rendimiento", style = MaterialTheme.typography.titleSmall)
                                Text(informeVisible.rendimiento)
                                Text("Fortalezas", style = MaterialTheme.typography.titleSmall)
                                informeVisible.fortalezas.forEach { Text("• $it") }
                                Text("Aspectos a reforzar", style = MaterialTheme.typography.titleSmall)
                                informeVisible.aspectosAReforzar.forEach { Text("• $it") }
                                Text("Fecha: ${informeVisible.fecha}", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        AnimatedVisibility(
                            visible = !esValidado,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val validado = viewModel.validarInforme(informeVisible.id)
                                    if (validado) {
                                        val nombreEst = estudiante?.nombreFicticio ?: "Estudiante"
                                        val nombreUnidad = contenidoActual?.unidad ?: "Contenido"
                                        if (NotificacionHelper.tienePermisoNotificaciones(context)) {
                                            NotificacionHelper.mostrarNotificacionInformeValidado(
                                                context = context,
                                                nombreEstudiante = nombreEst,
                                                nombreUnidad = nombreUnidad
                                            )
                                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificacionPendiente = nombreEst to nombreUnidad
                                            permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                }
                            ) {
                                Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Validar informe")
                            }
                        }

                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                CompartirHelper.compartirInforme(
                                    context = context,
                                    estudiante = estudiante,
                                    contenido = contenidoActual,
                                    informe = informeVisible
                                )
                            }
                        ) {
                            Icon(imageVector = Icons.Filled.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compartir informe")
                        }
                    }
                }
            }
        }
    }
}
