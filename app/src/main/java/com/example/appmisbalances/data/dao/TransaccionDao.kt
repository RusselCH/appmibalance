package com.example.appmisbalances.data.dao

import androidx.room.*
import com.example.appmisbalances.data.model.Transaccion
import kotlinx.coroutines.flow.Flow

@Dao
interface TransaccionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaccion: Transaccion)

    @Update
    suspend fun update(transaccion: Transaccion)

    @Delete
    suspend fun delete(transaccion: Transaccion)

    @Query("SELECT * FROM transacciones ORDER BY fecha DESC")
    fun getAll(): Flow<List<Transaccion>>

    @Query("SELECT * FROM transacciones WHERE id = :id")
    fun getById(id: Int): Flow<Transaccion?>

    @Query("SELECT SUM(CASE WHEN tipo = 'INGRESO' THEN monto ELSE -monto END) FROM transacciones")
    fun getBalanceTotal(): Flow<Double?>

    @Query("SELECT SUM(monto) FROM transacciones WHERE tipo = 'INGRESO'")
    fun getTotalIngresos(): Flow<Double?>

    @Query("SELECT SUM(monto) FROM transacciones WHERE tipo = 'GASTO'")
    fun getTotalGastos(): Flow<Double?>

    @Query("SELECT * FROM transacciones WHERE strftime('%m', datetime(fecha/1000, 'unixepoch')) = :mes AND strftime('%Y', datetime(fecha/1000, 'unixepoch')) = :anio ORDER BY fecha DESC")
    fun getByMesAnio(mes: String, anio: String): Flow<List<Transaccion>>

    @Query("SELECT categoria, SUM(monto) as total FROM transacciones WHERE tipo = 'GASTO' GROUP BY categoria")
    fun getGastosPorCategoria(): Flow<List<CategoriaTotal>>

    @Query("SELECT * FROM transacciones WHERE fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha DESC")
    fun getByFechaRange(fechaInicio: Long, fechaFin: Long): Flow<List<Transaccion>>

    @Query("SELECT * FROM transacciones WHERE categoria = :categoria ORDER BY fecha DESC")
    fun getByCategoria(categoria: String): Flow<List<Transaccion>>

    @Query("SELECT * FROM transacciones WHERE categoria = :categoria AND fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha DESC")
    fun getByCategoriaYFechas(categoria: String, fechaInicio: Long, fechaFin: Long): Flow<List<Transaccion>>
}

data class CategoriaTotal(
    val categoria: String,
    val total: Double
)
