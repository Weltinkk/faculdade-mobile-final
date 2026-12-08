package com.unaerp.mobileparcial.ui.resumo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unaerp.mobileparcial.R
import com.unaerp.mobileparcial.ui.componentes.EstadoCarregando
import com.unaerp.mobileparcial.ui.componentes.EstadoErro
import com.unaerp.mobileparcial.ui.componentes.EstadoVazio
import com.unaerp.mobileparcial.ui.theme.TreinoTheme
import kotlin.math.roundToInt

@Composable
fun ResumoScreen(
    onVoltar: () -> Unit,
    onTreinoFinalizado: () -> Unit,
    viewModel: ResumoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ResumoConteudo(
        uiState = uiState,
        onVoltar = onVoltar,
        onTentarNovamente = viewModel::carregar,
        onFinalizarTreino = {
            viewModel.finalizarTreino()
            onTreinoFinalizado()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumoConteudo(
    uiState: ResumoUiState,
    onVoltar: () -> Unit,
    onTentarNovamente: () -> Unit,
    onFinalizarTreino: () -> Unit
) {
    var mostrarConfirmacao by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_resumo)) },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.voltar)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (uiState) {
            is ResumoUiState.Carregando -> EstadoCarregando(modifier)

            is ResumoUiState.Erro -> EstadoErro(
                mensagem = uiState.mensagem,
                onAcao = onTentarNovamente,
                modifier = modifier
            )

            is ResumoUiState.Vazio -> EstadoVazio(
                mensagem = R.string.resumo_vazio,
                modifier = modifier
            ) {
                Button(onClick = onVoltar) {
                    Text(stringResource(R.string.voltar_para_lista))
                }
            }

            is ResumoUiState.Sucesso -> ResumoSucesso(
                estado = uiState,
                onFinalizarTreino = { mostrarConfirmacao = true },
                modifier = modifier
            )
        }
    }

    if (mostrarConfirmacao) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacao = false },
            title = { Text(stringResource(R.string.confirmar_finalizar_titulo)) },
            text = { Text(stringResource(R.string.confirmar_finalizar_mensagem)) },
            confirmButton = {
                TextButton(onClick = {
                    mostrarConfirmacao = false
                    onFinalizarTreino()
                }) {
                    Text(stringResource(R.string.confirmar))
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacao = false }) {
                    Text(stringResource(R.string.cancelar))
                }
            }
        )
    }
}

@Composable
private fun ResumoSucesso(
    estado: ResumoUiState.Sucesso,
    onFinalizarTreino: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(
                    R.string.progresso_treino,
                    estado.totalSeriesConcluidas,
                    estado.totalSeriesPlanejadas
                ),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { estado.percentual },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.percentual, (estado.percentual * 100).roundToInt()))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(
                    R.string.exercicios_concluidos,
                    estado.exerciciosConcluidos,
                    estado.totalExercicios
                ),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        HorizontalDivider()

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(estado.itens, key = { it.id }) { item ->
                ItemResumoLinha(item)
                HorizontalDivider()
            }
        }

        Button(
            onClick = onFinalizarTreino,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(stringResource(R.string.finalizar_treino))
        }
    }
}

@Composable
private fun ItemResumoLinha(item: ItemResumo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.nome,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = stringResource(R.string.progresso_series, item.seriesConcluidas, item.totalSeries),
            style = MaterialTheme.typography.labelLarge
        )
        if (item.concluido) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = stringResource(R.string.concluido),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResumoPreview() {
    TreinoTheme {
        ResumoConteudo(
            uiState = ResumoUiState.Sucesso(
                itens = listOf(
                    ItemResumo(1, "Supino reto", 4, 4),
                    ItemResumo(3, "Remada curvada", 2, 4)
                ),
                totalSeriesConcluidas = 6,
                totalSeriesPlanejadas = 29,
                exerciciosConcluidos = 1,
                totalExercicios = 8
            ),
            onVoltar = {},
            onTentarNovamente = {},
            onFinalizarTreino = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResumoVazioPreview() {
    TreinoTheme {
        ResumoConteudo(
            uiState = ResumoUiState.Vazio,
            onVoltar = {},
            onTentarNovamente = {},
            onFinalizarTreino = {}
        )
    }
}
