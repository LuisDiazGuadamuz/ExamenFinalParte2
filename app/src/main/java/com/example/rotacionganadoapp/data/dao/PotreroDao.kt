package com.example.rotacionganadoapp.data.dao

import androidx.room.*
import com.example.rotacionganadoapp.data.entities.Potrero
import kotlinx.coroutines.flow.Flow

@Dao
interface PotreroDao {

    @Query("SELECT * FROM potreros ORDER BY nombre ASC")
    fun obtenerPotreros(): Flow<List<Potrero>>

    @Query("SELECT * FROM potreros WHERE id = :id")
    suspend fun obtenerPotreroPorId(id: Int): Potrero?

    @Insert
    suspend fun insertarPotrero(potrero: Potrero): Long

    @Update
    suspend fun actualizarPotrero(potrero: Potrero)

    @Delete
    suspend fun eliminarPotrero(potrero: Potrero)
}