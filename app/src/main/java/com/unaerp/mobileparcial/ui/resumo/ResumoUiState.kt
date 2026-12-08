package com.unaerp.mobileparcial.ui.resumo

import androidx.annotation.StringRes

data class ItemResumo(
    val id: Int,
    val nome: String,
    val seriesConcluidas: Int,
    val totalSeries: Int
) {
    val concluido: Boolean get() = seriesConcluidas >= totalSeries
}

sealed interface ResumoUiState {
    data object Carregando : ResumoUiState
    data class Erro(@StringRes val mensagem: Int) : ResumoUiState

    /** Nenhuma série foi concluída ainda. */
    data object Vazio : ResumoUiState
    data class Sucesso(
        val itens: List<ItemResumo>,
        val totalSeriesConcluidas: Int,
        val totalSeriesPlanejadas: Int,
        val exerciciosConcluidos: Int,
        val totalExercicios: Int
    ) : ResumoUiState {
        val percentual: Float
            get() = if (totalSeriesPlanejadas == 0) 0f
            else totalSeriesConcluidas.toFloat() / totalSeriesPlanejadas
    }
}
