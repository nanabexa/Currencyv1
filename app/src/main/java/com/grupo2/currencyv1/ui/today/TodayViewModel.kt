package com.grupo2.currencyv1.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.currencyv1.data.BudgetRepository
import com.grupo2.currencyv1.data.ExpenseRepository
import com.grupo2.currencyv1.data.HistoryRepository
import com.grupo2.currencyv1.domain.ExpenseType
import com.grupo2.currencyv1.domain.HistoryView
import com.grupo2.currencyv1.domain.Money
import com.grupo2.currencyv1.domain.PaymentPeriod
import com.grupo2.currencyv1.domain.dailyAllowance
import com.grupo2.currencyv1.domain.dailyGreeting
import com.grupo2.currencyv1.domain.dueDeductions
import com.grupo2.currencyv1.domain.periodProgress
import com.grupo2.currencyv1.ui.history.HistoryItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Un descuento de gasto fijo que viene en los próximos días. */
data class UpcomingDeduction(
    val categoryName: String,
    val detail: String,
    val amount: Money,
    val date: LocalDate
)

data class TodayUiState(
    val loaded: Boolean = false,
    val hasSalary: Boolean = false,
    val hasBudget: Boolean = false,
    val greeting: String = "",
    val dateText: String = "",
    /** Presupuesto disponible; null si todavía no hay presupuesto. */
    val available: Money? = null,
    val overspent: Boolean = false,
    val daysLeft: Int = 0,
    val perDay: Money? = null,
    val startText: String = "",
    val nextPayText: String = "",
    /** Fracción del periodo que ya pasó, de 0.0 a 1.0. */
    val elapsed: Float = 0f,
    val upcoming: List<UpcomingDeduction> = emptyList(),
    val todayExpenses: List<HistoryItem> = emptyList()
)

private val SHORT_DATE = DateTimeFormatter.ofPattern("d MMM", Locale("es"))
private val LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("es"))
private val EXPENSE_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun LocalDate.shortText(): String = format(SHORT_DATE).replace(".", "")

private fun LocalDate.longText(): String =
    format(LONG_DATE).replaceFirstChar { it.uppercase() }

/** Cuántos días hacia adelante se buscan descuentos próximos. */
private const val LOOKAHEAD_DAYS = 62L
private const val MAX_UPCOMING = 3

/** Pantalla Hoy: lo que puedes gastar, el avance del periodo, los próximos descuentos y los gastos de hoy. */
class TodayViewModel(
    budgetRepository: BudgetRepository,
    expenseRepository: ExpenseRepository,
    historyRepository: HistoryRepository
) : ViewModel() {

    val uiState: StateFlow<TodayUiState> = combine(
        budgetRepository.observeOverview(),
        expenseRepository.observeFixedRules(),
        expenseRepository.observeCategories(),
        historyRepository.observe(HistoryView.HOY)
    ) { overview, rules, categories, todayExpenses ->
        val today = expenseRepository.today()
        val names = categories.associate { it.id to it.nombre }

        // Próximos descuentos de gastos fijos (desde mañana; el de hoy ya aparece en "Hoy").
        val limit = today.plusDays(LOOKAHEAD_DAYS)
        val upcoming = rules.flatMap { rule ->
            val until = rule.vigenteHasta?.let { minOf(it, limit) } ?: limit
            dueDeductions(rule.diasDescuento, today.plusDays(1), until).map { due ->
                UpcomingDeduction(
                    categoryName = names[rule.categoriaId] ?: "",
                    detail = "Gasto fijo · " +
                        (if (rule.frecuencia == PaymentPeriod.MENSUAL) "mensual" else "quincenal") +
                        " · " + due.date.shortText(),
                    amount = Money(rule.montoCentavos),
                    date = due.date
                )
            }
        }.sortedBy { it.date }.take(MAX_UPCOMING)

        val items = todayExpenses.map {
            val tipo = if (it.gasto.tipo == ExpenseType.FIJO) "Fijo (descuento automático)" else "Variable"
            HistoryItem(
                id = it.gasto.id,
                categoryName = it.categoriaNombre,
                amount = Money(it.gasto.montoCentavos),
                detail = "$tipo · ${it.gasto.fecha.format(EXPENSE_DATE)}"
            )
        }

        if (overview == null) {
            TodayUiState(
                loaded = true,
                greeting = dailyGreeting(today, null),
                dateText = today.longText(),
                todayExpenses = items
            )
        } else {
            val progress = periodProgress(overview.range, today)
            val available = overview.disponible
            TodayUiState(
                loaded = true,
                hasSalary = true,
                hasBudget = overview.budget != null,
                greeting = dailyGreeting(today, overview),
                dateText = today.longText(),
                available = available,
                overspent = overview.excedido,
                daysLeft = progress.daysLeft,
                perDay = available?.let { dailyAllowance(it, progress.daysLeft) },
                startText = overview.range.start.shortText(),
                nextPayText = progress.nextPayDate.shortText(),
                elapsed = progress.elapsed,
                upcoming = upcoming,
                todayExpenses = items
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState())
}
