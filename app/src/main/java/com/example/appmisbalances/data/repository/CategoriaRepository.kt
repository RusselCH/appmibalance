package com.example.appmisbalances.data.repository

import com.example.appmisbalances.data.dao.CategoriaDao
import com.example.appmisbalances.data.model.Categoria
import com.example.appmisbalances.data.model.TipoTransaccion
import kotlinx.coroutines.flow.Flow

class CategoriaRepository(private val dao: CategoriaDao) {

    fun getCategorias(): Flow<List<Categoria>> = dao.getAll()

    fun getCategoriasByTipo(tipo: TipoTransaccion): Flow<List<Categoria>> = dao.getByTipo(tipo)

    fun getNombresByTipo(tipo: TipoTransaccion): Flow<List<String>> = dao.getNombresByTipo(tipo)

    suspend fun getById(id: Int): Categoria? = dao.getById(id)

    suspend fun insert(categoria: Categoria) = dao.insert(categoria)

    suspend fun update(categoria: Categoria) = dao.update(categoria)

    suspend fun delete(categoria: Categoria) = dao.delete(categoria)
}
