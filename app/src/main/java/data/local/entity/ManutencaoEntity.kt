package com.seuapp.manutencao.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "manutencoes")
data class ManutencaoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val servico: String,
    val quilometragem: String,
    val observacao: String,
    val isDeleted: Boolean = false
)