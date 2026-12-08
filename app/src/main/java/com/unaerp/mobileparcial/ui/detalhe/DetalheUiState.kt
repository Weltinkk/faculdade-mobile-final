package com.unaerp.mobileparcial.ui.detalhe

import androidx.annotation.StringRes
import com.unaerp.mobileparcial.model.Exercicio

sealed interface DetalheUiState {
    data object Carregando : DetalheUiState
    data class Erro(@StringRes val mensagem: Int) : DetalheUiState
    data class Sucesso(
        val exercicio: Exercicio,
        val seriesConcluidas: Int
    ) : DetalheUiState {
        val concluido: Boolean get() = seriesConcluidas >= exercicio.series
    }
}
