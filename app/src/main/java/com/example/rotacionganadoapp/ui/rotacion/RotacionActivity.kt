package com.example.rotacionganadoapp.ui.rotacion

import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rotacionganadoapp.databinding.ActivityRotacionBinding
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar

class RotacionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRotacionBinding
    private val viewModel: RotacionViewModel by viewModels()
    private lateinit var adapter: RotacionAdapter

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRotacionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarRecyclerView()
        configurarFecha()
        configurarBotonCargarGanado()
        observarLista()
    }

    private fun configurarRecyclerView() {
        adapter = RotacionAdapter(
            lista = emptyList(),
            onClick = { item ->
                viewModel.alternarSeleccion(item)
            },
            onLongClick = { item ->
                mostrarHistorialDelPotrero(item)
            }
        )

        binding.rvRotacion.layoutManager = LinearLayoutManager(this)
        binding.rvRotacion.adapter = adapter
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun configurarFecha() {
        val fechaActual = LocalDate.now().toString()
        binding.etFechaRotacion.setText(fechaActual)
        viewModel.cargarEstadoPorFecha(fechaActual)

        binding.etFechaRotacion.setOnClickListener {
            val calendario = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val fecha = LocalDate.of(year, month + 1, dayOfMonth).toString()
                    binding.etFechaRotacion.setText(fecha)
                    viewModel.cargarEstadoPorFecha(fecha)
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun configurarBotonCargarGanado() {
        binding.btnCargarGanado.setOnClickListener {
            val seleccionados = viewModel.listaRotacion.value.filter { it.seleccionado }

            if (seleccionados.isEmpty()) {
                Toast.makeText(this, "Seleccione al menos un potrero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.cargarGanadoEnSeleccionados()
            Toast.makeText(this, "Ganado cargado en potreros seleccionados", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observarLista() {
        lifecycleScope.launch {
            viewModel.listaRotacion.collect { lista ->
                adapter.actualizarLista(lista)
            }
        }
    }

    private fun mostrarHistorialDelPotrero(item: PotreroRotacionItem) {
        lifecycleScope.launch {
            val historialTexto = viewModel.obtenerHistorialTexto(item.potrero.id)

            AlertDialog.Builder(this@RotacionActivity)
                .setTitle("Historial: ${item.potrero.nombre}")
                .setMessage(historialTexto)
                .setPositiveButton("Aceptar", null)
                .show()
        }
    }
}