package com.mpazpro3.app.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.mpazpro3.app.R
import com.mpazpro3.app.model.Perfil
import com.mpazpro3.app.viewmodel.MpazProViewModel

@Composable
fun LoginScreen(
    viewModel: MpazProViewModel,
    onIngresar: (Perfil) -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var claveVisible by remember { mutableStateOf(false) }
    var usuarioTocado by remember { mutableStateOf(false) }
    var claveTocada by remember { mutableStateOf(false) }
    var intentoEnvio by remember { mutableStateOf(false) }
    val errorCredenciales by viewModel.errorLogin.collectAsState()

    val usuarioTrim = usuario.trim()
    val usuarioError = when {
        !(usuarioTocado || intentoEnvio) -> null
        usuarioTrim.isEmpty() -> "Ingresa tu usuario o correo"
        usuarioTrim.length < 3 -> "Debe tener al menos 3 caracteres"
        usuarioTrim.contains(" ") -> "No debe contener espacios"
        else -> null
    }
    val usuarioValido = usuarioTrim.length >= 3 && !usuarioTrim.contains(" ")

    val claveError = when {
        !(claveTocada || intentoEnvio) -> null
        clave.isEmpty() -> "Ingresa tu clave"
        clave.length < 4 -> "La clave debe tener al menos 4 caracteres"
        else -> null
    }
    val claveValida = clave.length >= 4

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_escuela),
                contentDescription = "Logo Escuela Escritora Marcela Paz",
                modifier = Modifier.size(110.dp)
            )
            Text("MPAZ PRO 3°", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Escuela Escritora Marcela Paz",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = usuario,
                onValueChange = {
                    usuario = it
                    usuarioTocado = true
                    if (errorCredenciales != null) viewModel.limpiarErrorLogin()
                },
                label = { Text("Usuario o correo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Person, contentDescription = null)
                },
                trailingIcon = {
                    when {
                        usuarioError != null -> Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Usuario inválido",
                            tint = MaterialTheme.colorScheme.error
                        )
                        usuarioValido -> Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Usuario válido",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                isError = usuarioError != null,
                supportingText = usuarioError?.let { msg ->
                    { Text(msg, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clave,
                onValueChange = {
                    clave = it
                    claveTocada = true
                    if (errorCredenciales != null) viewModel.limpiarErrorLogin()
                },
                label = { Text("Clave") },
                singleLine = true,
                visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Lock, contentDescription = null)
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        when {
                            claveError != null -> Icon(
                                imageVector = Icons.Filled.Error,
                                contentDescription = "Clave inválida",
                                tint = MaterialTheme.colorScheme.error
                            )
                            claveValida -> Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Clave válida",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(onClick = { claveVisible = !claveVisible }) {
                            Icon(
                                imageVector = if (claveVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (claveVisible) "Ocultar clave" else "Mostrar clave"
                            )
                        }
                    }
                },
                isError = claveError != null,
                supportingText = claveError?.let { msg ->
                    { Text(msg, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(
                visible = errorCredenciales != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Error, contentDescription = null)
                        Text(errorCredenciales.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    intentoEnvio = true
                    usuarioTocado = true
                    claveTocada = true
                    if (usuarioValido && claveValida) {
                        if (viewModel.login(usuarioTrim, clave)) {
                            viewModel.usuarioActivo.value?.perfil?.let(onIngresar)
                        }
                    }
                }
            ) { Text("Ingresar") }

            // ---- SOLO PARA DESARROLLO ---- TODO(equipo): eliminar antes de la entrega final.
            Text(
                "Modo desarrollo (entrar sin login):",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Perfil.entries.forEach { perfil ->
                TextButton(onClick = {
                    viewModel.entrarModoDesarrollo(perfil)
                    onIngresar(perfil)
                }) { Text("Entrar como ${perfil.etiqueta}") }
            }
        }
    }
}
