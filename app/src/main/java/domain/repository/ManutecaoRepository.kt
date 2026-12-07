package com.seuapp.manutencao.domain.repository

import com.seuapp.manutencao.domain.model.Manutencao
import kotlinx.coroutines.flow.Flow

interface ManutencaoRepository {
    fun listarAtivas(): Flow<List<Manutencao>>
    suspend fun salvar(manutencao: Manutencao)
    suspend fun excluirSoftDelete(id: Int)
}