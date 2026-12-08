package com.unaerp.mobileparcial.data

import com.unaerp.mobileparcial.model.Exercicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Guarda quantas séries de cada exercício já foram concluídas (id -> séries).
 * É compartilhado pelas três telas e fica só em memória, como na versão da parcial.
 */
object ProgressoTreino {

    private val _seriesConcluidas = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val seriesConcluidas: StateFlow<Map<Int, Int>> = _seriesConcluidas.asStateFlow()

    fun concluirSerie(exercicio: Exercicio) {
        _seriesConcluidas.update { atual ->
            val feitas = atual[exercicio.id] ?: 0
            if (feitas >= exercicio.series) atual
            else atual + (exercicio.id to feitas + 1)
        }
    }

    fun zerar() {
        _seriesConcluidas.value = emptyMap()
    }
}
