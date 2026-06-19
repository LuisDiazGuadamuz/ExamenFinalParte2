package com.example.rotacionganadoapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rotacionganadoapp.data.entities.Potrero
import com.example.rotacionganadoapp.databinding.ActivityMainBinding
import com.example.rotacionganadoapp.ui.potreros.PotreroAdapter
import com.example.rotacionganadoapp.ui.potreros.PotreroViewModel
import android.content.Intent
import com.example.rotacionganadoapp.ui.detalle.DetallePotreroActivity
import com.example.rotacionganadoapp.ui.rotacion.RotacionActivity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val potreroViewModel: PotreroViewModel by viewModels()
    private lateinit var adapter: PotreroAdapter
    private var listaCompleta = emptyList<Potrero>()
    private var textoBusquedaActual = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarRecyclerView()
        observarPotreros()
        configurarBotonAgregar()
        configurarBotonRotacion()
        configurarBusqueda()
    }

    private fun configurarRecyclerView() {
        adapter = PotreroAdapter(
            listaPotreros = emptyList(),
            onClick = { potrero ->
                val intent = Intent(this, DetallePotreroActivity::class.java)
                intent.putExtra("potreroId", potrero.id)
                startActivity(intent)
            },
            onLongClick = { potrero ->
                mostrarDialogoEliminar(potrero)
            }
        )

        binding.rvPotreros.layoutManager = LinearLayoutManager(this)
        binding.rvPotreros.adapter = adapter
    }

    private fun observarPotreros() {
        lifecycleScope.launch {
            potreroViewModel.potreros.collect { lista ->
                listaCompleta = lista
                aplicarFiltro()
                actualizarEstadisticas()
            }
        }
    }

    private fun configurarBotonAgregar() {
        binding.fabAgregarPotrero.setOnClickListener {
            val intent = Intent(this, DetallePotreroActivity::class.java)
            startActivity(intent)
        }
    }

    private fun mostrarDialogoEliminar(potrero: Potrero) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar potrero")
            .setMessage("¿Deseas eliminar el potrero '${potrero.nombre}'? También se borrará su historial de rotación.")
            .setPositiveButton("Eliminar") { _, _ ->
                potreroViewModel.eliminarPotrero(potrero)
                Toast.makeText(this, "Potrero eliminado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun configurarBotonRotacion() {
        binding.btnIrRotacion.setOnClickListener {
            val intent = Intent(this, RotacionActivity::class.java)
            startActivity(intent)
        }
    }

    private fun configurarBusqueda() {
        val searchView = binding.searchView
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                textoBusquedaActual = newText?.trim().orEmpty()
                aplicarFiltro()
                actualizarVisibilidadEncabezado(textoBusquedaActual.isNotEmpty())
                return true
            }
        })
    }

    private fun aplicarFiltro() {
        val texto = textoBusquedaActual.lowercase(Locale.getDefault())
        val listaFiltrada = if (texto.isEmpty()) {
            listaCompleta
        } else {
            listaCompleta.filter { it.nombre.lowercase(Locale.getDefault()).contains(texto) }
        }
        adapter.actualizarLista(listaFiltrada)
    }

    private fun actualizarVisibilidadEncabezado(enBusqueda: Boolean) {
        val visibilidad = if (enBusqueda) View.GONE else View.VISIBLE
        binding.cardCabecera.visibility = visibilidad
        binding.root.findViewById<View>(R.id.cardEstadisticas)?.visibility = visibilidad
        binding.btnIrRotacion.visibility = visibilidad
        binding.tvTituloLista.visibility = visibilidad
    }

    private fun actualizarEstadisticas() {
        lifecycleScope.launch {
            val total = listaCompleta.size
            val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

            var conGanado = 0
            var enRecuperacion = 0

            for (potrero in listaCompleta) {
                when (potreroViewModel.obtenerEstadoParaFecha(potrero.id, hoy)) {
                    "ROJO" -> conGanado++
                    "ANARANJADO" -> enRecuperacion++
                }
            }

            val disponibles = (total - conGanado - enRecuperacion).coerceAtLeast(0)
            binding.root.findViewById<android.widget.TextView>(R.id.tvTotalPotreros)?.text = total.toString()
            binding.root.findViewById<android.widget.TextView>(R.id.tvConGanado)?.text = conGanado.toString()
            binding.root.findViewById<android.widget.TextView>(R.id.tvEnRecuperacion)?.text = enRecuperacion.toString()
            binding.root.findViewById<android.widget.TextView>(R.id.tvDisponibles)?.text = disponibles.toString()
        }
    }
}