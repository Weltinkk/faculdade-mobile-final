package com.unaerp.mobileparcial.ui.lista

import androidx.annotation.StringRes
import com.unaerp.mobileparcial.model.Exercicio

data class ExercicioComProgresso(
    val exercicio: Exercicio,
    val seriesConcluidas: Int
) {
    val concluido: Boolean get() = seriesConcluidas >= exercicio.series
}

sealed interface ListaUiState {
    data object Carregando : ListaUiState
    data class Erro(@StringRes val mensagem: Int) : ListaUiState

    /** Carregou, mas nenhum exercício bate com a busca ou o filtro. */
    data object Vazio : ListaUiState
    data class Sucesso(val itens: List<ExercicioComProgresso>) : ListaUiState
}
