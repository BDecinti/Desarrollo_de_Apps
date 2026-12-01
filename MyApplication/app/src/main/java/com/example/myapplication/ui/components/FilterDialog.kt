package com.example.myapplication.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.repository.FichaRepository

/**
 * Filtros avanzados del catálogo en una hoja inferior. Cada cambio se aplica al instante y el botón
 * principal muestra en vivo cuántas fichas quedan, para que el usuario sepa el efecto antes de cerrar.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    selectedSistema: String,
    selectedMaterial: String,
    selectedAplicacion: String,
    resultCount: Int,
    onSistemaSelected: (String) -> Unit,
    onMaterialSelected: (String) -> Unit,
    onAplicacionSelected: (String) -> Unit,
    onResetFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Filtros", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onResetFilters) { Text("Limpiar") }
        }
        // Los grupos se desplazan; el botón de resultados queda siempre visible abajo
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            FilterGroup(
                title = "Sistema constructivo",
                options = FichaRepository.sistemasConstructivos,
                selected = selectedSistema,
                allValue = FichaRepository.TODOS,
                onSelect = onSistemaSelected
            )
            FilterGroup(
                title = "Material de estructura",
                options = FichaRepository.materiales,
                selected = selectedMaterial,
                allValue = FichaRepository.TODOS,
                onSelect = onMaterialSelected
            )
            FilterGroup(
                title = "Aplicación / ubicación",
                options = FichaRepository.aplicaciones,
                selected = selectedAplicacion,
                allValue = FichaRepository.TODAS,
                onSelect = onAplicacionSelected
            )
        }

        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 2.dp) {
            Button(
                onClick = onDismiss,
                enabled = resultCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .heightIn(min = 52.dp)
            ) {
                AnimatedContent(targetState = resultCount, label = "ResultCount") { count ->
                    Text(
                        when (count) {
                            0 -> "Sin resultados: ajusta los filtros"
                            1 -> "Ver 1 resultado"
                            else -> "Ver $count resultados"
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(
    title: String,
    options: List<String>,
    selected: String,
    allValue: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                val isSelected = selected == option
                FilterChip(
                    selected = isSelected,
                    // Tocar de nuevo una opción activa la desmarca y vuelve a "Todos"
                    onClick = { onSelect(if (isSelected && option != allValue) allValue else option) },
                    label = { Text(option) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null
                )
            }
        }
    }
}
