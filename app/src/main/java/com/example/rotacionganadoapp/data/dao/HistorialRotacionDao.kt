package com.example.rotacionganadoapp.data.dao

import androidx.room.*
import com.example.rotacionganadoapp.data.entities.HistorialRotacion
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialRotacionDao {

    @Query("SELECT * FROM historial_rotacion WHERE potreroId = :potreroId ORDER BY fechaInicio DESC")
    fun obtenerHistorialPorPotrero(potreroId: Int): Flow<List<HistorialRotacion>>

    @Query("SELECT * FROM historial_rotacion ORDER BY fechaInicio DESC")
    fun obtenerTodoHistorial(): Flow<List<HistorialRotacion>>

    @Query("""
        SELECT * FROM historial_rotacion 
        WHERE potreroId = :potreroId 
        AND :fecha BETWEEN fechaInicio AND fechaFin
        LIMIT 1
    """)
    suspend fun obtenerEstadoPorFecha(potreroId: Int, fecha: String): HistorialRotacion?

    @Insert
    suspend fun insertarHistorial(historial: HistorialRotacion): Long

    @Query("DELETE FROM historial_rotacion WHERE potreroId = :potreroId")
    suspend fun eliminarHistorialPorPotrero(potreroId: Int)
}