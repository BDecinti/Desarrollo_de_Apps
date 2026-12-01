package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.domain.ficha.DesempenoParser

/** Pastilla compacta con ícono + valor (por ejemplo "F-60"). */
@Composable
fun PerformanceBadge(
    icon: ImageVector,
    text: String,
    color: Color,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val accent = readableAccent(color)
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = contentDescription, tint = accent, modifier = Modifier.size(14.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        }
    }
}

/** Fila con los tres indicadores clave de una ficha (fuego, térmico, acústico). */
@Composable
fun PerformanceRow(ficha: FichaTecnica, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PerformanceBadge(
            icon = Icons.Default.LocalFireDepartment,
            text = resumenFuego(ficha.resistenciaFuego),
            color = PerformanceColors.fuego,
            contentDescription = "Resistencia al fuego"
        )
        PerformanceBadge(
            icon = Icons.Default.Thermostat,
            text = resumenTermico(ficha.aislacionTermica),
            color = PerformanceColors.termico,
            contentDescription = "Aislación térmica"
        )
        PerformanceBadge(
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            text = resumenAcustico(ficha.aislacionAcustica),
            color = PerformanceColors.acustico,
            contentDescription = "Aislación acústica"
        )
    }
}

/** "F-60 (Cálculo por ...)" -> "F-60" */
fun resumenFuego(texto: String): String =
    DesempenoParser.fuegoMinutos(texto)?.let { "F-$it" } ?: "N/A"

/** "U = 0.35 W/m²K (...)" -> "U 0.35" */
fun resumenTermico(texto: String): String =
    DesempenoParser.transmitancia(texto)?.let { "U $it" } ?: "N/A"

/** "STC 52 dB / Ln,w 58 dB" -> "STC 52" */
fun resumenAcustico(texto: String): String =
    DesempenoParser.stc(texto)?.let { "STC $it" } ?: "N/A"

/** "U = 0.35 W/m²K (Cumple ...)" -> "U = 0.35 W/m²K"; "STC 52 dB / Ln,w 58 dB" -> "STC 52 dB" */
fun resumenCorto(texto: String): String = texto.substringBefore(" (").substringBefore(" /").trim()
