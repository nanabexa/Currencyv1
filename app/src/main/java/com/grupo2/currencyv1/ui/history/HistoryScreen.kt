package com.grupo2.currencyv1.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.grupo2.currencyv1.CurrencyApplication
import com.grupo2.currencyv1.domain.HistoryView
import com.grupo2.currencyv1.ui.common.MoneyRow
import com.grupo2.currencyv1.ui.common.ScreenHeader
import com.grupo2.currencyv1.ui.common.expenseAmountText

/** Punto de entrada: crea el ViewModel con las dependencias de la app. */
@Composable
fun HistoryRoute(onOpenSettings: () -> Unit) {
    val container = (LocalContext.current.applicationContext as CurrencyApplication).container
    val viewModel: HistoryViewModel = viewModel(
        factory = viewModelFactory {
            initializer { HistoryViewModel(container.historyRepository) }
        }
    )
    HistoryScreen(viewModel, onOpenSettings)
}

private fun HistoryView.label(): String = when (this) {
    HistoryView.HOY -> "Hoy"
    HistoryView.SEMANAL -> "Semanal"
    HistoryView.MENSUAL -> "Mensual"
    HistoryView.ANUAL -> "Anual"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(viewModel: HistoryViewModel, onOpenSettings: () -> Unit) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { ScreenHeader("Historial", "Revisa tus gastos por periodo", onOpenSettings) }

        // Botones superiores: Hoy, Semanal, Mensual, Anual (RN-01).
        item {
            FlowRow(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryView.values().forEach { view ->
                    FilterChip(
                        selected = state.view == view,
                        onClick = { viewModel.onViewSelect(view) },
                        label = { Text(view.label()) }
                    )
                }
            }
        }

        if (state.loaded) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        state.rangeText,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.items.isNotEmpty()) {
                        Text("Total: B/. ${state.total}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (state.items.isEmpty()) {
                item {
                    // Excepción 4e del caso de uso, o aviso de que aún no hay gastos (precondición).
                    Text(
                        if (state.hasAnyExpense) {
                            "Sin registros en este periodo"
                        } else {
                            "Aún no has registrado gastos. Toca el + para agregar el primero."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
            }

            items(state.items, key = { it.id }) {
                MoneyRow(it.categoryName, it.detail, expenseAmountText(it.amount))
            }
        }
    }
}
