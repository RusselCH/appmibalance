package com.example.appmisbalances.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.appmisbalances.ui.viewmodel.TransaccionViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportesScreen(viewModel: TransaccionViewModel) {
    val gastosPorCategoria by viewModel.getGastosPorCategoria().collectAsState(initial = emptyList())
    val totalGastos by viewModel.totalGastos.collectAsState()
    val totalIngresos by viewModel.totalIngresos.collectAsState()
    val balance by viewModel.balanceTotal.collectAsState()

    // --- Filtros ---
    val transacciones by viewModel.transacciones.collectAsState()
    var fechaInicio by remember { mutableStateOf<Long?>(null) }
    var fechaFin by remember { mutableStateOf<Long?>(null) }
    var categoriaSeleccionada by remember { mutableStateOf<String?>(null) }
    val transaccionesFiltradas by viewModel.transaccionesFiltradas.collectAsState()
    val categorias = transacciones.map { it.categoria }.distinct().sorted()
    val context = LocalContext.current
    var showDatePickerInicio by remember { mutableStateOf(false) }
    var showDatePickerFin by remember { mutableStateOf(false) }

    if (showDatePickerInicio) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance()
                cal.set(year, month, dayOfMonth, 0, 0, 0)
                fechaInicio = cal.timeInMillis
                showDatePickerInicio = false
            },
            fechaInicio?.let { Calendar.getInstance().apply { timeInMillis = it } }?.get(Calendar.YEAR)
                ?: calendar.get(Calendar.YEAR),
            fechaInicio?.let { Calendar.getInstance().apply { timeInMillis = it } }?.get(Calendar.MONTH)
                ?: calendar.get(Calendar.MONTH),
            fechaInicio?.let { Calendar.getInstance().apply { timeInMillis = it } }?.get(Calendar.DAY_OF_MONTH)
                ?: calendar.get(Calendar.DAY_OF_MONTH)
        ).apply { setOnCancelListener { showDatePickerInicio = false } }.show()
    }
    if (showDatePickerFin) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance()
                cal.set(year, month, dayOfMonth, 23, 59, 59)
                fechaFin = cal.timeInMillis
                showDatePickerFin = false
            },
            fechaFin?.let { Calendar.getInstance().apply { timeInMillis = it } }?.get(Calendar.YEAR)
                ?: calendar.get(Calendar.YEAR),
            fechaFin?.let { Calendar.getInstance().apply { timeInMillis = it } }?.get(Calendar.MONTH)
                ?: calendar.get(Calendar.MONTH),
            fechaFin?.let { Calendar.getInstance().apply { timeInMillis = it } }?.get(Calendar.DAY_OF_MONTH)
                ?: calendar.get(Calendar.DAY_OF_MONTH)
        ).apply { setOnCancelListener { showDatePickerFin = false } }.show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Reportes Financieros",
            style = MaterialTheme.typography.headlineMedium
        )

        // Filtros en Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Filtrar reportes", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = fechaInicio?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: "",
                    onValueChange = {},
                    label = { Text("Desde") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePickerInicio = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Seleccionar fecha inicio")
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = fechaFin?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: "",
                    onValueChange = {},
                    label = { Text("Hasta") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePickerFin = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Seleccionar fecha fin")
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                var expanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedTextField(
                        value = categoriaSeleccionada ?: "",
                        onValueChange = {},
                        label = { Text("Categoría") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().clickable { expanded = true }
                    )
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("Todas") }, onClick = {
                            categoriaSeleccionada = null
                            expanded = false
                        })
                        categorias.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = {
                                categoriaSeleccionada = cat
                                expanded = false
                            })
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        when {
                            categoriaSeleccionada != null && fechaInicio != null && fechaFin != null ->
                                viewModel.filtrarPorCategoriaYFechas(categoriaSeleccionada!!, fechaInicio!!, fechaFin!!)
                            categoriaSeleccionada != null ->
                                viewModel.filtrarPorCategoria(categoriaSeleccionada!!)
                            fechaInicio != null && fechaFin != null ->
                                viewModel.filtrarPorFechas(fechaInicio!!, fechaFin!!)
                        }
                    }, modifier = Modifier.weight(1f)) { Text("Filtrar") }
                    OutlinedButton(onClick = {
                        viewModel.limpiarFiltro()
                        fechaInicio = null
                        fechaFin = null
                        categoriaSeleccionada = null
                    }, modifier = Modifier.weight(1f)) { Text("Limpiar") }
                }
            }
        }

        // Resumen financiero
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (balance >= 0)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Balance General", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "$${String.format("%.2f", balance)}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (balance >= 0)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ingresos", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "$${String.format("%.2f", totalIngresos)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF4CAF50)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Gastos", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "$${String.format("%.2f", totalGastos)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFF44336)
                        )
                    }
                }
            }
        }

        // Gráfico y detalle
        if (gastosPorCategoria.isNotEmpty()) {
            Text(
                text = "Distribución de Gastos por Categoría",
                style = MaterialTheme.typography.titleLarge
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SimpleBarChart(
                        data = gastosPorCategoria.map {
                            BarData(it.categoria, it.total.toFloat())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    )
                }
            }
            Text(
                text = "Detalle por Categoría",
                style = MaterialTheme.typography.titleMedium
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(gastosPorCategoria) { categoria ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = categoria.categoria,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                val porcentaje = if (totalGastos > 0) {
                                    (categoria.total / totalGastos * 100)
                                } else 0.0
                                Text(
                                    text = "${String.format("%.1f", porcentaje)}% del total",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "$${String.format("%.2f", categoria.total)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay datos de gastos para mostrar.\nAgrega algunas transacciones para ver los reportes.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

data class BarData(val label: String, val value: Float)

@Composable
fun SimpleBarChart(
    data: List<BarData>,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val colors = listOf(
        Color(0xFF2196F3), Color(0xFF4CAF50), Color(0xFFFFC107),
        Color(0xFFF44336), Color(0xFF9C27B0), Color(0xFF00BCD4),
        Color(0xFFFF5722), Color(0xFF795548)
    )

    Canvas(modifier = modifier) {
        if (data.isEmpty()) return@Canvas

        val canvasWidth = size.width
        val canvasHeight = size.height
        val padding = 40.dp.toPx()
        val chartWidth = canvasWidth - (padding * 2)
        val chartHeight = canvasHeight - (padding * 2)

        val maxValue = data.maxOf { it.value }
        val barWidth = chartWidth / data.size * 0.8f
        val barSpacing = chartWidth / data.size * 0.2f

        data.forEachIndexed { index, barData ->
            val barHeight = (barData.value / maxValue) * chartHeight
            val x = padding + (index * (barWidth + barSpacing)) + (barSpacing / 2)
            val y = canvasHeight - padding - barHeight

            // Dibujar barra
            drawRect(
                color = colors[index % colors.size],
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight)
            )

            // Dibujar valor encima de la barra
            val valueText = "$${String.format("%.0f", barData.value)}"
            drawText(
                textMeasurer = textMeasurer,
                text = valueText,
                topLeft = Offset(
                    x + barWidth / 2 - 20.dp.toPx(),
                    y - 20.dp.toPx()
                )
            )

            // Dibujar etiqueta debajo de la barra
            val labelText = if (barData.label.length > 8) {
                barData.label.take(6) + ".."
            } else {
                barData.label
            }
            drawText(
                textMeasurer = textMeasurer,
                text = labelText,
                topLeft = Offset(
                    x + barWidth / 2 - 25.dp.toPx(),
                    canvasHeight - padding + 10.dp.toPx()
                )
            )
        }
    }
}
