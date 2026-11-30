package com.grupo2.currencyv1.ui.quick

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.currencyv1.data.AddExpenseResult
import com.grupo2.currencyv1.data.BudgetRepository
import com.grupo2.currencyv1.data.ExpenseRejection
import com.grupo2.currencyv1.data.ExpenseRepository
import com.grupo2.currencyv1.domain.FieldError
import com.grupo2.currencyv1.domain.Money
import com.grupo2.currencyv1.domain.Validation
import com.grupo2.currencyv1.domain.formatEffectiveDate
import com.grupo2.currencyv1.domain.validateVariableExpense
import com.grupo2.currencyv1.ui.expenses.CategoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuickExpenseUiState(
    val loaded: Boolean = false,
    /** Los gastos variables requieren presupuesto (CU-02, excepción 3e). */
    val hasBudget: Boolean = false,
    val categories: List<CategoryItem> = emptyList(),
    /** Presupuesto disponible ahora, para recordarle al usuario cuánto le queda. */
    val available: Money? = null,
    val dateText: String = "",
    val amountText: String = "",
    val categoryId: Long? = null,
    val errors: List<FieldError> = emptyList(),
    val message: String? = null
)

private data class QuickForm(
    val amountText: String = "",
    val categoryId: Long? = null,
    val errors: List<FieldError> = emptyList(),
    val message: String? = null
)

private const val NO_BUDGET_MESSAGE = "Configura tu presupuesto antes de registrar gastos variables."
private const val NO_SALARY_MESSAGE = "Primero registra tu salario."

/** Registro rápido de un gasto variable, desde el "+" de la barra inferior (CU-02). */
class QuickExpenseViewModel(
    private val expenseRepository: ExpenseRepository,
    budgetRepository: BudgetRepository
) : ViewModel() {

    private val form = MutableStateFlow(QuickForm())

    val uiState: StateFlow<QuickExpenseUiState> = combine(
        expenseRepository.observeCategories(),
        expenseRepository.observeHasBudget(),
        budgetRepository.observeOverview(),
        form
    ) { categories, hasBudget, overview, f ->
        QuickExpenseUiState(
            loaded = true,
            hasBudget = hasBudget,
            categories = categories.map { CategoryItem(it.id, it.nombre) },
            available = overview?.disponible,
            dateText = formatEffectiveDate(expenseRepository.today()),
            amountText = f.amountText,
            categoryId = f.categoryId,
            errors = f.errors,
            message = f.message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuickExpenseUiState())

    /** Deja el formulario vacío; se llama cada vez que se abre la hoja. */
    fun reset() {
        form.value = QuickForm()
    }

    fun onAmountChange(value: String) = form.update { it.copy(amountText = value, errors = emptyList(), message = null) }

    fun onCategorySelect(id: Long) = form.update { it.copy(categoryId = id, errors = emptyList(), message = null) }

    /** CU-02, pasos 5 a 7. [onSaved] se llama cuando el gasto quedó guardado. */
    fun submit(onSaved: () -> Unit) {
        if (!uiState.value.hasBudget) {
            form.update { it.copy(message = NO_BUDGET_MESSAGE) }
            return
        }
        val current = form.value
        when (val validation = validateVariableExpense(current.categoryId, current.amountText)) {
            is Validation.Invalid -> form.update { it.copy(errors = validation.errors, message = null) }
            is Validation.Valid -> viewModelScope.launch {
                when (val result = expenseRepository.addVariable(validation.value)) {
                    AddExpenseResult.Saved -> {
                        form.value = QuickForm()
                        onSaved()
                    }
                    is AddExpenseResult.Rejected -> form.update {
                        it.copy(
                            message = when (result.reason) {
                                ExpenseRejection.NO_SALARY -> NO_SALARY_MESSAGE
                                ExpenseRejection.NO_BUDGET -> NO_BUDGET_MESSAGE
                                ExpenseRejection.FIXED_EXCEEDS_SALARY -> "No se pudo guardar el gasto."
                            }
                        )
                    }
                }
            }
        }
    }
}
