package com.mpazpro3.app.ui.screen.estudiante

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mpazpro3.app.navigation.Rutas
import com.mpazpro3.app.ui.components.AvisoBanner
import com.mpazpro3.app.ui.components.BarraSuperior
import com.mpazpro3.app.util.AudioApoyoHelper
import com.mpazpro3.app.viewmodel.AvisoUi
import com.mpazpro3.app.viewmodel.MpazProViewModel
import com.mpazpro3.app.viewmodel.TipoAviso

@Composable
fun MaterialScreen(navController: NavHostController, viewModel: MpazProViewModel) {
    val context = LocalContext.current
    val contenidoId by viewModel.contenidoSeleccionadoId.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()
    val contenido = viewModel.contenidoPorId(contenidoId)
    val recursos = viewModel.recursosDe(contenidoId)

    val audioHelper = remember(context) { AudioApoyoHelper(context) }
    val reproduciendo by audioHelper.reproduciendo.collectAsState()
    var recursoEnReproduccionId by remember { mutableStateOf<String?>(null) }
    var avisoAudio by remember { mutableStateOf<AvisoUi?>(null) }

    DisposableEffect(audioHelper) {
        onDispose { audioHelper.liberar() }
    }

    Scaffold(topBar = { BarraSuperior(contenido?.asignatura?.etiqueta ?: "Material", navController) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AvisoBanner(aviso = avisoAudio, onCerrar = { avisoAudio = null })

            if (recursos.isEmpty()) {
                Text("Todavía no hay material para este contenido.", style = MaterialTheme.typography.bodyLarge)
            }

            recursos.forEach { recurso ->
                val estaHablandoEste = reproduciendo && recursoEnReproduccionId == recurso.id

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(recurso.titulo, style = MaterialTheme.typography.headlineSmall)
                        Text(recurso.explicacion, style = MaterialTheme.typography.bodyLarge)

                        if (recurso.descripcionImagen != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(recurso.descripcionImagen, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        if (recurso.audioDisponible) {
                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (estaHablandoEste) {
                                        audioHelper.detener()
                                        recursoEnReproduccionId = null
                                    } else {
                                        val guion = "${recurso.titulo}. ${recurso.explicacion}. Ejemplo: ${recurso.ejemplo}"
                                        val iniciado = audioHelper.reproducir(guion)
                                        if (iniciado) {
                                            recursoEnReproduccionId = recurso.id
                                            avisoAudio = null
                                        } else {
                                            avisoAudio = AvisoUi(
                                                "No fue posible reproducir el audio de apoyo en este dispositivo.",
                                                TipoAviso.ADVERTENCIA
                                            )
                                        }
                                    }
                                }
                            ) {
                                AnimatedContent(targetState = estaHablandoEste, label = "iconoAudio") { hablando ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (hablando) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(if (hablando) "Detener audio de apoyo" else "Escuchar audio de apoyo")
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = estaHablandoEste,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "Reproduciendo audio de apoyo...",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Text("Ejemplo", style = MaterialTheme.typography.titleMedium)
                        Text(recurso.ejemplo, style = MaterialTheme.typography.bodyLarge)
                        Text("Instrucciones", style = MaterialTheme.typography.titleMedium)
                        Text(recurso.instrucciones, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                onClick = {
                    audioHelper.detener()
                    val id = contenidoId
                    if (id != null) viewModel.confirmarMaterialRevisado(usuario?.id.orEmpty(), id)
                    navController.navigate(Rutas.ESTUDIANTE_DESAFIOS)
                }
            ) { Text("¡Listo! Ir a los desafíos", style = MaterialTheme.typography.titleMedium) }
        }
    }
}
