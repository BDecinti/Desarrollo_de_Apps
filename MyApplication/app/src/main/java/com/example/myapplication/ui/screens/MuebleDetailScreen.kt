package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Park
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.ConstruccionBasica
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.muebleStyle
import com.example.myapplication.ui.components.readableAccent

/**
 * Detalle completo de un mueble o proyecto: resumen, todos los consejos de armado
 * (numerados, en orden) y las maderas recomendadas con su porqué.
 */
@Composable
fun MuebleDetailScreen(
    construccion: ConstruccionBasica,
    onBack: () -> Unit
) {
    val style = muebleStyle(construccion.categoria)
    val accent = readableAccent(style.color)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(construccion.categoria) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a la lista")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ---------- Encabezado ----------
            Surface(shape = RoundedCornerShape(24.dp), color = Color.Transparent) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(style.color, lerp(style.color, Color.Black, 0.32f))))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = Color.White.copy(alpha = 0.2f), shape = CircleShape) {
                        Icon(style.icon, contentDescription = null, tint = Color.White, modifier = Modifier.padding(12.dp).size(28.dp))
                    }
                    Text(
                        construccion.titulo,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                        Box(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            DifficultyMeter(construccion.dificultadEjecucion, tint = Color.White)
                        }
                    }
                    Text(
                        construccion.descripcion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }

            // ---------- Resumen ----------
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryTile(
                    value = "${construccion.consejosConstruccion.size}",
                    label = "Consejos de armado",
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
                SummaryTile(
                    value = "${construccion.recomendacionesMadera.size}",
                    label = "Maderas recomendadas",
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
            }

            // ---------- Consejos ----------
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    icon = Icons.Default.CheckCircle,
                    title = "Consejos de armado",
                    subtitle = "Sigue el orden para un mejor resultado",
                    accent = accent
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        construccion.consejosConstruccion.forEachIndexed { i, consejo ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                                Surface(color = style.color.copy(alpha = 0.16f), shape = CircleShape) {
                                    Text(
                                        "${i + 1}",
                                        style = MaterialTheme.typography.labelMedium.copy(color = accent, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                Text(consejo, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // ---------- Maderas ----------
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    icon = Icons.Default.Park,
                    title = "Maderas recomendadas",
                    subtitle = "Según clima y utilidad",
                    accent = accent
                )
                construccion.recomendacionesMadera.forEach { rec -> RecomendacionMaderaCard(rec) }
            }
        }
    }
}

@Composable
private fun SummaryTile(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = accent.copy(alpha = 0.10f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = accent))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
