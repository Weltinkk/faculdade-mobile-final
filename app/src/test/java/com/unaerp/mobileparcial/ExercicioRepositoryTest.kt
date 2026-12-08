package com.unaerp.mobileparcial

import com.unaerp.mobileparcial.data.ExercicioRepository
import com.unaerp.mobileparcial.model.GrupoMuscular
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ExercicioRepositoryTest {

    @Test
    fun carregarExercicios_desserializaOsOitoExercicios() = runTest {
        val exercicios = ExercicioRepository.carregarExercicios()

        assertEquals(8, exercicios.size)
        assertEquals("Supino reto", exercicios.first().nome)
        assertEquals(GrupoMuscular.PEITO, exercicios.first().grupo)
    }

    @Test
    fun carregarExercicios_camposOmitidosOuNulosFicamNull() = runTest {
        val exercicios = ExercicioRepository.carregarExercicios()

        // id 2 omite as chaves opcionais no JSON
        val flexao = exercicios.first { it.id == 2 }
        assertNull(flexao.cargaKg)
        assertNull(flexao.observacao)
        assertNull(flexao.tempoDescansoSeg)

        // id 4 manda "observacao": null explícito
        val puxada = exercicios.first { it.id == 4 }
        assertNull(puxada.observacao)
        assertEquals(60, puxada.tempoDescansoSeg)
    }

    @Test
    fun buscarPorId_idInexistenteRetornaNull() = runTest {
        assertNull(ExercicioRepository.buscarPorId(99))
        assertNotNull(ExercicioRepository.buscarPorId(1))
    }

    @Test(expected = IllegalStateException::class)
    fun carregarExercicios_simularErroLancaExcecao() = runTest {
        ExercicioRepository.carregarExercicios(simularErro = true)
    }
}
