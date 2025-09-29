package com.example.appmisbalances.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.migration.Migration
import com.example.appmisbalances.data.dao.TransaccionDao
import com.example.appmisbalances.data.dao.CategoriaDao
import com.example.appmisbalances.data.model.Transaccion
import com.example.appmisbalances.data.model.Categoria
import com.example.appmisbalances.data.model.TipoTransaccion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Database(
    entities = [Transaccion::class, Categoria::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(TipoTransaccionConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transaccionDao(): TransaccionDao
    abstract fun categoriaDao(): CategoriaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mi_balance_database"
                )
                .fallbackToDestructiveMigration() // Para desarrollo, en producción usar migrations
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Insertar categorías por defecto
            INSTANCE?.let { database ->
                CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    populateDatabase(database.categoriaDao())
                }
            }
        }

        suspend fun populateDatabase(categoriaDao: CategoriaDao) {
            // Categorías por defecto para ingresos
            categoriaDao.insert(Categoria(nombre = "Salario", tipo = TipoTransaccion.INGRESO))
            categoriaDao.insert(Categoria(nombre = "Freelance", tipo = TipoTransaccion.INGRESO))
            categoriaDao.insert(Categoria(nombre = "Inversiones", tipo = TipoTransaccion.INGRESO))
            categoriaDao.insert(Categoria(nombre = "Otros Ingresos", tipo = TipoTransaccion.INGRESO))

            // Categorías por defecto para gastos
            categoriaDao.insert(Categoria(nombre = "Comida", tipo = TipoTransaccion.GASTO))
            categoriaDao.insert(Categoria(nombre = "Transporte", tipo = TipoTransaccion.GASTO))
            categoriaDao.insert(Categoria(nombre = "Entretenimiento", tipo = TipoTransaccion.GASTO))
            categoriaDao.insert(Categoria(nombre = "Compras", tipo = TipoTransaccion.GASTO))
            categoriaDao.insert(Categoria(nombre = "Salud", tipo = TipoTransaccion.GASTO))
            categoriaDao.insert(Categoria(nombre = "Educación", tipo = TipoTransaccion.GASTO))
            categoriaDao.insert(Categoria(nombre = "Servicios", tipo = TipoTransaccion.GASTO))
            categoriaDao.insert(Categoria(nombre = "Otros Gastos", tipo = TipoTransaccion.GASTO))
        }
    }
}

class TipoTransaccionConverter {
    @TypeConverter
    fun fromTipoTransaccion(tipo: TipoTransaccion): String = tipo.name

    @TypeConverter
    fun toTipoTransaccion(value: String): TipoTransaccion = TipoTransaccion.valueOf(value)
}
