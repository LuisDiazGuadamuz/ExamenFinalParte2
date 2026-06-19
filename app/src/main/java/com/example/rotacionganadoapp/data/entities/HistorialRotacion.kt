package com.example.rotacionganadoapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "historial_rotacion",
    foreignKeys = [
        ForeignKey(
            entity = Potrero::class,
            parentColumns = ["id"],
            childColumns = ["potreroId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["potreroId"])]
)
data class HistorialRotacion(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val potreroId: Int,
    val estado: String,
    val fechaInicio: String,
    val fechaFin: String
)