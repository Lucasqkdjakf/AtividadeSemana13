package com.seuapp.manutencao.data.mapper

import com.seuapp.manutencao.data.local.entity.ManutencaoEntity
import com.seuapp.manutencao.domain.model.Manutencao

fun ManutencaoEntity.toDomain(): Manutencao = Manutencao(
    id = id,
    servico = servico,
    quilometragem = quilometragem,
    observacao = observacao,
    isDeleted = isDeleted
)

fun Manutencao.toEntity(): ManutencaoEntity = ManutencaoEntity(
    id = id,
    servico = servico,
    quilometragem = quilometragem,
    observacao = observacao,
    isDeleted = isDeleted
)