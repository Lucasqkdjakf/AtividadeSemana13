package com.seuapp.manutencao.domain.model

data class Manutencao(
    val id: Int = 0,
    val servico: String,
    val quilometragem: String,
    val observacao: String,
    val isDeleted: Boolean = false
)