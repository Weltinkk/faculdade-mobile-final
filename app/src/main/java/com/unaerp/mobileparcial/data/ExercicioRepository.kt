package com.unaerp.mobileparcial.data

import com.unaerp.mobileparcial.model.Exercicio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

object ExercicioRepository {

    private const val TEMPO_SIMULADO_MS = 1_200L

    private val json = Json { ignoreUnknownKeys = true }
    private var cache: List<Exercicio>? = null

    /**
     * Simula uma chamada demorada (como se fosse rede) e desserializa o JSON do mock.
     * Roda no Dispatchers.Default porque o parse do JSON é trabalho de CPU.
     */
    suspend fun carregarExercicios(simularErro: Boolean = false): List<Exercicio> =
        withContext(Dispatchers.Default) {
            delay(TEMPO_SIMULADO_MS)
            if (simularErro) {
                throw IllegalStateException("Falha simulada ao carregar os exercícios")
            }
            cache ?: json.decodeFromString<List<Exercicio>>(MockData.JSON_EXERCICIOS)
                .also { cache = it }
        }

    /** Retorna null quando não existe exercício com esse id. */
    suspend fun buscarPorId(id: Int): Exercicio? =
        carregarExercicios().firstOrNull { it.id == id }
}
