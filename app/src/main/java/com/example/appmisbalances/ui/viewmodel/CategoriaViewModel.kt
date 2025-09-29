package com.example.appmisbalances.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmisbalances.data.database.AppDatabase
import com.example.appmisbalances.data.model.Categoria
import com.example.appmisbalances.data.model.TipoTransaccion
import com.example.appmisbalances.data.repository.CategoriaRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoriaViewModel(app: Application) : AndroidViewModel(app) {
    private val repository: CategoriaRepository

    val categorias: StateFlow<List<Categoria>>
    val categoriasIngresos: StateFlow<List<Categoria>>
    val categoriasGastos: StateFlow<List<Categoria>>

    init {
        val dao = AppDatabase.getDatabase(app).categoriaDao()
        repository = CategoriaRepository(dao)

        categorias = repository.getCategorias().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        categoriasIngresos = repository.getCategoriasByTipo(TipoTransaccion.INGRESO).stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        categoriasGastos = repository.getCategoriasByTipo(TipoTransaccion.GASTO).stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    fun agregarCategoria(categoria: Categoria) = viewModelScope.launch {
        repository.insert(categoria)
    }

    fun actualizarCategoria(categoria: Categoria) = viewModelScope.launch {
        repository.update(categoria)
    }

    fun eliminarCategoria(categoria: Categoria) = viewModelScope.launch {
        repository.delete(categoria)
    }

    fun getNombresByTipo(tipo: TipoTransaccion) = repository.getNombresByTipo(tipo)
}
