package com.unaerp.mobileparcial.ui.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unaerp.mobileparcial.R
import com.unaerp.mobileparcial.data.ExercicioRepository
import com.unaerp.mobileparcial.data.ProgressoTreino
import com.unaerp.mobileparcial.model.Exercicio
import com.unaerp.mobileparcial.model.GrupoMuscular
import com.unaerp.mobileparcial.ui.Carga
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListaViewModel : ViewModel() {

    private val _carga = MutableStateFlow<Carga<List<Exercicio>>>(Carga.Carregando)

    private val _busca = MutableStateFlow("")
    val busca: StateFlow<String> = _busca.asStateFlow()

    /** null significa "todos os grupos". */
    private val _grupoSelecionado = MutableStateFlow<GrupoMuscular?>(null)
    val grupoSelecionado: StateFlow<GrupoMuscular?> = _grupoSelecionado.asStateFlow()

    val uiState: StateFlow<ListaUiState> = combine(
        _carga, _busca, _grupoSelecionado, ProgressoTreino.seriesConcluidas
    ) { carga, busca, grupo, progresso ->
        when (carga) {
            is Carga.Carregando -> ListaUiState.Carregando
            is Carga.Erro -> ListaUiState.Erro(carga.mensagem)
            is Carga.Pronto -> {
                val texto = busca.trim()
                val filtrados = carga.dados
                    .filter { grupo == null || it.grupo == grupo }
                    .filter { it.nome.contains(texto, ignoreCase = true) }

                if (filtrados.isEmpty()) {
                    ListaUiState.Vazio
                } else {
                    ListaUiState.Sucesso(
                        filtrados.map { ExercicioComProgresso(it, progresso[it.id] ?: 0) }
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListaUiState.Carregando
    )

    init {
        carregar()
    }

    fun carregar(simularErro: Boolean = false) {
        viewModelScope.launch {
            _carga.value = Carga.Carregando
            _carga.value = try {
                Carga.Pronto(ExercicioRepository.carregarExercicios(simularErro))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Carga.Erro(R.string.erro_carregar_exercicios)
            }
        }
    }

    fun onBuscaAlterada(texto: String) {
        _busca.value = texto
    }

    fun onGrupoSelecionado(grupo: GrupoMuscular?) {
        _grupoSelecionado.value = grupo
    }
}
