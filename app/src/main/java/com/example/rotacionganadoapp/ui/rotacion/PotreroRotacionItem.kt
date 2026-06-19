package com.example.rotacionganadoapp.ui.rotacion

import com.example.rotacionganadoapp.data.entities.Potrero

data class PotreroRotacionItem(
    val potrero: Potrero,
    val estado: String,
    val seleccionado: Boolean = false
)