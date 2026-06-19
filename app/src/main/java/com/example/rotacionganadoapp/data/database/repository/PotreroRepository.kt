package com.example.rotacionganadoapp.data.database.repository

import com.example.rotacionganadoapp.data.dao.HistorialRotacionDao
import com.example.rotacionganadoapp.data.dao.PotreroDao
import com.example.rotacionganadoapp.data.entities.Potrero
import kotlinx.coroutines.flow.Flow
import com.example.rotacionganadoapp.data.entities.HistorialRotacion

class PotreroRepository(
    private val potreroDao: PotreroDao,
    private val historialRotacionDao: HistorialRotacionDao
) {

    fun obtenerPotreros(): Flow<List<Potrero>> {
        return potreroDao.obtenerPotreros()
    }

    suspend fun obtenerPotreroPorId(id: Int): Potrero? {
        return potreroDao.obtenerPotreroPorId(id)
    }

    suspend fun insertarPotrero(potrero: Potrero) {
        potreroDao.insertarPotrero(potrero)
    }

    suspend fun actualizarPotrero(potrero: Potrero) {
        potreroDao.actualizarPotrero(potrero)
    }

    suspend fun eliminarPotrero(potrero: Potrero) {
        historialRotacionDao.eliminarHistorialPorPotrero(potrero.id)
        potreroDao.eliminarPotrero(potrero)
    }
    fun obtenerTodoHistorial(): Flow<List<HistorialRotacion>> {
        return historialRotacionDao.obtenerTodoHistorial()
    }

    fun obtenerHistorialPorPotrero(potreroId: Int): Flow<List<HistorialRotacion>> {
        return historialRotacionDao.obtenerHistorialPorPotrero(potreroId)
    }

    suspend fun obtenerEstadoPorFecha(potreroId: Int, fecha: String): HistorialRotacion? {
        return historialRotacionDao.obtenerEstadoPorFecha(potreroId, fecha)
    }

    suspend fun insertarHistorial(historial: HistorialRotacion) {
        historialRotacionDao.insertarHistorial(historial)
    }
}