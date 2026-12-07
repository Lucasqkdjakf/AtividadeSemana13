package com.seuapp.manutencao.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.seuapp.manutencao.data.local.entity.ManutencaoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ManutencaoDao {

    @Query("SELECT * FROM manutencoes WHERE isDeleted = 0 ORDER BY id DESC")
    fun listarAtivas(): Flow<List<ManutencaoEntity>>

    // Insere se id == 0 ou atualiza se id já existir (criação e edição)
    @Upsert
    suspend fun upsert(entity: ManutencaoEntity)

    // Soft delete: marca como excluído sem apagar do banco
    @Query("UPDATE manutencoes SET isDeleted = 1 WHERE id = :id")
    suspend fun softDelete(id: Int)
}