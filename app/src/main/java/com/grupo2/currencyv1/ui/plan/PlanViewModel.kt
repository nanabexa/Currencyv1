package com.grupo2.currencyv1.ui.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.currencyv1.data.BudgetRepository
import com.grupo2.currencyv1.domain.BudgetOverview
import com.grupo2.currencyv1.domain.Money
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class PlanUiState(
    val loaded: Boolean = false,
    /** null si todavía no hay salario registrado. */
    val overview: BudgetOverview? = null,
    /** Límite de aviso de presupuesto bajo, o null si no hay. */
    val limit: Money? = null
)

/** Pantalla Plan: el presupuesto completo del periodo en curso (solo lectura). */
class PlanViewModel(budgetRepository: BudgetRepository) : ViewModel() {
    val uiState: StateFlow<PlanUiState> = combine(
        budgetRepository.observeOverview(),
        budgetRepository.observeLimit()
    ) { overview, limit ->
        PlanUiState(loaded = true, overview = overview, limit = limit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanUiState())
}
