package com.example.rotacionganadoapp.ui.potreros

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rotacionganadoapp.data.database.AppDatabase
import com.example.rotacionganadoapp.data.database.repository.PotreroRepository
import com.example.rotacionganadoapp.data.entities.Potrero
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PotreroViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.obtenerBaseDatos(application)

    private val repository = PotreroRepository(
        database.potreroDao(),
        database.historialRotacionDao()
    )

    val potreros = repository.obtenerPotreros()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun eliminarPotrero(potrero: Potrero) {
        viewModelScope.launch {
            repository.eliminarPotrero(potrero)
        }
    }

    init {
        insertarPotrerosIniciales()
    }

    private fun insertarPotrerosIniciales() {
        viewModelScope.launch {
            val lista = repository.obtenerPotreros().first()
            if (lista.isEmpty()) {
                repository.insertarPotrero(Potrero(nombre = "Potrero Norte", medidaMts2 = 1200.0, fechaCreacion = "2026-06-18"))
                repository.insertarPotrero(Potrero(nombre = "Potrero Sur", medidaMts2 = 1500.0, fechaCreacion = "2026-06-18"))
                repository.insertarPotrero(Potrero(nombre = "Potrero Este", medidaMts2 = 1800.0, fechaCreacion = "2026-06-18"))
                repository.insertarPotrero(Potrero(nombre = "Potrero Oeste", medidaMts2 = 1100.0, fechaCreacion = "2026-06-18"))
                repository.insertarPotrero(Potrero(nombre = "Potrero Central", medidaMts2 = 2000.0, fechaCreacion = "2026-06-18"))
            }
        }
    }

    suspend fun obtenerEstadoParaFecha(potreroId: Int, fecha: String): String {
        return try {
            val historial = repository.obtenerEstadoPorFecha(potreroId, fecha)
            historial?.estado ?: "VERDE"
        } catch (e: Exception) {
            "VERDE"
        }
    }
}