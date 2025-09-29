package com.example.appmisbalances.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appmisbalances.data.model.TipoTransaccion
import com.example.appmisbalances.ui.viewmodel.TransaccionViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: TransaccionViewModel,
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onReportesClick: () -> Unit
) {
    val transacciones by viewModel.transacciones.collectAsState()
    val balance by viewModel.balanceTotal.collectAsState()
    val ingresos by viewModel.totalIngresos.collectAsState()
    val gastos by viewModel.totalGastos.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var transaccionToDelete by remember { mutableStateOf<com.example.appmisbalances.data.model.Transaccion?>(null) }

    // --- Filtros ---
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
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mi Balance",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onReportesClick) {
                Icon(Icons.Default.ShowChart, contentDescription = "Ver reportes")
            }
        }

        // Filtros en Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Filtrar transacciones", style = MaterialTheme.typography.titleMedium)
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

        // Cards de resumen financiero
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Balance Total
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = if (balance >= 0)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Saldo",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (balance >= 0)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        "$${String.format(Locale.US, "%.2f", balance)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (balance >= 0)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Ingresos
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E8)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Ingresos", style = MaterialTheme.typography.labelMedium, color = Color(0xFF2E7D32))
                    Text(
                        "$${String.format(Locale.US, "%.2f", ingresos)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
            }

            // Gastos
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Gastos", style = MaterialTheme.typography.labelMedium, color = Color(0xFFC62828))
                    Text(
                        "$${String.format(Locale.US, "%.2f", gastos)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828)
                    )
                }
            }
        }

        // Lista de transacciones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Transacciones Recientes",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                "${transacciones.size} transacciones",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val listaParaMostrar = if (transaccionesFiltradas.isNotEmpty()) transaccionesFiltradas else transacciones
        if (listaParaMostrar.isEmpty()) {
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
                        text = "No hay transacciones.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listaParaMostrar) { transaccion ->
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = transaccion.categoria,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                if (!transaccion.descripcion.isNullOrBlank()) {
                                    Text(
                                        text = transaccion.descripcion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                        .format(Date(transaccion.fecha)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (transaccion.tipo == TipoTransaccion.INGRESO) "+" else "-"}$${String.format(Locale.US, "%.2f", transaccion.monto)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (transaccion.tipo == TipoTransaccion.INGRESO)
                                        Color(0xFF2E7D32)
                                    else
                                        Color(0xFFC62828)
                                )
                                Row {
                                    IconButton(
                                        onClick = { onEditClick(transaccion.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Editar",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            transaccionToDelete = transaccion
                                            showDeleteDialog = true
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Botón flotante para agregar transacción
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        FloatingActionButton(onClick = onAddClick, modifier = Modifier.padding(16.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Agregar transacción")
        }
    }

    // Dialog de confirmación para eliminar
    if (showDeleteDialog && transaccionToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar transacción") },
            text = { Text("¿Estás seguro de que deseas eliminar esta transacción?") },
            confirmButton = {
                Button(
                    onClick = {
                        transaccionToDelete?.let { viewModel.eliminarTransaccion(it) }
                        showDeleteDialog = false
                        transaccionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDeleteDialog = false
                        transaccionToDelete = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
