package com.example.rotacionganadoapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "potreros")
data class Potrero(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val medidaMts2: Double,
    val fechaCreacion: String,
    val fotoUri: String? = null,
    val videoUri: String? = null
)