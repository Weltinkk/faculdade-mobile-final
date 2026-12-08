package com.unaerp.mobileparcial.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.NumberFormat
import java.util.Locale

/**
 * Os campos opcionais têm `= null` como valor padrão: se a chave não vier no JSON,
 * a desserialização não quebra e o campo fica nulo.
 */
@Serializable
data class Exercicio(
    val id: Int,
    val nome: String,
    val grupo: GrupoMuscular,
    val series: Int,
    val repeticoes: Int,
    val cargaKg: Double? = null,
    val observacao: String? = null,
    @SerialName("tempo_descanso_seg")
    val tempoDescansoSeg: Int? = null
)

/** Retorna a carga formatada ("22,5 kg") ou null quando o exercício é feito com o peso corporal. */
fun Exercicio.cargaFormatada(): String? {
    val carga = cargaKg ?: return null
    val formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).apply {
        maximumFractionDigits = 1
        isGroupingUsed = false
    }
    return "${formato.format(carga)} kg"
}
