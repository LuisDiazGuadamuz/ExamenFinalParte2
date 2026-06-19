package com.example.rotacionganadoapp.ui.detalle

import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.rotacionganadoapp.R
import com.example.rotacionganadoapp.data.database.AppDatabase
import com.example.rotacionganadoapp.data.database.repository.PotreroRepository
import com.example.rotacionganadoapp.data.entities.Potrero
import com.example.rotacionganadoapp.databinding.ActivityDetallePotreroBinding
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
class DetallePotreroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetallePotreroBinding
    private lateinit var repository: PotreroRepository

    private var potreroId: Int = -1
    private var fotoUri: String? = null
    private var videoUri: String? = null
    private val seleccionarFotoLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                fotoUri = it.toString()
                binding.tvFotoSeleccionada.text = getString(R.string.txt_foto_seleccionada)
            }
        }

    private val seleccionarVideoLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                videoUri = it.toString()
                binding.tvVideoSeleccionado.text = getString(R.string.txt_video_seleccionado)
            }
        }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetallePotreroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.obtenerBaseDatos(this)
        repository = PotreroRepository(
            database.potreroDao(),
            database.historialRotacionDao()
        )

        potreroId = intent.getIntExtra("potreroId", -1)

        configurarFecha()
        configurarBotones()
        cargarDatosSiExiste()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun configurarFecha() {
        binding.etFechaCreacion.setText(LocalDate.now().toString())

        binding.etFechaCreacion.setOnClickListener {
            val calendario = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val fecha = LocalDate.of(year, month + 1, dayOfMonth)
                    binding.etFechaCreacion.setText(fecha.toString())
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun configurarBotones() {
        binding.btnSeleccionarFoto.setOnClickListener {
            seleccionarFotoLauncher.launch("image/*")
        }

        binding.btnSeleccionarVideo.setOnClickListener {
            seleccionarVideoLauncher.launch("video/*")
        }

        binding.btnGuardarPotrero.setOnClickListener {
            guardarPotrero()
        }
    }

    private fun cargarDatosSiExiste() {
        if (potreroId == -1) return

        lifecycleScope.launch {
            val potrero = repository.obtenerPotreroPorId(potreroId)

            potrero?.let {
                binding.etNombrePotrero.setText(it.nombre)
                binding.etMedidaPotrero.setText(it.medidaMts2.toString())
                binding.etFechaCreacion.setText(it.fechaCreacion)

                fotoUri = it.fotoUri
                videoUri = it.videoUri

                binding.tvFotoSeleccionada.text =
                    if (fotoUri != null) "Foto: registrada" else "Foto: no seleccionada"

                binding.tvVideoSeleccionado.text =
                    if (videoUri != null) "Video: registrado" else "Video: no seleccionado"

                binding.btnGuardarPotrero.text = getString(R.string.btn_actualizar_potrero)
            }
        }
    }

    private fun guardarPotrero() {
        val nombre = binding.etNombrePotrero.text.toString().trim()
        val medidaTexto = binding.etMedidaPotrero.text.toString().trim()
        val fecha = binding.etFechaCreacion.text.toString().trim()

        if (nombre.isEmpty()) {
            binding.etNombrePotrero.error = "Ingrese el nombre del lote"
            return
        }

        if (medidaTexto.isEmpty()) {
            binding.etMedidaPotrero.error = "Ingrese la medida"
            return
        }

        val medida = medidaTexto.toDoubleOrNull()

        if (medida == null || medida <= 0) {
            binding.etMedidaPotrero.error = "Ingrese una medida válida"
            return
        }

        lifecycleScope.launch {
            val potrero = Potrero(
                id = if (potreroId == -1) 0 else potreroId,
                nombre = nombre,
                medidaMts2 = medida,
                fechaCreacion = fecha,
                fotoUri = fotoUri,
                videoUri = videoUri
            )

            if (potreroId == -1) {
                repository.insertarPotrero(potrero)
                Toast.makeText(this@DetallePotreroActivity, "Potrero guardado", Toast.LENGTH_SHORT).show()
            } else {
                repository.actualizarPotrero(potrero)
                Toast.makeText(this@DetallePotreroActivity, "Potrero actualizado", Toast.LENGTH_SHORT).show()
            }

            finish()
        }
    }
}