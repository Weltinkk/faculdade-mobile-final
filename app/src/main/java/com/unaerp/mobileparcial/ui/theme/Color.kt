package com.unaerp.mobileparcial.ui.theme

import androidx.compose.ui.graphics.Color
import com.unaerp.mobileparcial.model.GrupoMuscular

val Roxo200 = Color(0xFFBB86FC)
val Roxo500 = Color(0xFF6200EE)
val Roxo700 = Color(0xFF3700B3)
val Teal200 = Color(0xFF03DAC5)
val Teal700 = Color(0xFF018786)

/** Cor usada no ícone de cada grupo muscular (as mesmas da versão em XML). */
fun GrupoMuscular.cor(): Color = when (this) {
    GrupoMuscular.PEITO -> Color(0xFFE53935)
    GrupoMuscular.COSTAS -> Color(0xFF1E88E5)
    GrupoMuscular.PERNAS -> Color(0xFF43A047)
    GrupoMuscular.OMBROS -> Color(0xFFFB8C00)
    GrupoMuscular.ABDOMEN -> Color(0xFF8E24AA)
}
