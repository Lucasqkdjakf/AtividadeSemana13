package com.seuapp.manutencao.presentation.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.seuapp.manutencao.domain.model.Manutencao
import com.seuapp.manutencao.infrastructure.notification.AppNotificationManager
import com.seuapp.manutencao.presentation.viewmodel.ManutencaoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManutencaoScreen(
    viewModel: ManutencaoViewModel,
    notificationManager: AppNotificationManager
) {
    val context = LocalContext.current
    val listaManutencoes by viewModel.manutencoes.collectAsState()

    // Estados do formulário
    var idEmEdicao by remember { mutableIntStateOf(0) }
    var servico by remember { mutableStateOf("") }
    var quilometragem by remember { mutableStateOf("") }
    var observacao by remember { mutableStateOf("") }

    // Estado da permissão POST_NOTIFICATIONS
    var temPermissaoNotificacao by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    // Launcher para pedir permissão em tempo de execução
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedida ->
        temPermissaoNotificacao = concedida
        if (!concedida) {
            Toast.makeText(
                context,
                "Permissão negada. As notificações de alerta não serão exibidas.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Solicita a permissão automaticamente ao abrir a tela (Android 13+)
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !temPermissaoNotificacao) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun limparFormulario() {
        idEmEdicao = 0
        servico = ""
        quilometragem = ""
        observacao = ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manutenção Veicular") },
                actions = {
                    // Botão para testar ou solicitar permissão manualmente
                    IconButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !temPermissaoNotificacao) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            notificationManager.exibirNotificacao(
                                titulo = "Teste de Lembrete",
                                descricao = "As notificações de manutenção estão ativas!"
                            )
                        }
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notificação")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card de status da permissão (se negada)
            if (!temPermissaoNotificacao) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Permissão de notificação desativada.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }) {
                            Text("Permitir")
                        }
                    }
                }
            }

            // Formulário de Cadastro / Edição
            Text(
                text = if (idEmEdicao == 0) "Novo Registro" else "Editando Registro #$idEmEdicao",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = servico,
                onValueChange = { servico = it },
                label = { Text("Serviço / Peça (ex: Troca de Óleo)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = quilometragem,
                onValueChange = { quilometragem = it },
                label = { Text("Quilometragem (ex: 125.000 km)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = observacao,
                onValueChange = { observacao = it },
                label = { Text("Observação (ex: Óleo 5W30 + Filtro)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (servico.isBlank()) {
                            Toast.makeText(context, "Informe o nome do serviço", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        // Garante checagem de permissão antes de salvar e notificar
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !temPermissaoNotificacao) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }

                        val acaoTexto = if (idEmEdicao == 0) "Manutenção Registrada" else "Manutenção Atualizada"
                        val tituloNotif = "$acaoTexto: $servico"
                        val descNotif = "KM: ${quilometragem.ifBlank { "Não informada" }} - ${observacao.ifBlank { "Sem obs." }}"

                        viewModel.salvar(
                            id = idEmEdicao,
                            servico = servico,
                            km = quilometragem,
                            observacao = observacao
                        ) {
                            notificationManager.exibirNotificacao(tituloNotif, descNotif)
                            limparFormulario()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (idEmEdicao == 0) "Salvar e Notificar" else "Atualizar")
                }

                if (idEmEdicao != 0) {
                    OutlinedButton(onClick = { limparFormulario() }) {
                        Text("Cancelar")
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Histórico Ativo (${listaManutencoes.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Listagem dos registros (apenas isDeleted = false)
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(listaManutencoes, key = { it.id }) { item ->
                    ManutencaoItemCard(
                        manutencao = item,
                        onEditar = {
                            idEmEdicao = item.id
                            servico = item.servico
                            quilometragem = item.quilometragem
                            observacao = item.observacao
                        },
                        onExcluir = {
                            viewModel.excluir(item.id)
                            if (idEmEdicao == item.id) limparFormulario()
                            Toast.makeText(context, "Registro removido (Soft Delete)", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ManutencaoItemCard(
    manutencao: Manutencao,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = manutencao.servico,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (manutencao.quilometragem.isNotBlank()) {
                    Text(
                        text = "KM: ${manutencao.quilometragem}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (manutencao.observacao.isNotBlank()) {
                    Text(
                        text = manutencao.observacao,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar")
            }
            IconButton(onClick = onExcluir) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Excluir",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}