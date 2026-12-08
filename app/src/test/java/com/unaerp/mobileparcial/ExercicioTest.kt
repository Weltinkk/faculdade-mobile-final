package com.unaerp.mobileparcial

import com.unaerp.mobileparcial.model.Exercicio
import com.unaerp.mobileparcial.model.GrupoMuscular
import com.unaerp.mobileparcial.model.cargaFormatada
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExercicioTest {

    @Test
    fun cargaFormatada_usaVirgulaDecimal() {
        val exercicio = Exercicio(7, "Desenvolvimento", GrupoMuscular.OMBROS, 4, 10, cargaKg = 22.5)
        assertEquals("22,5 kg", exercicio.cargaFormatada())
    }

    @Test
    fun cargaFormatada_semCargaRetornaNull() {
        val exercicio = Exercicio(2, "Flexão de braço", GrupoMuscular.PEITO, 3, 15)
        assertNull(exercicio.cargaFormatada())
    }
}
