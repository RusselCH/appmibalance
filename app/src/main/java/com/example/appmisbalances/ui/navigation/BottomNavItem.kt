package com.example.appmisbalances.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val title: String
) {
    object Home : BottomNavItem(
        route = "dashboard",
        icon = Icons.Default.Home,
        title = "Inicio"
    )

    object Add : BottomNavItem(
        route = "form",
        icon = Icons.Default.Add,
        title = "Agregar"
    )

    object Categories : BottomNavItem(
        route = "categorias",
        icon = Icons.Default.Category,
        title = "Categorías"
    )

    object Reports : BottomNavItem(
        route = "reportes",
        icon = Icons.Default.ShowChart,
        title = "Reportes"
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Add,
    BottomNavItem.Categories,
    BottomNavItem.Reports
)
