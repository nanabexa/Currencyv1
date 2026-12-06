package com.grupo2.currencyv1.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.currencyv1.data.AddExpenseResult
import com.grupo2.currencyv1.data.BudgetRepository
import com.grupo2.currencyv1.data.BudgetSetup
import com.grupo2.currencyv1.data.ExpenseRejection
import com.grupo2.currencyv1.data.ExpenseRepository
import com.grupo2.currencyv1.data.IncomeRepository
import com.grupo2.currencyv1.data.SETUP_DONE
import com.grupo2.currencyv1.data.SETUP_FIXED
import com.grupo2.currencyv1.data.SETUP_INCOME
import com.grupo2.currencyv1.data.SETUP_SAVINGS
import com.grupo2.currencyv1.data.SETUP_VARIABLE
import com.grupo2.currencyv1.data.SETUP_WELCOME
import com.grupo2.currencyv1.data.SaveBudgetResult
import com.grupo2.currencyv1.data.SetupStore
import com.grupo2.currencyv1.domain.BudgetBreakdown
import com.grupo2.currencyv1.domain.BudgetError
import com.grupo2.currencyv1.domain.BudgetResult
import com.grupo2.currencyv1.domain.FieldError
import com.grupo2.currencyv1.domain.Money
import com.grupo2.currencyv1.domain.PaymentPeriod
import com.grupo2.currencyv1.domain.Percent
import com.grupo2.currencyv1.domain.PercentResult
import com.grupo2.currencyv1.domain.Validation
import com.grupo2.currencyv1.domain.calculateBudget
import com.grupo2.currencyv1.domain.maxAhorroPercent
import com.grupo2.currencyv1.domain.parsePercent
import com.grupo2.currencyv1.domain.percentOf
import com.grupo2.currencyv1.domain.validateFixedExpense
import com.grupo2.currencyv1.domain.validateSalary
import com.grupo2.currencyv1.domain.validateVariableExpense
import com.grupo2.currencyv1.ui.budget.FormMessage
import com.grupo2.currencyv1.ui.common.userMessage
import com.grupo2.currencyv1.ui.expenses.CategoryItem
import com.grupo2.currencyv1.ui.incomes.payScheduleText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Un gasto fijo ya agregado durante la configuración. */
data class SetupFixedItem(val categoryName: String, val amount: Money, val schedule: String)

/** Lo que el usuario va escribiendo en cada paso. */
data class SetupForms(
    // Paso 1: ingreso
    val incomeName: String = "Salario",
    val incomeAmount: String = "",
    val incomePeriod: PaymentPeriod? = null,
    val incomeDays: List<String> = emptyList(),
    val incomeErrors: List<FieldError> = emptyList(),
    // Paso 2: gastos fijos
    val fixedCategory: Long? = null,
    val fixedAmount: String = "",
    val fixedFrequency: PaymentPeriod? = null,
    val fixedDays: List<String> = emptyList(),
    val fixedErrors: List<FieldError> = emptyList(),
    val fixedMessage: String? = null,
    // Paso 3: ahorro
    val savingsText: String = "",
    val savingsMessage: FormMessage? = null,
    // Paso 4: gastos variables
    val variableCategory: Long? = null,
    val variableAmount: String = "",
    val variableErrors: List<FieldError> = emptyList(),
    val variableMessage: String? = null,
    val variablesAdded: Int = 0
)

data class SetupUiState(
    val step: Int = SETUP_WELCOME,
    val categories: List<CategoryItem> = emptyList(),
    val forms: SetupForms = SetupForms(),
    val fixedAdded: List<SetupFixedItem> = emptyList(),
    val salarioTotal: Money = Money.ZERO,
    val fijos: Money = Money.ZERO,
    val fijosPercent: Percent = Percent.ZERO,
    val remaining: Money = Money.ZERO,
    val remainingPercent: Percent = Percent.ZERO,
    val maxAhorro: Percent? = null,
    /** Vista previa en tiempo real del reparto con el ahorro escrito (paso 3). */
    val preview: BudgetBreakdown? = null,
    /** Los gastos variables se activan solo cuando existe el presupuesto. */
    val hasBudget: Boolean = false
)

private data class SetupData(
    val categories: List<CategoryItem>,
    val setup: BudgetSetup,
    val fixedAdded: List<SetupFixedItem>,
    val hasBudget: Boolean
)

private const val NO_SALARY_MESSAGE = "Primero registra tu salario."
private const val NO_BUDGET_MESSAGE = "Los gastos variables se activan cuando tienes tu presupuesto."

/** Configuración inicial: bienvenida, ingreso, gastos fijos, ahorro y gastos variables. */
class SetupViewModel(
    private val store: SetupStore,
    private val incomeRepository: IncomeRepository,
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val forms = MutableStateFlow(SetupForms())

    private val data: Flow<SetupData> = combine(
        expenseRepository.observeCategories(),
        budgetRepository.observeSetup(),
        expenseRepository.observeFixedRules(),
        expenseRepository.observeHasBudget()
    ) { categories, setup, rules, hasBudget ->
        val items = categories.map { CategoryItem(it.id, it.nombre) }
        val names = categories.associate { it.id to it.nombre }
        SetupData(
            categories = items,
            setup = setup,
            fixedAdded = rules.map {
                SetupFixedItem(
                    categoryName = names[it.categoriaId] ?: "",
                    amount = Money(it.montoCentavos),
                    schedule = payScheduleText(it.frecuencia, it.diasDescuento)
                )
            },
            hasBudget = hasBudget
        )
    }

    val uiState: StateFlow<SetupUiState> = combine(data, forms, store.step) { d, f, step ->
        val setup = d.setup
        val max = maxAhorroPercent(setup.salarioTotal, setup.fijos)
        val remaining = if (max == null) Money.ZERO else setup.salarioTotal - setup.fijos
        val preview = if (setup.hasSalary) {
            (parsePercent(f.savingsText) as? PercentResult.Ok)?.let { parsed ->
                (calculateBudget(setup.salarioTotal, setup.fijos, parsed.percent) as? BudgetResult.Ok)?.breakdown
            }
        } else {
            null
        }
        SetupUiState(
            step = step,
            categories = d.categories,
            forms = f,
            fixedAdded = d.fixedAdded,
            salarioTotal = setup.salarioTotal,
            fijos = setup.fijos,
            fijosPercent = if (setup.hasSalary) percentOf(setup.fijos, setup.salarioTotal) else Percent.ZERO,
            remaining = remaining,
            remainingPercent = if (setup.hasSalary) percentOf(remaining, setup.salarioTotal) else Percent.ZERO,
            maxAhorro = max,
            preview = preview,
            hasBudget = d.hasBudget
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SetupUiState(step = store.step.value))

    // =================== Bienvenida ===================

    fun start() = store.setStep(SETUP_INCOME)

    // =================== Paso 1: ingreso ===================

    fun onIncomeName(value: String) = forms.update { it.copy(incomeName = value, incomeErrors = emptyList()) }

    fun onIncomeAmount(value: String) = forms.update { it.copy(incomeAmount = value, incomeErrors = emptyList()) }

    fun onIncomePeriod(period: PaymentPeriod) = forms.update {
        it.copy(incomePeriod = period, incomeDays = defaultDays(period, "30"), incomeErrors = emptyList())
    }

    fun onIncomeDay(index: Int, value: String) = forms.update {
        it.copy(incomeDays = it.incomeDays.replaceAt(index, value), incomeErrors = emptyList())
    }

    fun submitIncome() {
        val f = forms.value
        val days = f.incomeDays.mapNotNull { it.trim().toIntOrNull() }
        when (val v = validateSalary(f.incomeName, f.incomeAmount, f.incomePeriod, days, null)) {
            is Validation.Invalid -> forms.update { it.copy(incomeErrors = v.errors) }
            is Validation.Valid -> viewModelScope.launch {
                incomeRepository.addSalary(v.value)
                store.setStep(SETUP_FIXED)
            }
        }
    }

    // =================== Paso 2: gastos fijos ===================

    fun onFixedCategory(id: Long) = forms.update { it.copy(fixedCategory = id, fixedErrors = emptyList(), fixedMessage = null) }

    fun onFixedAmount(value: String) = forms.update { it.copy(fixedAmount = value, fixedErrors = emptyList(), fixedMessage = null) }

    fun onFixedFrequency(frequency: PaymentPeriod) = forms.update {
        it.copy(fixedFrequency = frequency, fixedDays = defaultDays(frequency, "15"), fixedErrors = emptyList())
    }

    fun onFixedDay(index: Int, value: String) = forms.update {
        it.copy(fixedDays = it.fixedDays.replaceAt(index, value), fixedErrors = emptyList())
    }

    /** Agrega el gasto fijo escrito y deja el formulario listo para otro. */
    fun addFixed() {
        val f = forms.value
        val days = f.fixedDays.mapNotNull { it.trim().toIntOrNull() }
        when (val v = validateFixedExpense(f.fixedCategory, f.fixedAmount, f.fixedFrequency, days)) {
            is Validation.Invalid -> forms.update { it.copy(fixedErrors = v.errors, fixedMessage = null) }
            is Validation.Valid -> viewModelScope.launch {
                when (val result = expenseRepository.addFixed(v.value)) {
                    AddExpenseResult.Saved -> forms.update {
                        it.copy(
                            fixedCategory = null,
                            fixedAmount = "",
                            fixedFrequency = null,
                            fixedDays = emptyList(),
                            fixedErrors = emptyList(),
                            fixedMessage = null
                        )
                    }
                    is AddExpenseResult.Rejected -> forms.update {
                        it.copy(
                            fixedMessage = when (result.reason) {
                                ExpenseRejection.NO_SALARY -> NO_SALARY_MESSAGE
                                ExpenseRejection.NO_BUDGET -> NO_BUDGET_MESSAGE
                                ExpenseRejection.FIXED_EXCEEDS_SALARY ->
                                    "Tus gastos fijos no pueden superar tu salario. " +
                                        "Te quedan B/. ${result.maxFixed ?: Money.ZERO} por periodo para gastos fijos."
                            }
                        )
                    }
                }
            }
        }
    }

    fun finishFixed() = store.setStep(SETUP_SAVINGS)

    // =================== Paso 3: ahorro ===================

    fun onSavingsChange(value: String) = forms.update { it.copy(savingsText = value, savingsMessage = null) }

    fun saveSavings() {
        when (val parsed = parsePercent(forms.value.savingsText)) {
            is PercentResult.Error ->
                forms.update { it.copy(savingsMessage = FormMessage(parsed.reason.userMessage(), isError = true)) }
            is PercentResult.Ok -> viewModelScope.launch {
                when (val result = budgetRepository.saveBudget(parsed.percent)) {
                    SaveBudgetResult.Saved -> {
                        forms.update { it.copy(savingsMessage = null) }
                        store.setStep(SETUP_VARIABLE)
                    }
                    SaveBudgetResult.NoSalary ->
                        forms.update { it.copy(savingsMessage = FormMessage(NO_SALARY_MESSAGE, isError = true)) }
                    is SaveBudgetResult.Rejected -> forms.update {
                        it.copy(
                            savingsMessage = FormMessage(
                                when (result.reason) {
                                    BudgetError.FIJOS_IGUAL_O_MAYOR_AL_SALARIO ->
                                        "Tus gastos fijos son iguales o mayores a tu salario. Corrígelos antes de continuar."
                                    BudgetError.AHORRO_EXCEDE_MAXIMO ->
                                        "El ahorro máximo permitido es ${result.maxAhorro ?: Percent.ZERO} %."
                                },
                                isError = true
                            )
                        )
                    }
                }
            }
        }
    }

    fun skipSavings() = store.setStep(SETUP_VARIABLE)

    // =================== Paso 4: gastos variables ===================

    fun onVariableCategory(id: Long) =
        forms.update { it.copy(variableCategory = id, variableErrors = emptyList(), variableMessage = null) }

    fun onVariableAmount(value: String) =
        forms.update { it.copy(variableAmount = value, variableErrors = emptyList(), variableMessage = null) }

    fun addVariable() {
        val f = forms.value
        when (val v = validateVariableExpense(f.variableCategory, f.variableAmount)) {
            is Validation.Invalid -> forms.update { it.copy(variableErrors = v.errors, variableMessage = null) }
            is Validation.Valid -> viewModelScope.launch {
                when (val result = expenseRepository.addVariable(v.value)) {
                    AddExpenseResult.Saved -> forms.update {
                        it.copy(
                            variableCategory = null,
                            variableAmount = "",
                            variableErrors = emptyList(),
                            variableMessage = null,
                            variablesAdded = it.variablesAdded + 1
                        )
                    }
                    is AddExpenseResult.Rejected -> forms.update {
                        it.copy(
                            variableMessage = when (result.reason) {
                                ExpenseRejection.NO_SALARY -> NO_SALARY_MESSAGE
                                else -> NO_BUDGET_MESSAGE
                            }
                        )
                    }
                }
            }
        }
    }

    /** Si omitió el ahorro, puede volver al paso 3 desde el paso 4. */
    fun goToSavings() = store.setStep(SETUP_SAVINGS)

    fun finish() = store.setStep(SETUP_DONE)
}

private fun defaultDays(period: PaymentPeriod, monthlyDay: String): List<String> =
    if (period == PaymentPeriod.MENSUAL) listOf(monthlyDay) else listOf("15", "30")

private fun List<String>.replaceAt(index: Int, value: String): List<String> =
    toMutableList().also { if (index in it.indices) it[index] = value }
