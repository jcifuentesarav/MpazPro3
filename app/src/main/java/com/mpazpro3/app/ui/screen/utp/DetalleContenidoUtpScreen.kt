package com.mpazpro3.app.ui.screen.utp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mpazpro3.app.ui.components.AvisoBanner
import com.mpazpro3.app.ui.components.BarraSuperior
import com.mpazpro3.app.viewmodel.MpazProViewModel

@Composable
fun DetalleContenidoUtpScreen(navController: NavHostController, viewModel: MpazProViewModel) {
    val seleccionadoId by viewModel.contenidoSeleccionadoId.collectAsState()
    val contenidos by viewModel.contenidos.collectAsState()
    val avisoUi by viewModel.avisoUi.collectAsState()
    val contenido = contenidos.find { it.id == seleccionadoId }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(avisoUi?.id) {
        avisoUi?.let {
            snackbarHostState.showSnackbar(it.mensaje)
        }
    }

    Scaffold(
        topBar = { BarraSuperior("Revisar contenido", navController) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        if (contenido == null) {
            Text("Contenido no encontrado.", modifier = Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }
        val recursos = viewModel.recursosDe(contenido.id)
        var observacion by remember(contenido.id) { mutableStateOf(contenido.observacionUtp) }
        var intentoRechazo by remember(contenido.id) { mutableStateOf(false) }

        val obsTrim = observacion.trim()
        val obsError = if (intentoRechazo && obsTrim.length < 5) {
            "Ingresa una observación de al menos 5 caracteres para rechazar."
        } else {
            null
        }
        val obsValida = obsTrim.length >= 5

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AvisoBanner(aviso = avisoUi, onCerrar = { viewModel.limpiarAviso() })

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(contenido.unidad, style = MaterialTheme.typography.titleLarge)
                    Dato("Nivel", contenido.nivel)
                    Dato("Asignatura", contenido.asignatura.etiqueta)
                    Dato("Objetivo de Aprendizaje", contenido.objetivoAprendizaje)
                    Dato("Código OA", contenido.codigoOA ?: "Sin código")
                    Dato("Eje curricular", contenido.ejeCurricular)
                    Dato("Recurso de referencia", contenido.recursoReferencia)
                    Dato("Estado", contenido.estado.etiqueta)
                }
            }

            Text("Recursos didácticos (${recursos.size})", style = MaterialTheme.typography.titleSmall)
            if (recursos.isEmpty()) {
                Text("Este contenido todavía no tiene recursos.", style = MaterialTheme.typography.bodySmall)
            }
            recursos.forEach { recurso ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(recurso.titulo, style = MaterialTheme.typography.titleSmall)
                        Text(recurso.explicacion, style = MaterialTheme.typography.bodySmall)
                        Text(
                            if (recurso.audioDisponible) "Incluye audio de apoyo" else "Sin audio de apoyo",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            OutlinedTextField(
                value = observacion,
                onValueChange = {
                    observacion = it
                    if (obsTrim.length >= 5) intentoRechazo = false
                },
                label = { Text("Observación de UTP") },
                minLines = 2,
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.EditNote, contentDescription = null)
                },
                trailingIcon = {
                    when {
                        obsError != null -> Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Observación inválida",
                            tint = MaterialTheme.colorScheme.error
                        )
                        obsValida -> Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Observación válida",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                isError = obsError != null,
                supportingText = {
                    if (obsError != null) {
                        Text(obsError, color = MaterialTheme.colorScheme.error)
                    } else {
                        Text("Opcional al aprobar; obligatorio al rechazar (mín. 5 caracteres).")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        intentoRechazo = false
                        viewModel.aprobarContenido(contenido.id, obsTrim)
                    }
                ) { Text("Aprobar") }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        intentoRechazo = true
                        if (obsTrim.length >= 5) {
                            viewModel.rechazarContenido(contenido.id, obsTrim)
                        }
                    }
                ) { Text("Rechazar") }
            }
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Text("$etiqueta: $valor", style = MaterialTheme.typography.bodyMedium)
}
