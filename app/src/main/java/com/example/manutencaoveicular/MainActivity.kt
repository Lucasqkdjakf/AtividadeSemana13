package com.seuapp.manutencao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.seuapp.manutencao.data.local.AppDatabase
import com.seuapp.manutencao.data.repository.ManutencaoRepositoryImpl
import com.seuapp.manutencao.domain.usecase.ExcluirManutencaoUseCase
import com.seuapp.manutencao.domain.usecase.ListarManutencoesUseCase
import com.seuapp.manutencao.domain.usecase.SalvarManutencaoUseCase
import com.seuapp.manutencao.infrastructure.notification.AppNotificationManager
import com.seuapp.manutencao.presentation.ui.ManutencaoScreen
import com.seuapp.manutencao.presentation.viewmodel.ManutencaoViewModel
import com.seuapp.manutencao.presentation.viewmodel.ManutencaoViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Injeção manual das dependências (mesmo padrão limpo sem precisar configurar Hilt)
        val database = AppDatabase.getInstance(applicationContext)
        val repository = ManutencaoRepositoryImpl(database.manutencaoDao())

        val listarUseCase = ListarManutencoesUseCase(repository)
        val salvarUseCase = SalvarManutencaoUseCase(repository)
        val excluirUseCase = ExcluirManutencaoUseCase(repository)

        val factory = ManutencaoViewModelFactory(listarUseCase, salvarUseCase, excluirUseCase)
        val viewModel = ViewModelProvider(this, factory)[ManutencaoViewModel::class.java]

        val notificationManager = AppNotificationManager(applicationContext)

        setContent {
            ManutencaoScreen(
                viewModel = viewModel,
                notificationManager = notificationManager
            )
        }
    }
}