package com.example.appmisbalances.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appmisbalances.data.model.Categoria
import com.example.appmisbalances.data.model.TipoTransaccion
import com.example.appmisbalances.ui.viewmodel.CategoriaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasScreen(
    viewModel: CategoriaViewModel
) {
    val categorias by viewModel.categorias.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var categoriaToDelete by remember { mutableStateOf<Categoria?>(null) }
    var selectedTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Categorías",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar categoría")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs para filtrar por tipo
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Todas") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Ingresos") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Gastos") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lista de categorías filtrada
        val categoriasFiltradas = when (selectedTab) {
            1 -> categorias.filter { it.tipo == TipoTransaccion.INGRESO }
            2 -> categorias.filter { it.tipo == TipoTransaccion.GASTO }
            else -> categorias
        }

        if (categoriasFiltradas.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay categorías.\n¡Agrega tu primera categoría!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categoriasFiltradas) { categoria ->
                    CategoriaItem(
                        categoria = categoria,
                        onDeleteClick = {
                            categoriaToDelete = categoria
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    // Dialog para agregar categoría
    if (showAddDialog) {
        AddCategoriaDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { nombre, tipo ->
                viewModel.agregarCategoria(Categoria(nombre = nombre, tipo = tipo))
                showAddDialog = false
            }
        )
    }

    // Dialog para confirmar eliminación
    if (showDeleteDialog && categoriaToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar categoría") },
            text = { Text("¿Estás seguro de que deseas eliminar '${categoriaToDelete!!.nombre}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        categoriaToDelete?.let { viewModel.eliminarCategoria(it) }
                        showDeleteDialog = false
                        categoriaToDelete = null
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
                        categoriaToDelete = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun CategoriaItem(
    categoria: Categoria,
    onDeleteClick: () -> Unit
) {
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
                    text = categoria.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = categoria.tipo.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (categoria.tipo == TipoTransaccion.INGRESO)
                        Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }

            IconButton(
                onClick = onDeleteClick,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCategoriaDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, TipoTransaccion) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(TipoTransaccion.GASTO) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Categoría") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        error = null
                    },
                    label = { Text("Nombre de la categoría") },
                    isError = error != null,
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text("Tipo", style = MaterialTheme.typography.bodyMedium)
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

                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        nombre.isBlank() -> error = "El nombre no puede estar vacío"
                        nombre.length < 2 -> error = "El nombre debe tener al menos 2 caracteres"
                        else -> {
                            error = null
                            onConfirm(nombre.trim(), tipo)
                        }
                    }
                }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
