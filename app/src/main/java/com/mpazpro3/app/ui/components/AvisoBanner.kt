package com.mpazpro3.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mpazpro3.app.viewmodel.AvisoUi
import com.mpazpro3.app.viewmodel.TipoAviso

@Composable
fun AvisoBanner(
    aviso: AvisoUi?,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = aviso != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        if (aviso != null) {
            val colorFondo = when (aviso.tipo) {
                TipoAviso.EXITO -> MaterialTheme.colorScheme.secondaryContainer
                TipoAviso.ADVERTENCIA -> MaterialTheme.colorScheme.tertiaryContainer
                TipoAviso.ERROR -> MaterialTheme.colorScheme.errorContainer
                TipoAviso.INFO -> MaterialTheme.colorScheme.primaryContainer
            }
            val colorTexto = when (aviso.tipo) {
                TipoAviso.EXITO -> MaterialTheme.colorScheme.onSecondaryContainer
                TipoAviso.ADVERTENCIA -> MaterialTheme.colorScheme.onTertiaryContainer
                TipoAviso.ERROR -> MaterialTheme.colorScheme.onErrorContainer
                TipoAviso.INFO -> MaterialTheme.colorScheme.onPrimaryContainer
            }
            val icono = when (aviso.tipo) {
                TipoAviso.EXITO -> Icons.Filled.CheckCircle
                TipoAviso.ADVERTENCIA -> Icons.Filled.Warning
                TipoAviso.ERROR -> Icons.Filled.Error
                TipoAviso.INFO -> Icons.Filled.Info
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = colorFondo,
                    contentColor = colorTexto
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = aviso.tipo.name
                    )
                    Text(
                        text = aviso.mensaje,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onCerrar) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar aviso"
                        )
                    }
                }
            }
        }
    }
}
