package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.data.models.HerramientaCalculo
import com.example.myapplication.data.models.NormativaItem
import com.example.myapplication.domain.tools.CalculosSimulados
import java.util.Locale

/**
 * Hoja inferior con el detalle de una norma y las soluciones del catálogo que la citan.
 * Cierra el ciclo de navegación transversal: ficha -> norma -> otras fichas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NormativaSheet(
    normativa: NormativaItem,
    fichasRelacionadas: List<FichaTecnica>,
    onFichaClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showDoc by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SheetHeader(icon = Icons.Default.Gavel, overline = normativa.categoria, title = normativa.codigo)
            Text(normativa.titulo, style = MaterialTheme.typography.titleMedium)
            Text(normativa.descripcion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (showDoc) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "Vista previa simulada de ${normativa.enlaceDocumento}. En el MVP no se distribuyen documentos normativos reales.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                OutlinedButton(onClick = { showDoc = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Ver resumen de la norma (simulado)")
                }
            }

            HorizontalDivider()
            Text(
                "Soluciones que aplican esta norma (${fichasRelacionadas.size})",
                style = MaterialTheme.typography.titleSmall
            )
            fichasRelacionadas.forEach { ficha ->
                FichaLinkRow(ficha = ficha, onClick = { onFichaClick(ficha.id) })
            }
        }
    }
}

/**
 * Hoja inferior con una herramienta de cálculo simulada.
 * Los resultados son aproximaciones didácticas (no reemplazan el cálculo profesional).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HerramientaSheet(
    herramienta: HerramientaCalculo,
    fichasRelacionadas: List<FichaTecnica>,
    onFichaClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SheetHeader(icon = Icons.Default.Build, overline = herramienta.tipo, title = herramienta.nombre)
            Text(herramienta.descripcion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (herramienta.id) {
                        "herr_1" -> CalculadoraU()
                        "herr_2" -> PredimensionadorViga()
                        else -> VerificadorCarbonatacion()
                    }
                }
            }
            Text(
                "Cálculo simulado con fórmulas simplificadas, solo para fines académicos.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (fichasRelacionadas.isNotEmpty()) {
                HorizontalDivider()
                Text("Fichas donde se usa (${fichasRelacionadas.size})", style = MaterialTheme.typography.titleSmall)
                fichasRelacionadas.forEach { ficha ->
                    FichaLinkRow(ficha = ficha, onClick = { onFichaClick(ficha.id) })
                }
            }
        }
    }
}

@Composable
private fun CalculadoraU() {
    var espesor by remember { mutableFloatStateOf(80f) }
    val u = CalculosSimulados.transmitanciaMuro(espesor.toDouble())
    SliderInput("Espesor de aislación (lana mineral)", espesor, 0f..200f, "${espesor.toInt()} mm") { espesor = it }
    ResultText("Transmitancia U ≈ ${fmt(u)} W/m²K")
    val cumple = CalculosSimulados.zonasQueCumplen(u)
    Text(
        text = if (cumple.isEmpty()) "No cumple exigencia OGUC para muros en ninguna zona."
        else "Cumple exigencia de muros OGUC en zonas: ${cumple.joinToString()}",
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun PredimensionadorViga() {
    var luz by remember { mutableFloatStateOf(6f) }
    val altura = CalculosSimulados.alturaVigaMle(luz.toDouble())
    SliderInput("Luz libre de la viga", luz, 2f..12f, "${fmt(luz.toDouble(), 1)} m") { luz = it }
    ResultText("Altura sugerida ≈ ${altura} mm")
    Text("Regla práctica L/17 redondeada a láminas de 45 mm.", style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun VerificadorCarbonatacion() {
    var minutos by remember { mutableFloatStateOf(60f) }
    var seccion by remember { mutableFloatStateOf(160f) }
    val carbonizado = CalculosSimulados.profundidadCarbonizada(minutos.toDouble())
    val residual = CalculosSimulados.seccionResidual(seccion.toDouble(), minutos.toDouble())
    SliderInput("Tiempo de exposición al fuego", minutos, 15f..120f, "${minutos.toInt()} min") { minutos = it }
    SliderInput("Espesor del elemento (expuesto por 1 cara)", seccion, 60f..300f, "${seccion.toInt()} mm") { seccion = it }
    ResultText("Profundidad carbonizada ≈ ${fmt(carbonizado, 0)} mm")
    Text(
        text = if (residual > 0) "Sección residual ≈ ${fmt(residual, 0)} mm" else "El elemento se consumiría completamente.",
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun SliderInput(label: String, value: Float, range: ClosedFloatingPointRange<Float>, valueText: String, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Text(valueText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
    Slider(value = value, onValueChange = onChange, valueRange = range)
}

@Composable
private fun ResultText(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary)
}

private fun fmt(value: Double, decimals: Int = 2): String = String.format(Locale.US, "%.${decimals}f", value)

@Composable
private fun SheetHeader(icon: ImageVector, overline: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(10.dp).size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(overline.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun FichaLinkRow(ficha: FichaTecnica, onClick: () -> Unit) {
    val style = categoryStyle(ficha.categoria)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(style.icon, contentDescription = null, tint = style.color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(ficha.codigo, style = MaterialTheme.typography.labelMedium.copy(color = style.color, fontWeight = FontWeight.Bold))
                Text(ficha.titulo, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "Abrir ficha", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
