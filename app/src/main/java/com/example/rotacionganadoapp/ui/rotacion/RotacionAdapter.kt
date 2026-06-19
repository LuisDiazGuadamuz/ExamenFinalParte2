package com.example.rotacionganadoapp.ui.rotacion

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.rotacionganadoapp.R
import com.example.rotacionganadoapp.databinding.ItemRotacionBinding

class RotacionAdapter(
    private var lista: List<PotreroRotacionItem>,
    private val onClick: (PotreroRotacionItem) -> Unit,
    private val onLongClick: (PotreroRotacionItem) -> Unit
) : RecyclerView.Adapter<RotacionAdapter.RotacionViewHolder>() {

    inner class RotacionViewHolder(
        private val binding: ItemRotacionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PotreroRotacionItem) {
            binding.tvNombrePotreroRotacion.text = item.potrero.nombre
            val context = binding.root.context
            binding.tvEstadoPotrero.text = context.getString(R.string.estado_formato, item.estado)

            val colorFondo = when (item.estado) {
                "ROJO" -> ContextCompat.getColor(context, R.color.state_rojo_suave)
                "ANARANJADO" -> ContextCompat.getColor(context, R.color.state_naranja_suave)
                else -> ContextCompat.getColor(context, R.color.state_verde_suave)
            }

            binding.contenedorRotacion.setBackgroundColor(colorFondo)

            binding.tvIndicacionSeleccion.text =
                if (item.seleccionado) {
                    context.getString(R.string.item_seleccionado)
                } else {
                    context.getString(R.string.placeholder_toque_seleccionar)
                }

            binding.root.alpha = if (item.seleccionado) 0.9f else 1f
            val colorStroke = if (item.seleccionado) {
                ContextCompat.getColor(context, R.color.green_primary)
            } else {
                ContextCompat.getColor(context, R.color.card_stroke)
            }
            val strokeWidth = if (item.seleccionado) 4 else 1

            binding.cardRotacion.strokeColor = colorStroke
            binding.cardRotacion.strokeWidth = strokeWidth

            binding.root.setOnClickListener {
                onClick(item)
            }

            binding.root.setOnLongClickListener {
                onLongClick(item)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RotacionViewHolder {
        val binding = ItemRotacionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RotacionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RotacionViewHolder, position: Int) {
        holder.bind(lista[position])
    }

    override fun getItemCount(): Int = lista.size

    fun actualizarLista(nuevaLista: List<PotreroRotacionItem>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}