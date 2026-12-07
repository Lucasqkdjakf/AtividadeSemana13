package com.seuapp.manutencao.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.seuapp.manutencao.domain.model.Manutencao
import com.seuapp.manutencao.domain.usecase.ExcluirManutencaoUseCase
import com.seuapp.manutencao.domain.usecase.ListarManutencoesUseCase
import com.seuapp.manutencao.domain.usecase.SalvarManutencaoUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ManutencaoViewModel(
    listarUseCase: ListarManutencoesUseCase,
    private val salvarUseCase: SalvarManutencaoUseCase,
    private val excluirUseCase: ExcluirManutencaoUseCase
) : ViewModel() {

    val manutencoes: StateFlow<List<Manutencao>> = listarUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun salvar(id: Int = 0, servico: String, km: String, observacao: String, onSucesso: () -> Unit) {
        viewModelScope.launch {
            try {
                salvarUseCase(
                    Manutencao(
                        id = id,
                        servico = servico.trim(),
                        quilometragem = km.trim(),
                        observacao = observacao.trim()
                    )
                )
                onSucesso()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun excluir(id: Int) {
        viewModelScope.launch {
            excluirUseCase(id)
        }
    }
}

class ManutencaoViewModelFactory(
    private val listarUseCase: ListarManutencoesUseCase,
    private val salvarUseCase: SalvarManutencaoUseCase,
    private val excluirUseCase: ExcluirManutencaoUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ManutencaoViewModel(listarUseCase, salvarUseCase, excluirUseCase) as T
    }
}