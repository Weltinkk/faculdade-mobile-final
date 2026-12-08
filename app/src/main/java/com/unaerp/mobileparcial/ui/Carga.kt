package com.unaerp.mobileparcial.ui

import androidx.annotation.StringRes

/**
 * Resultado de uma operação assíncrona, usado dentro dos ViewModels.
 * Cada ViewModel converte isso no UiState da sua tela.
 */
sealed interface Carga<out T> {
    data object Carregando : Carga<Nothing>
    data class Erro(@StringRes val mensagem: Int) : Carga<Nothing>
    data class Pronto<T>(val dados: T) : Carga<T>
}
