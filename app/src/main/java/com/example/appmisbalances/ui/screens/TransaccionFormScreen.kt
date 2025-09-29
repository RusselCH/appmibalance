package com.example.appmisbalances.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.appmisbalances.data.model.TipoTransaccion
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransaccionFormScreen(
    onSave: (Double, TipoTransaccion, String, String?, Long) -> Unit,
    onCancel: () -> Unit,
    transaccionInicial: TransaccionFormState? = null,
    categoriaViewModel: com.example.appmisbalances.ui.viewmodel.CategoriaViewModel
) {
    var monto by remember { mutableStateOf(transaccionInicial?.monto ?: "") }
    var tipo by remember { mutableStateOf(transaccionInicial?.tipo ?: TipoTransaccion.INGRESO) }
    var categoria by remember { mutableStateOf(transaccionInicial?.categoria ?: "") }
    var descripcion by remember { mutableStateOf(transaccionInicial?.descripcion ?: "") }
    var fecha by remember { mutableStateOf(transaccionInicial?.fecha ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var expandedDropdown by remember { mutableStateOf(false) }

    // Obtener categorías dinámicamente según el tipo seleccionado
    val categoriasDisponibles by categoriaViewModel.getNombresByTipo(tipo).collectAsState(initial = emptyList())

    // Limpiar categoría seleccionada cuando cambia el tipo
    LaunchedEffect(tipo) {
        categoria = ""
    }

    if (showDatePicker) {
        DatePickerDialogReal(
            fecha = fecha,
            onDateChange = { fecha = it; showDatePicker = false },
            onDismissRequest = { showDatePicker = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (transaccionInicial != null) "Editar Transacción" else "Nueva Transacción",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = monto,
            onValueChange = { monto = it },
            label = { Text("Monto") },
            isError = error != null && monto.isBlank(),
            modifier = Modifier.fillMaxWidth(),
            prefix = { Text("$") }
        )

        Column {
            Text("Tipo de transacción", style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = tipo == TipoTransaccion.INGRESO,
                    onClick = { tipo = TipoTransaccion.INGRESO }
                )
                Text("Ingreso", Modifier.padding(end = 16.dp))
                RadioButton(
                    selected = tipo == TipoTransaccion.GASTO,
                    onClick = { tipo = TipoTransaccion.GASTO }
                )
                Text("Gasto")
            }
        }

        ExposedDropdownMenuBox(
            expanded = expandedDropdown,
            onExpandedChange = { expandedDropdown = !expandedDropdown }
        ) {
            OutlinedTextField(
                value = categoria,
                onValueChange = { },
                readOnly = true,
                label = { Text("Categoría") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedDropdown,
                onDismissRequest = { expandedDropdown = false }
            ) {
                if (categoriasDisponibles.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No hay categorías disponibles") },
                        onClick = { }
                    )
                } else {
                    categoriasDisponibles.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                categoria = item
                                expandedDropdown = false
                            }
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción (opcional)") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fecha: ${java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(fecha))}")
        }

        if (error != null) {
            Text(
                text = error!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancelar")
            }
            Button(
                onClick = {
                    val montoDouble = monto.toDoubleOrNull()
                    when {
                        montoDouble == null || montoDouble <= 0.0 -> {
                            error = "El monto debe ser mayor a 0"
                        }
                        categoria.isBlank() -> {
                            error = "Debe seleccionar una categoría"
                        }
                        else -> {
                            error = null
                            onSave(
                                montoDouble,
                                tipo,
                                categoria,
                                descripcion.takeIf { it.isNotBlank() },
                                fecha
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Guardar")
            }
        }
    }
}

data class TransaccionFormState(
    val monto: String,
    val tipo: TipoTransaccion,
    val categoria: String,
    val descripcion: String?,
    val fecha: Long
)

@Composable
fun DatePickerDialogReal(
    fecha: Long,
    onDateChange: (Long) -> Unit,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply { timeInMillis = fecha }

    LaunchedEffect(Unit) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance()
                cal.set(year, month, dayOfMonth)
                onDateChange(cal.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            setOnDismissListener { onDismissRequest() }
            show()
        }
    }
}
