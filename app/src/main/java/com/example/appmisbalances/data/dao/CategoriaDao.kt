package com.example.appmisbalances.data.dao

import androidx.room.*
import com.example.appmisbalances.data.model.Categoria
import com.example.appmisbalances.data.model.TipoTransaccion
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(categoria: Categoria)

    @Update
    suspend fun update(categoria: Categoria)

    @Delete
    suspend fun delete(categoria: Categoria)

    @Query("SELECT * FROM categorias ORDER BY tipo, nombre")
    fun getAll(): Flow<List<Categoria>>

    @Query("SELECT * FROM categorias WHERE tipo = :tipo ORDER BY nombre")
    fun getByTipo(tipo: TipoTransaccion): Flow<List<Categoria>>

    @Query("SELECT nombre FROM categorias WHERE tipo = :tipo ORDER BY nombre")
    fun getNombresByTipo(tipo: TipoTransaccion): Flow<List<String>>

    @Query("SELECT * FROM categorias WHERE id = :id")
    suspend fun getById(id: Int): Categoria?
}
