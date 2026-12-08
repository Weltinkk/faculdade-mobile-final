package com.unaerp.mobileparcial.ui.resumo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unaerp.mobileparcial.R
import com.unaerp.mobileparcial.data.ExercicioRepository
import com.unaerp.mobileparcial.data.ProgressoTreino
import com.unaerp.mobileparcial.model.Exercicio
import com.unaerp.mobileparcial.ui.Carga
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResumoViewModel : ViewModel() {

    private val _carga = MutableStateFlow<Carga<List<Exercicio>>>(Carga.Carregando)

    val uiState: StateFlow<ResumoUiState> =
        combine(_carga, ProgressoTreino.seriesConcluidas) { carga, progresso ->
            when (carga) {
                is Carga.Carregando -> ResumoUiState.Carregando
                is Carga.Erro -> ResumoUiState.Erro(carga.mensagem)
                is Carga.Pronto -> montarResumo(carga.dados, progresso)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ResumoUiState.Carregando
        )

    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            _carga.value = Carga.Carregando
            _carga.value = try {
                Carga.Pronto(ExercicioRepository.carregarExercicios())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Carga.Erro(R.string.erro_carregar_exercicios)
            }
        }
    }

    fun finalizarTreino() {
        ProgressoTreino.zerar()
    }

    private fun montarResumo(exercicios: List<Exercicio>, progresso: Map<Int, Int>): ResumoUiState {
        val totalConcluidas = progresso.values.sum()
        if (totalConcluidas == 0) return ResumoUiState.Vazio

        val itens = exercicios
            .filter { (progresso[it.id] ?: 0) > 0 }
            .map { ItemResumo(it.id, it.nome, progresso[it.id] ?: 0, it.series) }

        return ResumoUiState.Sucesso(
            itens = itens,
            totalSeriesConcluidas = totalConcluidas,
            totalSeriesPlanejadas = exercicios.sumOf { it.series },
            exerciciosConcluidos = itens.count { it.concluido },
            totalExercicios = exercicios.size
        )
    }
}
