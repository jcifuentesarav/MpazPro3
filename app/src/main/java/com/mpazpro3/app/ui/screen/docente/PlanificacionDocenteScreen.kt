package com.mpazpro3.app.ui.screen.docente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mpazpro3.app.ui.components.AvisoBanner
import com.mpazpro3.app.ui.components.BarraSuperior
import com.mpazpro3.app.viewmodel.MpazProViewModel
import com.mpazpro3.app.viewmodel.TipoAviso

@Composable
fun PlanificacionDocenteScreen(navController: NavHostController, viewModel: MpazProViewModel) {
    val usuario by viewModel.usuarioActivo.collectAsState()
    val todos by viewModel.contenidos.collectAsState()
    val avisoUi by viewModel.avisoUi.collectAsState()
    val disponibles = remember(todos) { viewModel.contenidosDisponiblesParaAsignar() }
    val snackbarHostState = remember { SnackbarHostState() }

    var seleccionados by remember { mutableStateOf(setOf<String>()) }
    var maxIntentosTexto by remember { mutableStateOf("2") }
    var intentoEnvio by remember { mutableStateOf(false) }

    val maxIntentosNum = maxIntentosTexto.toIntOrNull()
    val intentosError = when {
        maxIntentosNum == null -> "Ingresa un número"
        maxIntentosNum < 1 || maxIntentosNum > 10 -> "Debe estar entre 1 y 10"
        else -> null
    }
    val seleccionError = if (intentoEnvio && seleccionados.isEmpty()) {
        "Selecciona al menos un contenido aprobado."
    } else {
        null
    }

    LaunchedEffect(avisoUi?.id) {
        avisoUi?.let { snackbarHostState.showSnackbar(it.mensaje) }
    }

    Scaffold(
        topBar = { BarraSuperior("Planificación docente", navController) },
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (seleccionError != null) Icons.Filled.Error else Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = when {
                        seleccionError != null -> MaterialTheme.colorScheme.error
                        seleccionados.isNotEmpty() -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Text(
                    "1. Selecciona los objetivos aprobados (${seleccionados.size})",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            if (seleccionError != null) {
                Text(
                    seleccionError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(disponibles) { contenido ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = contenido.id in seleccionados,
                                onCheckedChange = { marcado ->
                                    seleccionados = if (marcado) {
                                        seleccionados + contenido.id
                                    } else {
                                        seleccionados - contenido.id
                                    }
                                }
                            )
                            Column {
                                Text(contenido.asignatura.etiqueta, style = MaterialTheme.typography.labelMedium)
                                Text(contenido.objetivoAprendizaje, style = MaterialTheme.typography.bodyMedium)
                                Text(contenido.estado.etiqueta, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            Text("2. Máximo de intentos de la evaluación final", style = MaterialTheme.typography.titleSmall)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        val actual = maxIntentosNum ?: 2
                        if (actual > 1) maxIntentosTexto = (actual - 1).toString()
                    }
                ) { Text("−") }

                OutlinedTextField(
                    value = maxIntentosTexto,
                    onValueChange = { valor ->
                        if (valor.length <= 2 && valor.all { it.isDigit() }) {
                            maxIntentosTexto = valor
                        }
                    },
                    label = { Text("Intentos") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Repeat, contentDescription = null)
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = if (intentosError != null) Icons.Filled.Error else Icons.Filled.CheckCircle,
                            contentDescription = if (intentosError != null) "Valor inválido" else "Valor válido",
                            tint = if (intentosError != null) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        )
                    },
                    isError = intentosError != null,
                    supportingText = intentosError?.let { err ->
                        { Text(err, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.weight(1f).width(140.dp)
                )

                OutlinedButton(
                    onClick = {
                        val actual = maxIntentosNum ?: 2
                        if (actual < 10) maxIntentosTexto = (actual + 1).toString()
                    }
                ) { Text("+") }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    intentoEnvio = true
                    if (seleccionados.isEmpty()) {
                        viewModel.mostrarAviso(
                            "Selecciona al menos un objetivo aprobado para asignar.",
                            TipoAviso.ADVERTENCIA
                        )
                        return@Button
                    }
                    if (intentosError != null || maxIntentosNum == null) {
                        viewModel.mostrarAviso(
                            "Corrige el número de intentos (entre 1 y 10).",
                            TipoAviso.ERROR
                        )
                        return@Button
                    }
                    viewModel.asignarAlCurso(
                        usuario?.curso.orEmpty().ifBlank { "3° básico A" },
                        seleccionados.toList(),
                        maxIntentosNum
                    )
                    seleccionados = emptySet()
                    intentoEnvio = false
                }
            ) { Text("3. Asignar a mi curso") }
        }
    }
}
