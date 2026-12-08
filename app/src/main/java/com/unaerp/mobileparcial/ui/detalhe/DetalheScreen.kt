package com.unaerp.mobileparcial.ui.detalhe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unaerp.mobileparcial.R
import com.unaerp.mobileparcial.model.Exercicio
import com.unaerp.mobileparcial.model.GrupoMuscular
import com.unaerp.mobileparcial.model.cargaFormatada
import com.unaerp.mobileparcial.ui.componentes.EstadoCarregando
import com.unaerp.mobileparcial.ui.componentes.EstadoErro
import com.unaerp.mobileparcial.ui.componentes.IconeGrupo
import com.unaerp.mobileparcial.ui.componentes.InfoCard
import com.unaerp.mobileparcial.ui.theme.TreinoTheme

@Composable
fun DetalheScreen(
    viewModel: DetalheViewModel,
    onVoltar: () -> Unit,
    onVerResumo: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DetalheConteudo(
        uiState = uiState,
        onVoltar = onVoltar,
        onTentarNovamente = viewModel::carregar,
        onConcluirSerie = viewModel::concluirSerie,
        onVerResumo = onVerResumo
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalheConteudo(
    uiState: DetalheUiState,
    onVoltar: () -> Unit,
    onTentarNovamente: () -> Unit,
    onConcluirSerie: () -> Unit,
    onVerResumo: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_detalhe)) },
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
            is DetalheUiState.Carregando -> EstadoCarregando(modifier)

            is DetalheUiState.Erro -> {
                // Se o exercício não existe, não adianta tentar de novo: o botão volta para a lista.
                val naoEncontrado = uiState.mensagem == R.string.erro_exercicio_nao_encontrado
                EstadoErro(
                    mensagem = uiState.mensagem,
                    onAcao = if (naoEncontrado) onVoltar else onTentarNovamente,
                    textoBotao = if (naoEncontrado) R.string.voltar else R.string.tentar_novamente,
                    modifier = modifier
                )
            }

            is DetalheUiState.Sucesso -> DetalheSucesso(
                estado = uiState,
                onConcluirSerie = onConcluirSerie,
                onVerResumo = onVerResumo,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun DetalheSucesso(
    estado: DetalheUiState.Sucesso,
    onConcluirSerie: () -> Unit,
    onVerResumo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exercicio = estado.exercicio
    val carga = exercicio.cargaFormatada() ?: stringResource(R.string.peso_corporal)
    val descanso = exercicio.tempoDescansoSeg?.let { stringResource(R.string.descanso_seg, it) }
        ?: stringResource(R.string.sem_valor)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconeGrupo(grupo = exercicio.grupo, tamanho = 96.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = exercicio.nome,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(text = exercicio.grupo.rotulo, style = MaterialTheme.typography.bodyLarge)

        // A observação é opcional: só aparece quando existe.
        exercicio.observacao?.let { observacao ->
            Spacer(Modifier.height(16.dp))
            Text(
                text = observacao,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InfoCard(
                rotulo = stringResource(R.string.rotulo_series),
                valor = stringResource(R.string.progresso_series, estado.seriesConcluidas, exercicio.series),
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                rotulo = stringResource(R.string.rotulo_repeticoes),
                valor = exercicio.repeticoes.toString(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InfoCard(
                rotulo = stringResource(R.string.rotulo_carga),
                valor = carga,
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                rotulo = stringResource(R.string.rotulo_descanso),
                valor = descanso,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(24.dp))
        LinearProgressIndicator(
            progress = { estado.seriesConcluidas / exercicio.series.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onConcluirSerie,
            enabled = !estado.concluido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(
                    if (estado.concluido) R.string.exercicio_concluido else R.string.concluir_serie
                )
            )
        }
        if (estado.concluido) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onVerResumo, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.ver_resumo))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetalhePreview() {
    TreinoTheme {
        DetalheConteudo(
            uiState = DetalheUiState.Sucesso(
                exercicio = Exercicio(
                    1, "Supino reto", GrupoMuscular.PEITO, 4, 12, 40.0,
                    "Mantenha as escápulas retraídas", 90
                ),
                seriesConcluidas = 2
            ),
            onVoltar = {},
            onTentarNovamente = {},
            onConcluirSerie = {},
            onVerResumo = {}
        )
    }
}
