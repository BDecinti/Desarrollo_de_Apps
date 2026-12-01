package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.domain.recommendation.CriteriosRecomendacion
import com.example.myapplication.domain.recommendation.FichaRecommender
import com.example.myapplication.domain.recommendation.Prioridad
import com.example.myapplication.domain.recommendation.UsoObjetivo
import com.example.myapplication.ui.components.PerformanceRow
import com.example.myapplication.ui.components.categoryStyle

/**
 * Asistente de recomendación simulado: el usuario indica qué necesita resolver
 * y la app sugiere las fichas más pertinentes, explicando el porqué de cada una.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AssistantScreen(
    fichas: List<FichaTecnica>,
    onClose: () -> Unit,
    onFichaClick: (String) -> Unit
) {
    var uso by remember { mutableStateOf<UsoObjetivo?>(null) }
    var prioridad by remember { mutableStateOf<Prioridad?>(null) }
    var fuegoMinimo by remember { mutableIntStateOf(0) }

    val resultados = remember(uso, prioridad, fuegoMinimo, fichas) {
        val u = uso
        val p = prioridad
        if (u != null && p != null) {
            FichaRecommender.recomendar(fichas, CriteriosRecomendacion(u, p, fuegoMinimo))
        } else null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asistente de soluciones") },
                navigationIcon = {
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = "Cerrar asistente") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                "Responde dos preguntas y te sugerimos las fichas más adecuadas de la muestra.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            StepTitle(1, "¿Qué necesitas resolver?")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UsoObjetivo.entries.forEach { opcion ->
                    FilterChip(selected = uso == opcion, onClick = { uso = opcion }, label = { Text(opcion.label) })
                }
            }

            StepTitle(2, "¿Qué es lo más importante?")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Prioridad.entries.forEach { opcion ->
                    FilterChip(selected = prioridad == opcion, onClick = { prioridad = opcion }, label = { Text(opcion.label) })
                }
            }

            StepTitle(3, "Exigencia mínima de fuego (opcional)")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 30, 60, 90).forEach { min ->
                    FilterChip(
                        selected = fuegoMinimo == min,
                        onClick = { fuegoMinimo = min },
                        label = { Text(if (min == 0) "Sin exigencia" else "F-$min") }
                    )
                }
            }

            HorizontalDivider()

            when {
                resultados == null -> Text(
                    "Elige una opción en los pasos 1 y 2 para ver recomendaciones.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                resultados.isEmpty() -> Text(
                    "Ninguna ficha de la muestra cumple esos criterios. Prueba bajando la exigencia de fuego.",
                    style = MaterialTheme.typography.bodyMedium
                )
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Recomendadas para ti", style = MaterialTheme.typography.titleMedium)
                    }
                    resultados.forEachIndexed { index, rec ->
                        val style = categoryStyle(rec.ficha.categoria)
                        ElevatedCard(
                            onClick = { onFichaClick(rec.ficha.id) },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = style.color) {
                                        Text(
                                            "#${index + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        rec.ficha.codigo,
                                        style = MaterialTheme.typography.labelMedium.copy(color = style.color, fontWeight = FontWeight.Bold)
                                    )
                                }
                                Text(rec.ficha.titulo, style = MaterialTheme.typography.titleSmall)
                                rec.motivos.forEach { motivo ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            Icons.Default.TaskAlt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(motivo, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                PerformanceRow(rec.ficha)
                            }
                        }
                    }
                    Text(
                        "Recomendación simulada con reglas simples sobre datos de prueba.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StepTitle(numero: Int, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
            Text(
                "$numero",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(texto, style = MaterialTheme.typography.titleMedium)
    }
}
