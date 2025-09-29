package com.example.appmisbalances.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmisbalances.data.database.AppDatabase
import com.example.appmisbalances.data.model.Transaccion
import com.example.appmisbalances.data.repository.TransaccionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransaccionViewModel(app: Application) : AndroidViewModel(app) {
    private val repository: TransaccionRepository

    val transacciones: StateFlow<List<Transaccion>>
    val balanceTotal: StateFlow<Double>
    val totalIngresos: StateFlow<Double>
    val totalGastos: StateFlow<Double>

    private val _transaccionEdit = MutableStateFlow<Transaccion?>(null)
    val transaccionEdit: StateFlow<Transaccion?> = _transaccionEdit

    private val _transaccionesFiltradas = MutableStateFlow<List<Transaccion>>(emptyList())
    val transaccionesFiltradas: StateFlow<List<Transaccion>> = _transaccionesFiltradas

    init {
        val dao = AppDatabase.getDatabase(app).transaccionDao()
        repository = TransaccionRepository(dao)

        transacciones = repository.getTransacciones().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        balanceTotal = repository.getBalanceTotal().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )

        totalIngresos = repository.getTotalIngresos().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )

        totalGastos = repository.getTotalGastos().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )
    }

    fun agregarTransaccion(transaccion: Transaccion) = viewModelScope.launch {
        repository.insert(transaccion)
    }

    fun actualizarTransaccion(transaccion: Transaccion) = viewModelScope.launch {
        repository.update(transaccion)
    }

    fun eliminarTransaccion(transaccion: Transaccion) = viewModelScope.launch {
        repository.delete(transaccion)
    }

    fun cargarTransaccion(id: Int) {
        viewModelScope.launch {
            repository.getTransaccionById(id).collect { transaccion ->
                _transaccionEdit.value = transaccion
            }
        }
    }

    fun limpiarTransaccionEdit() {
        _transaccionEdit.value = null
    }

    fun getGastosPorCategoria() = repository.getGastosPorCategoria()

    fun filtrarPorFechas(fechaInicio: Long, fechaFin: Long) {
        viewModelScope.launch {
            repository.getTransaccionesPorFechaRange(fechaInicio, fechaFin).collect {
                _transaccionesFiltradas.value = it
            }
        }
    }

    fun filtrarPorCategoria(categoria: String) {
        viewModelScope.launch {
            repository.getTransaccionesPorCategoria(categoria).collect {
                _transaccionesFiltradas.value = it
            }
        }
    }

    fun filtrarPorCategoriaYFechas(categoria: String, fechaInicio: Long, fechaFin: Long) {
        viewModelScope.launch {
            repository.getTransaccionesPorCategoriaYFechas(categoria, fechaInicio, fechaFin).collect {
                _transaccionesFiltradas.value = it
            }
        }
    }

    fun limpiarFiltro() {
        _transaccionesFiltradas.value = emptyList()
    }
}
