package com.grupo2.currencyv1.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.grupo2.currencyv1.CurrencyApplication
import com.grupo2.currencyv1.ui.common.BigMoney
import com.grupo2.currencyv1.ui.common.CapsLabel
import com.grupo2.currencyv1.ui.common.MoneyRow
import com.grupo2.currencyv1.ui.common.RoundedBar
import com.grupo2.currencyv1.ui.common.ScreenHeader
import com.grupo2.currencyv1.ui.common.SectionTitle
import com.grupo2.currencyv1.ui.common.expenseAmountText

/** Punto de entrada: crea el ViewModel con las dependencias de la app. */
@Composable
fun TodayRoute(onOpenSettings: () -> Unit, onGoToIncomes: () -> Unit, onGoToBudget: () -> Unit) {
    val container = (LocalContext.current.applicationContext as CurrencyApplication).container
    val viewModel: TodayViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                TodayViewModel(container.budgetRepository, container.expenseRepository, container.historyRepository)
            }
        }
    )
    TodayScreen(viewModel, onOpenSettings, onGoToIncomes, onGoToBudget)
}

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onOpenSettings: () -> Unit,
    onGoToIncomes: () -> Unit,
    onGoToBudget: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { ScreenHeader(state.greeting.ifEmpty { "Hola" }, state.dateText, onOpenSettings) }

        if (state.loaded && !state.hasSalary) {
            item {
                Column(
                    Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Registra tu salario para empezar.", style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = onGoToIncomes) { Text("Registrar salario") }
                }
            }
        }

        if (state.hasSalary) {
            item { HeroCard(state) }

            if (!state.hasBudget) {
                item {
                    Column(
                        Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Define cuánto quieres ahorrar para ver cuánto puedes gastar.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = onGoToBudget) { Text("Configurar presupuesto") }
                    }
                }
            }

            if (state.upcoming.isNotEmpty()) {
                item { SectionTitle("Próximos descuentos") }
                items(state.upcoming, key = { "${it.date}-${it.categoryName}-${it.amount.centavos}" }) {
                    MoneyRow(it.categoryName, it.detail, expenseAmountText(it.amount))
                }
            }
        }

        if (state.loaded) {
            item { SectionTitle("Hoy") }
            if (state.todayExpenses.isEmpty()) {
                item {
                    Text(
                        "Aún no hay gastos hoy. Toca el + para registrar uno.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
            } else {
                items(state.todayExpenses, key = { it.id }) {
                    MoneyRow(it.categoryName, it.detail, expenseAmountText(it.amount))
                }
            }
        }
    }
}

/** Tarjeta oscura con lo que se puede gastar, el ritmo diario y el avance del periodo. */
@Composable
private fun HeroCard(state: TodayUiState) {
    val scheme = MaterialTheme.colorScheme
    val soft = scheme.onPrimary.copy(alpha = 0.85f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 24.dp, vertical = 20.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.primary, contentColor = scheme.onPrimary)
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val available = state.available
            if (available == null) {
                CapsLabel("PRESUPUESTO DISPONIBLE", soft)
                Text("Sin configurar", style = MaterialTheme.typography.headlineMedium)
            } else {
                CapsLabel("PUEDES GASTAR", soft)
                BigMoney(available, scheme.onPrimary, mainSize = 52.sp, decimalSize = 26.sp)
                val detail = when {
                    state.overspent -> "Te pasaste del presupuesto de este periodo."
                    state.perDay != null ->
                        "hasta tu próximo pago el ${state.nextPayText}. Unos B/. ${state.perDay} por día " +
                                "durante ${state.daysLeft} ${if (state.daysLeft == 1) "día" else "días"}."
                    else -> "hasta tu próximo pago el ${state.nextPayText}."
                }
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = soft)
            }

            // Avance del periodo: de la última acreditación al próximo pago.
            Column(Modifier.padding(top = 12.dp)) {
                PeriodBar(state.elapsed)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pago ${state.startText}", style = MaterialTheme.typography.bodySmall, color = soft)
                    Text("Próximo pago ${state.nextPayText}", style = MaterialTheme.typography.bodySmall, color = soft)
                }
            }
        }
    }
}

/** Barra del periodo con un punto rojo que marca dónde estamos hoy. */
@Composable
private fun PeriodBar(fraction: Float) {
    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(16.dp)
            .semantics { contentDescription = "Avance del periodo: ${(fraction.coerceIn(0f, 1f) * 100).toInt()} por ciento" }
    ) {
        Box(Modifier.align(Alignment.CenterStart)) {
            RoundedBar(fraction, fill = scheme.onPrimary, track = scheme.onPrimary.copy(alpha = 0.25f), height = 6.dp)
        }
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = maxWidth * fraction.coerceIn(0f, 1f) - 7.dp)
                .size(14.dp)
                .background(scheme.tertiary, CircleShape)
                .border(2.dp, scheme.primary, CircleShape)
        )
    }
}
