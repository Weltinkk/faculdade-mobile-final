package com.unaerp.mobileparcial.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class GrupoMuscular(val rotulo: String) {
    @SerialName("peito") PEITO("Peito"),
    @SerialName("costas") COSTAS("Costas"),
    @SerialName("pernas") PERNAS("Pernas"),
    @SerialName("ombros") OMBROS("Ombros"),
    @SerialName("abdomen") ABDOMEN("Abdômen")
}
