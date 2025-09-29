package com.example.appmisbalances.data.repository

import com.example.appmisbalances.data.dao.CategoriaTotal
import com.example.appmisbalances.data.dao.TransaccionDao
import com.example.appmisbalances.data.model.Transaccion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransaccionRepository(private val dao: TransaccionDao) {

    fun getTransacciones(): Flow<List<Transaccion>> = dao.getAll()

    fun getTransaccionById(id: Int): Flow<Transaccion?> = dao.getById(id)

    fun getBalanceTotal(): Flow<Double> = dao.getBalanceTotal().map { it ?: 0.0 }

    fun getTotalIngresos(): Flow<Double> = dao.getTotalIngresos().map { it ?: 0.0 }

    fun getTotalGastos(): Flow<Double> = dao.getTotalGastos().map { it ?: 0.0 }

    fun getTransaccionesPorMesAnio(mes: String, anio: String): Flow<List<Transaccion>> =
        dao.getByMesAnio(mes, anio)

    fun getGastosPorCategoria(): Flow<List<CategoriaTotal>> = dao.getGastosPorCategoria()

    fun getTransaccionesPorFechaRange(fechaInicio: Long, fechaFin: Long): Flow<List<Transaccion>> =
        dao.getByFechaRange(fechaInicio, fechaFin)

    fun getTransaccionesPorCategoria(categoria: String): Flow<List<Transaccion>> =
        dao.getByCategoria(categoria)

    fun getTransaccionesPorCategoriaYFechas(categoria: String, fechaInicio: Long, fechaFin: Long): Flow<List<Transaccion>> =
        dao.getByCategoriaYFechas(categoria, fechaInicio, fechaFin)

    suspend fun insert(transaccion: Transaccion) = dao.insert(transaccion)

    suspend fun update(transaccion: Transaccion) = dao.update(transaccion)

    suspend fun delete(transaccion: Transaccion) = dao.delete(transaccion)
}
