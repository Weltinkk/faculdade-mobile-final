package com.unaerp.mobileparcial.ui.lista

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unaerp.mobileparcial.R
import com.unaerp.mobileparcial.model.Exercicio
import com.unaerp.mobileparcial.model.GrupoMuscular
import com.unaerp.mobileparcial.model.cargaFormatada
import com.unaerp.mobileparcial.ui.componentes.EstadoCarregando
import com.unaerp.mobileparcial.ui.componentes.EstadoErro
import com.unaerp.mobileparcial.ui.componentes.EstadoVazio
import com.unaerp.mobileparcial.ui.componentes.IconeGrupo
import com.unaerp.mobileparcial.ui.theme.TreinoTheme

@Composable
fun ListaScreen(
    onExercicioClick: (Int) -> Unit,
    onVerResumo: () -> Unit,
    viewModel: ListaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val busca by viewModel.busca.collectAsStateWithLifecycle()
    val grupoSelecionado by viewModel.grupoSelecionado.collectAsStateWithLifecycle()

    ListaConteudo(
        uiState = uiState,
        busca = busca,
        grupoSelecionado = grupoSelecionado,
        onBuscaAlterada = viewModel::onBuscaAlterada,
        onGrupoSelecionado = viewModel::onGrupoSelecionado,
        onRecarregar = { viewModel.carregar() },
        onSimularErro = { viewModel.carregar(simularErro = true) },
        onExercicioClick = onExercicioClick,
        onVerResumo = onVerResumo
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaConteudo(
    uiState: ListaUiState,
    busca: String,
    grupoSelecionado: GrupoMuscular?,
    onBuscaAlterada: (String) -> Unit,
    onGrupoSelecionado: (GrupoMuscular?) -> Unit,
    onRecarregar: () -> Unit,
    onSimularErro: () -> Unit,
    onExercicioClick: (Int) -> Unit,
    onVerResumo: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_lista)) },
                actions = {
                    IconButton(onClick = onSimularErro) {
                        Icon(Icons.Default.Warning, contentDescription = stringResource(R.string.simular_erro))
                    }
                    IconButton(onClick = onRecarregar) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.recarregar))
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState is ListaUiState.Sucesso) {
                ExtendedFloatingActionButton(onClick = onVerResumo) {
                    Text(stringResource(R.string.ver_resumo))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState) {
                is ListaUiState.Carregando -> EstadoCarregando()

                is ListaUiState.Erro -> EstadoErro(mensagem = uiState.mensagem, onAcao = onRecarregar)

                is ListaUiState.Vazio -> {
                    Filtros(busca, grupoSelecionado, onBuscaAlterada, onGrupoSelecionado)
                    EstadoVazio(mensagem = R.string.lista_vazia)
                }

                is ListaUiState.Sucesso -> {
                    Filtros(busca, grupoSelecionado, onBuscaAlterada, onGrupoSelecionado)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        // espaço no fim para o último item não ficar embaixo do botão flutuante
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(uiState.itens, key = { it.exercicio.id }) { item ->
                            ExercicioItem(item = item, onClick = { onExercicioClick(item.exercicio.id) })
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Filtros(
    busca: String,
    grupoSelecionado: GrupoMuscular?,
    onBuscaAlterada: (String) -> Unit,
    onGrupoSelecionado: (GrupoMuscular?) -> Unit
) {
    OutlinedTextField(
        value = busca,
        onValueChange = onBuscaAlterada,
        label = { Text(stringResource(R.string.buscar_exercicio)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )

    // null representa o chip "Todos"
    val opcoes: List<GrupoMuscular?> = listOf(null) + GrupoMuscular.entries
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(opcoes) { grupo ->
            FilterChip(
                selected = grupoSelecionado == grupo,
                onClick = { onGrupoSelecionado(grupo) },
                label = { Text(grupo?.rotulo ?: stringResource(R.string.todos_grupos)) }
            )
        }
    }
}

@Composable
private fun ExercicioItem(item: ExercicioComProgresso, onClick: () -> Unit) {
    val exercicio = item.exercicio
    val carga = exercicio.cargaFormatada() ?: stringResource(R.string.peso_corporal)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconeGrupo(grupo = exercicio.grupo)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = exercicio.nome,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(text = exercicio.grupo.rotulo, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.width(16.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.resumo_exercicio, exercicio.series, exercicio.repeticoes, carga),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(4.dp))
            if (item.concluido) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.concluido),
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = stringResource(R.string.progresso_series, item.seriesConcluidas, exercicio.series),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ListaPreview() {
    val itens = listOf(
        ExercicioComProgresso(Exercicio(1, "Supino reto", GrupoMuscular.PEITO, 4, 12, 40.0), 2),
        ExercicioComProgresso(Exercicio(2, "Flexão de braço", GrupoMuscular.PEITO, 3, 15), 3)
    )
    TreinoTheme {
        ListaConteudo(
            uiState = ListaUiState.Sucesso(itens),
            busca = "",
            grupoSelecionado = null,
            onBuscaAlterada = {},
            onGrupoSelecionado = {},
            onRecarregar = {},
            onSimularErro = {},
            onExercicioClick = {},
            onVerResumo = {}
        )
    }
}
