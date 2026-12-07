package com.seuapp.manutencao.domain.usecase

import com.seuapp.manutencao.domain.model.Manutencao
import com.seuapp.manutencao.domain.repository.ManutencaoRepository
import kotlinx.coroutines.flow.Flow

class ListarManutencoesUseCase(
    private val repository: ManutencaoRepository
) {
    operator fun invoke(): Flow<List<Manutencao>> = repository.listarAtivas()
}

class SalvarManutencaoUseCase(
    private val repository: ManutencaoRepository
) {
    suspend operator fun invoke(manutencao: Manutencao) {
        if (manutencao.servico.isBlank()) {
            throw IllegalArgumentException("O nome do serviço não pode ficar vazio.")
        }
        repository.salvar(manutencao)
    }
}

class ExcluirManutencaoUseCase(
    private val repository: ManutencaoRepository
) {
    suspend operator fun invoke(id: Int) {
        repository.excluirSoftDelete(id)
    }
}