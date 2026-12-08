package com.unaerp.mobileparcial.ui.detalhe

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

/** O id chega pela chave de navegação DetalheKey. */
class DetalheViewModel(private val exercicioId: Int) : ViewModel() {

    private val _carga = MutableStateFlow<Carga<Exercicio>>(Carga.Carregando)

    val uiState: StateFlow<DetalheUiState> =
        combine(_carga, ProgressoTreino.seriesConcluidas) { carga, progresso ->
            when (carga) {
                is Carga.Carregando -> DetalheUiState.Carregando
                is Carga.Erro -> DetalheUiState.Erro(carga.mensagem)
                is Carga.Pronto -> DetalheUiState.Sucesso(
                    exercicio = carga.dados,
                    seriesConcluidas = progresso[carga.dados.id] ?: 0
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetalheUiState.Carregando
        )

    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            _carga.value = Carga.Carregando
            _carga.value = try {
                val exercicio = ExercicioRepository.buscarPorId(exercicioId)
                if (exercicio == null) {
                    Carga.Erro(R.string.erro_exercicio_nao_encontrado)
                } else {
                    Carga.Pronto(exercicio)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Carga.Erro(R.string.erro_carregar_exercicios)
            }
        }
    }

    fun concluirSerie() {
        val estado = uiState.value as? DetalheUiState.Sucesso ?: return
        ProgressoTreino.concluirSerie(estado.exercicio)
    }
}
