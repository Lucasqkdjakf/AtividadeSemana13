package com.seuapp.manutencao.data.repository

import com.seuapp.manutencao.data.local.dao.ManutencaoDao
import com.seuapp.manutencao.data.mapper.toDomain
import com.seuapp.manutencao.data.mapper.toEntity
import com.seuapp.manutencao.domain.model.Manutencao
import com.seuapp.manutencao.domain.repository.ManutencaoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ManutencaoRepositoryImpl(
    private val dao: ManutencaoDao
) : ManutencaoRepository {

    override fun listarAtivas(): Flow<List<Manutencao>> {
        return dao.listarAtivas().map { lista -> lista.map { it.toDomain() } }
    }

    override suspend fun salvar(manutencao: Manutencao) {
        dao.upsert(manutencao.toEntity())
    }

    override suspend fun excluirSoftDelete(id: Int) {
        dao.softDelete(id)
    }
}