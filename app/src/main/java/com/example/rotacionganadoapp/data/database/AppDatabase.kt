package com.example.rotacionganadoapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.rotacionganadoapp.data.dao.HistorialRotacionDao
import com.example.rotacionganadoapp.data.dao.PotreroDao
import com.example.rotacionganadoapp.data.entities.Potrero
import com.example.rotacionganadoapp.data.entities.HistorialRotacion

@Database(
    entities = [Potrero::class, HistorialRotacion::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun potreroDao(): PotreroDao
    abstract fun historialRotacionDao(): HistorialRotacionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun obtenerBaseDatos(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rotacion_ganado_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instancia
                instancia
            }
        }
    }
}