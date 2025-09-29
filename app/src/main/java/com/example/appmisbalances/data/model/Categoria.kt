package com.example.appmisbalances.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categorias")
data class Categoria(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val tipo: TipoTransaccion, // INGRESO o GASTO
    val icono: String? = null, // Para futuras mejoras
    val color: String? = null  // Para futuras mejoras
)
