package com.example.rotacionganadoapp.ui.potreros

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rotacionganadoapp.data.entities.Potrero
import com.example.rotacionganadoapp.databinding.ItemPotreroBinding

class PotreroAdapter(
    private var listaPotreros: List<Potrero>,
    private val onClick: (Potrero) -> Unit,
    private val onLongClick: (Potrero) -> Unit
) : RecyclerView.Adapter<PotreroAdapter.PotreroViewHolder>() {

    inner class PotreroViewHolder(
        private val binding: ItemPotreroBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(potrero: Potrero) {
            binding.tvNombrePotrero.text = potrero.nombre
            binding.tvMedidaPotrero.text = "Medida: ${potrero.medidaMts2} m²"
            binding.tvFechaPotrero.text = "Creado: ${potrero.fechaCreacion}"

            binding.root.setOnClickListener {
                onClick(potrero)
            }

            binding.root.setOnLongClickListener {
                onLongClick(potrero)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PotreroViewHolder {
        val binding = ItemPotreroBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PotreroViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PotreroViewHolder, position: Int) {
        holder.bind(listaPotreros[position])
    }

    override fun getItemCount(): Int = listaPotreros.size

    fun actualizarLista(nuevaLista: List<Potrero>) {
        listaPotreros = nuevaLista
        notifyDataSetChanged()
    }
}