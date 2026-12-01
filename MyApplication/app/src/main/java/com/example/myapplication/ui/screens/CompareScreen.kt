package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.domain.ficha.DesempenoParser
import com.example.myapplication.ui.components.categoryStyle
import com.example.myapplication.ui.components.resumenAcustico
import com.example.myapplication.ui.components.resumenFuego
import com.example.myapplication.ui.components.resumenTermico

private val LABEL_WIDTH = 108.dp
private val COLUMN_WIDTH = 156.dp

/**
 * Comparador lado a lado de 2 o 3 fichas.
 * Destaca en cada indicador numérico la mejor alternativa (más minutos de fuego, menor U, mayor STC).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    fichas: List<FichaTecnica>,
    onBack: () -> Unit,
    onRemove: (String) -> Unit,
    onClearAll: () -> Unit,
    onFichaClick: (String) -> Unit
) {
    val desempenos = fichas.associate { it.id to DesempenoParser.de(it) }
    val mejorFuego = desempenos.values.mapNotNull { it.fuegoMinutos }.maxOrNull()
    val mejorU = desempenos.values.mapNotNull { it.transmitanciaU }.minOrNull()
    val mejorStc = desempenos.values.mapNotNull { it.stcDb }.maxOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Comparar soluciones", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${fichas.size} fichas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                },
                actions = { TextButton(onClick = onClearAll) { Text("Vaciar") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                // Columna de etiquetas
                Column {
                    Spacer(Modifier.height(112.dp))
                    listOf("Fuego", "Térmico", "Acústico", "Sistema", "Material", "Aplicación", "Medidas", "Normas")
                        .forEach { CompareLabel(it) }
                }

                fichas.forEach { ficha ->
                    val d = desempenos.getValue(ficha.id)
                    val style = categoryStyle(ficha.categoria)
                    Column(modifier = Modifier.width(COLUMN_WIDTH).padding(start = 8.dp)) {
                        // Cabecera de la columna
                        Surface(
                            onClick = { onFichaClick(ficha.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = style.color.copy(alpha = 0.12f),
                            modifier = Modifier.height(104.dp).fillMaxWidth()
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        ficha.codigo,
                                        style = MaterialTheme.typography.labelMedium.copy(color = style.color, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onRemove(ficha.id) }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Quitar ${ficha.codigo}", modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(ficha.titulo, style = MaterialTheme.typography.labelLarge, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        CompareCell(resumenFuego(ficha.resistenciaFuego), d.fuegoMinutos != null && d.fuegoMinutos == mejorFuego)
                        CompareCell(resumenTermico(ficha.aislacionTermica), d.transmitanciaU != null && d.transmitanciaU == mejorU)
                        CompareCell(resumenAcustico(ficha.aislacionAcustica), d.stcDb != null && d.stcDb == mejorStc)
                        CompareCell(ficha.sistemaConstructivo)
                        CompareCell(ficha.material)
                        CompareCell(ficha.aplicacion)
                        CompareCell(ficha.dimensionesEstandard)
                        CompareCell(ficha.normativaRelacionada.joinToString("\n"))
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Mejor valor en cada indicador. Toca una ficha para ver su detalle.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CompareLabel(text: String) {
    Box(modifier = Modifier.width(LABEL_WIDTH).height(64.dp).padding(vertical = 2.dp), contentAlignment = Alignment.CenterStart) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CompareCell(text: String, isBest: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(vertical = 2.dp)
            .background(
                if (isBest) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isBest) {
                Icon(Icons.Default.EmojiEvents, contentDescription = "Mejor valor", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text,
                style = if (isBest) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
