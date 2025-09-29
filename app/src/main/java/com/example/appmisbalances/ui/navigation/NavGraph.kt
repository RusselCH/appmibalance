package com.example.appmisbalances.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Form : Screen("form?transaccionId={transaccionId}") {
        fun createRoute(transaccionId: Int? = null) =
            if (transaccionId != null) "form?transaccionId=$transaccionId" else "form"
    }
    object Reportes : Screen("reportes")
}
