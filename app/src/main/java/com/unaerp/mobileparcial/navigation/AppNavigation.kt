package com.unaerp.mobileparcial.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.unaerp.mobileparcial.ui.detalhe.DetalheScreen
import com.unaerp.mobileparcial.ui.detalhe.DetalheViewModel
import com.unaerp.mobileparcial.ui.lista.ListaScreen
import com.unaerp.mobileparcial.ui.resumo.ResumoScreen

@Composable
fun AppNavigation() {
    // A pilha de navegação é só uma lista de chaves que a gente controla.
    val backStack = rememberNavBackStack(ListaKey)

    fun abrirResumo() {
        // evita empilhar o Resumo duas vezes seguidas
        if (backStack.lastOrNull() != ResumoKey) backStack.add(ResumoKey)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            // guarda o estado do rememberSaveable de cada tela
            rememberSaveableStateHolderNavEntryDecorator(),
            // cada tela da pilha ganha o seu próprio ViewModelStore
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<ListaKey> {
                ListaScreen(
                    onExercicioClick = { id -> backStack.add(DetalheKey(id)) },
                    onVerResumo = ::abrirResumo
                )
            }
            entry<DetalheKey> { key ->
                DetalheScreen(
                    viewModel = viewModel { DetalheViewModel(key.exercicioId) },
                    onVoltar = { backStack.removeLastOrNull() },
                    onVerResumo = ::abrirResumo
                )
            }
            entry<ResumoKey> {
                ResumoScreen(
                    onVoltar = { backStack.removeLastOrNull() },
                    onTreinoFinalizado = {
                        backStack.clear()
                        backStack.add(ListaKey)
                    }
                )
            }
        }
    )
}
