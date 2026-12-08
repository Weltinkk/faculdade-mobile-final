package com.unaerp.mobileparcial.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// As chaves precisam ser @Serializable porque o rememberNavBackStack salva a pilha
// (rotação de tela / morte do processo) usando kotlinx.serialization.

@Serializable
data object ListaKey : NavKey

/** Leva só o id do exercício, assim como o extra da Intent fazia na parcial. */
@Serializable
data class DetalheKey(val exercicioId: Int) : NavKey

@Serializable
data object ResumoKey : NavKey
