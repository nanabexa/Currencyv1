package com.grupo2.currencyv1.ui.quick

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.grupo2.currencyv1.CurrencyApplication
import com.grupo2.currencyv1.domain.FieldError
import com.grupo2.currencyv1.ui.common.ErrorText
import com.grupo2.currencyv1.ui.common.userMessage

private val amountErrors = setOf(
    FieldError.AMOUNT_EMPTY,
    FieldError.AMOUNT_NOT_NUMERIC,
    FieldError.AMOUNT_BELOW_MINIMUM,
    FieldError.AMOUNT_TOO_MANY_DECIMALS,
    FieldError.AMOUNT_TOO_LARGE
)

/**
 * Hoja que sube desde abajo al tocar el "+": monto, categoría y guardar. Si todavía no hay
 * presupuesto, explica qué falta y lleva a configurarlo ([onConfigureBudget]).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickExpenseSheet(onDismiss: () -> Unit, onConfigureBudget: () -> Unit) {
    val container = (LocalContext.current.applicationContext as CurrencyApplication).container
    val viewModel: QuickExpenseViewModel = viewModel(
        factory = viewModelFactory {
            initializer { QuickExpenseViewModel(container.expenseRepository, container.budgetRepository) }
        }
    )
    val state by viewModel.uiState.collectAsState()

    // Cada vez que se abre la hoja empieza vacía.
    LaunchedEffect(Unit) { viewModel.reset() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Gasto variable", style = MaterialTheme.typography.headlineSmall)

            if (state.loaded && !state.hasBudget) {
                // Los gastos variables se activan al crear el presupuesto.
                Text(
                    "Para registrar gastos variables primero necesitas tu presupuesto. " +
                        "Así sabemos cuánto puedes gastar.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(onClick = onConfigureBudget, modifier = Modifier.fillMaxWidth()) {
                    Text("Configurar presupuesto")
                }
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Ahora no") }
            } else {
                val amountError = state.errors.firstOrNull { it in amountErrors }
                OutlinedTextField(
                    value = state.amountText,
                    onValueChange = viewModel::onAmountChange,
                    label = { Text("Monto (B/.)") },
                    textStyle = MaterialTheme.typography.headlineMedium,
                    singleLine = true,
                    isError = amountError != null,
                    supportingText = if (amountError != null) {
                        { Text(amountError.userMessage()) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.categories.forEach { category ->
                        FilterChip(
                            selected = state.categoryId == category.id,
                            onClick = { viewModel.onCategorySelect(category.id) },
                            label = { Text(category.name) }
                        )
                    }
                }
                if (FieldError.CATEGORY_MISSING in state.errors) {
                    ErrorText(FieldError.CATEGORY_MISSING.userMessage())
                }

                Text(
                    "Hoy, ${state.dateText}" + (state.available?.let { " · Te quedan B/. $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.message?.let { ErrorText(it) }

                Button(
                    onClick = { viewModel.submit(onSaved = onDismiss) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Guardar gasto") }
            }
        }
    }
}
