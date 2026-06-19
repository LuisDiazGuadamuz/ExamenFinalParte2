package com.example.rotacionganadoapp.ui.rotacion

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rotacionganadoapp.data.database.AppDatabase
import com.example.rotacionganadoapp.data.database.repository.PotreroRepository
import com.example.rotacionganadoapp.data.entities.HistorialRotacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class RotacionViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.obtenerBaseDatos(application)

    private val repository = PotreroRepository(
        database.potreroDao(),
        database.historialRotacionDao()
    )

    private val _listaRotacion = MutableStateFlow<List<PotreroRotacionItem>>(emptyList())
    val listaRotacion: StateFlow<List<PotreroRotacionItem>> = _listaRotacion

    @RequiresApi(Build.VERSION_CODES.O)
    private var fechaSeleccionada: String = LocalDate.now().toString()

    @RequiresApi(Build.VERSION_CODES.O)
    fun cargarEstadoPorFecha(fecha: String) {
        fechaSeleccionada = fecha

        viewModelScope.launch {
            val potreros = repository.obtenerPotreros().first()

            val lista = potreros.map { potrero ->
                val historial = repository.obtenerEstadoPorFecha(potrero.id, fecha)

                val estado = historial?.estado ?: "VERDE"

                PotreroRotacionItem(
                    potrero = potrero,
                    estado = estado,
                    seleccionado = false
                )
            }

            _listaRotacion.value = lista
        }
    }

    fun alternarSeleccion(item: PotreroRotacionItem) {
        _listaRotacion.value = _listaRotacion.value.map {
            if (it.potrero.id == item.potrero.id) {
                it.copy(seleccionado = !it.seleccionado)
            } else {
                it
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun cargarGanadoEnSeleccionados() {
        viewModelScope.launch {
            val seleccionados = _listaRotacion.value.filter { it.seleccionado }

            seleccionados.forEach { item ->
                val fechaInicioRojo = LocalDate.parse(fechaSeleccionada)
                val fechaFinRojo = fechaInicioRojo.plusDays(4)

                val fechaInicioAnaranjado = fechaFinRojo.plusDays(1)
                val fechaFinAnaranjado = fechaInicioAnaranjado.plusDays(14)

                repository.insertarHistorial(
                    HistorialRotacion(
                        potreroId = item.potrero.id,
                        estado = "ROJO",
                        fechaInicio = fechaInicioRojo.toString(),
                        fechaFin = fechaFinRojo.toString()
                    )
                )

                repository.insertarHistorial(
                    HistorialRotacion(
                        potreroId = item.potrero.id,
                        estado = "ANARANJADO",
                        fechaInicio = fechaInicioAnaranjado.toString(),
                        fechaFin = fechaFinAnaranjado.toString()
                    )
                )
            }

            cargarEstadoPorFecha(fechaSeleccionada)
        }
    }

    suspend fun obtenerHistorialTexto(potreroId: Int): String {
        val historial = repository.obtenerHistorialPorPotrero(potreroId).first()

        if (historial.isEmpty()) {
            return "Este potrero no tiene historial de rotación registrado."
        }

        return historial.joinToString(separator = "\n\n") { registro ->
            when (registro.estado) {
                "ROJO" -> "ROJO - Con ganado\nInicio: ${registro.fechaInicio}\nFin: ${registro.fechaFin}"
                "ANARANJADO" -> "ANARANJADO - En recuperación\nInicio: ${registro.fechaInicio}\nFin: ${registro.fechaFin}"
                else -> "${registro.estado}\nInicio: ${registro.fechaInicio}\nFin: ${registro.fechaFin}"
            }
        }
    }
}