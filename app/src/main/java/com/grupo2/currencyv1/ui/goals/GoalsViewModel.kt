package com.grupo2.currencyv1.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.currencyv1.data.BudgetRepository
import com.grupo2.currencyv1.domain.BudgetOverview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GoalsUiState(
    val loaded: Boolean = false,
    /** null si todavía no hay salario registrado. */
    val overview: BudgetOverview? = null
)

/** Pantalla Metas: el ahorro del periodo y los sobrantes acumulados. */
class GoalsViewModel(budgetRepository: BudgetRepository) : ViewModel() {
    val uiState: StateFlow<GoalsUiState> = budgetRepository.observeOverview()
        .map { GoalsUiState(loaded = true, overview = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalsUiState())
}
