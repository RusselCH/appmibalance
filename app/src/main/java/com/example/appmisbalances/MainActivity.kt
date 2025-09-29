package com.example.appmisbalances

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.appmisbalances.ui.navigation.BottomNavItem
import com.example.appmisbalances.ui.navigation.bottomNavItems
import com.example.appmisbalances.ui.navigation.Screen
import com.example.appmisbalances.ui.screens.DashboardScreen
import com.example.appmisbalances.ui.screens.TransaccionFormScreen
import com.example.appmisbalances.ui.screens.TransaccionFormState
import com.example.appmisbalances.ui.screens.ReportesScreen
import com.example.appmisbalances.ui.screens.CategoriasScreen
import com.example.appmisbalances.ui.viewmodel.TransaccionViewModel
import com.example.appmisbalances.ui.viewmodel.CategoriaViewModel
import com.example.appmisbalances.ui.theme.AppmisbalancesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppmisbalancesTheme {
                MiBalanceApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiBalanceApp() {
    val navController = rememberNavController()
    val transaccionViewModel: TransaccionViewModel = viewModel()
    val categoriaViewModel: CategoriaViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Solo mostrar la barra inferior en las pantallas principales
            if (currentRoute in listOf("dashboard", "categorias", "reportes")) {
                BottomNavigationBar(
                    navController = navController,
                    currentRoute = currentRoute
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Dashboard
            composable(BottomNavItem.Home.route) {
                DashboardScreen(
                    viewModel = transaccionViewModel,
                    onAddClick = {
                        navController.navigate(Screen.Form.createRoute())
                    },
                    onEditClick = { transaccionId ->
                        navController.navigate(Screen.Form.createRoute(transaccionId))
                    },
                    onReportesClick = {
                        navController.navigate(BottomNavItem.Reports.route)
                    }
                )
            }

            // Formulario de transacción
            composable(
                route = Screen.Form.route,
                arguments = listOf(
                    navArgument("transaccionId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val transaccionId = backStackEntry.arguments?.getInt("transaccionId") ?: -1

                if (transaccionId != -1) {
                    LaunchedEffect(transaccionId) {
                        transaccionViewModel.cargarTransaccion(transaccionId)
                    }
                } else {
                    LaunchedEffect(Unit) {
                        transaccionViewModel.limpiarTransaccionEdit()
                    }
                }

                val transaccionEdit by transaccionViewModel.transaccionEdit.collectAsState()

                TransaccionFormScreen(
                    onSave = { monto, tipo, categoria, descripcion, fecha ->
                        if (transaccionId != -1 && transaccionEdit != null) {
                            transaccionViewModel.actualizarTransaccion(
                                transaccionEdit!!.copy(
                                    monto = monto,
                                    tipo = tipo,
                                    categoria = categoria,
                                    descripcion = descripcion,
                                    fecha = fecha
                                )
                            )
                        } else {
                            transaccionViewModel.agregarTransaccion(
                                com.example.appmisbalances.data.model.Transaccion(
                                    monto = monto,
                                    tipo = tipo,
                                    categoria = categoria,
                                    descripcion = descripcion,
                                    fecha = fecha
                                )
                            )
                        }
                        navController.popBackStack()
                    },
                    onCancel = {
                        navController.popBackStack()
                    },
                    transaccionInicial = transaccionEdit?.let { transaccion ->
                        TransaccionFormState(
                            monto = transaccion.monto.toString(),
                            tipo = transaccion.tipo,
                            categoria = transaccion.categoria,
                            descripcion = transaccion.descripcion,
                            fecha = transaccion.fecha
                        )
                    },
                    categoriaViewModel = categoriaViewModel
                )
            }

            // Pantalla Categorías
            composable(BottomNavItem.Categories.route) {
                CategoriasScreen(viewModel = categoriaViewModel)
            }

            // Pantalla Reportes
            composable(BottomNavItem.Reports.route) {
                ReportesScreen(viewModel = transaccionViewModel)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    navController: androidx.navigation.NavController,
    currentRoute: String?
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = { Text(item.title) },
                selected = isSelected,
                onClick = {
                    if (item.route == BottomNavItem.Add.route) {
                        // El botón "Agregar" navega al formulario
                        navController.navigate(Screen.Form.createRoute())
                    } else {
                        navController.navigate(item.route) {
                            // Evitar múltiples copias de la misma pantalla
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
