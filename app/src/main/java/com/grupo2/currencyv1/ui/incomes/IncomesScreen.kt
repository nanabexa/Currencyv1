package com.grupo2.currencyv1.ui.incomes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.grupo2.currencyv1.domain.IncomeType
import com.grupo2.currencyv1.domain.PaymentPeriod
import com.grupo2.currencyv1.ui.common.ErrorText
import com.grupo2.currencyv1.ui.common.FormField
import com.grupo2.currencyv1.ui.common.userMessage

/** Punto de entrada: crea el ViewModel con las dependencias de la app. */
@Composable
fun IncomesRoute() {
    val container = (LocalContext.current.applicationContext as CurrencyApplication).container
    val viewModel: IncomesViewModel = viewModel(
        factory = viewModelFactory {
            initializer { IncomesViewModel(container.incomeRepository) }
        }
    )
    IncomesScreen(viewModel)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomesScreen(viewModel: IncomesViewModel) {
    val state by viewModel.uiState.collectAsState()
    val form by viewModel.form.collectAsState()
    val edit by viewModel.edit.collectAsState()

    // CU-01 paso 1-2: la primera vez, el sistema pide el salario sin que el usuario lo busque.
    LaunchedEffect(state.loaded, state.salaries.isEmpty()) {
        if (state.loaded && state.salaries.isEmpty() && viewModel.form.value == null) {
            viewModel.openSalaryForm()
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Ingresos") }) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.loaded && state.salaries.isEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Registra tu salario para comenzar.", style = MaterialTheme.typography.bodyLarge)
                        Button(onClick = viewModel::openSalaryForm) { Text("Registrar salario") }
                    }
                }
            }

            if (state.salaries.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Salario total", style = MaterialTheme.typography.labelLarge)
                            Text("B/. ${state.salaryTotal}", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                payScheduleText(state.period, state.payDays),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                item { Text("Fuentes de salario (toca una para editarla)", style = MaterialTheme.typography.titleMedium) }
                items(state.salaries, key = { "s${it.id}" }) { item ->
                    IncomeRow(item, onClick = { viewModel.openEdit(item) })
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = viewModel::openSalaryForm) { Text("Agregar otra fuente") }
                        Button(onClick = viewModel::openExtraForm) { Text("Agregar ingreso extra") }
                    }
                }

                if (state.extras.isNotEmpty()) {
                    item { Text("Ingresos extra (toca uno para editarlo)", style = MaterialTheme.typography.titleMedium) }
                    items(state.extras, key = { "e${it.id}" }) { item ->
                        IncomeRow(item, onClick = { viewModel.openEdit(item) })
                    }
                }
            }
        }
    }

    form?.let { IncomeFormDialog(it, viewModel) }
    edit?.let { IncomeEditDialog(it, viewModel) }
}

@Composable
private fun IncomeRow(item: IncomeItem, onClick: () -> Unit) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text(item.detail, style = MaterialTheme.typography.bodySmall)
                if (item.scheduledChange) {
                    Text("Cambio programado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Text("B/. ${item.amount}", style = MaterialTheme.typography.titleMedium)
        }
    }
}

private val amountErrors = setOf(
    FieldError.AMOUNT_EMPTY,
    FieldError.AMOUNT_NOT_NUMERIC,
    FieldError.AMOUNT_BELOW_MINIMUM,
    FieldError.AMOUNT_TOO_MANY_DECIMALS,
    FieldError.AMOUNT_TOO_LARGE
)
private val periodErrors = setOf(FieldError.PERIOD_MISSING, FieldError.PERIOD_MISMATCH)
private val dayErrors = setOf(
    FieldError.PAY_DAYS_INVALID_COUNT,
    FieldError.PAY_DAY_OUT_OF_RANGE,
    FieldError.PAY_DAYS_DUPLICATED
)

private fun List<FieldError>.firstIn(group: Set<FieldError>): FieldError? = firstOrNull { it in group }

private fun dayLabels(period: PaymentPeriod, verb: String): List<String> =
    if (period == PaymentPeriod.MENSUAL) {
        listOf("Día de $verb (1 a 30)")
    } else {
        listOf("Primer día de $verb (1 a 30)", "Segundo día de $verb (1 a 30)")
    }

// ---------------- Alta (CU-01) ----------------

@Composable
private fun IncomeFormDialog(form: IncomeFormState, viewModel: IncomesViewModel) {
    val title = when {
        form.type == IncomeType.EXTRA -> "Agregar ingreso extra"
        form.needsPeriod -> "Registrar salario"
        else -> "Agregar otra fuente"
    }

    AlertDialog(
        onDismissRequest = viewModel::dismissForm,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormField(
                    label = "Nombre",
                    value = form.name,
                    onValueChange = viewModel::onNameChange,
                    error = if (FieldError.NAME_EMPTY in form.errors) FieldError.NAME_EMPTY.userMessage() else null
                )
                FormField(
                    label = "Monto (B/.)",
                    value = form.amountText,
                    onValueChange = viewModel::onAmountChange,
                    error = form.errors.firstIn(amountErrors)?.userMessage(),
                    keyboardType = KeyboardType.Decimal
                )

                if (form.needsPeriod) {
                    Text("Periodo de pago", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = form.period == PaymentPeriod.QUINCENAL,
                            onClick = { viewModel.onPeriodSelect(PaymentPeriod.QUINCENAL) },
                            label = { Text("Quincenal") }
                        )
                        FilterChip(
                            selected = form.period == PaymentPeriod.MENSUAL,
                            onClick = { viewModel.onPeriodSelect(PaymentPeriod.MENSUAL) },
                            label = { Text("Mensual") }
                        )
                    }
                    form.errors.firstIn(periodErrors)?.let { ErrorText(it.userMessage()) }

                    if (form.period != null) {
                        dayLabels(form.period, "acreditación").forEachIndexed { index, label ->
                            FormField(
                                label = label,
                                value = form.dayTexts.getOrElse(index) { "" },
                                onValueChange = { viewModel.onDayChange(index, it) },
                                error = null,
                                keyboardType = KeyboardType.Number
                            )
                        }
                        form.errors.firstIn(dayErrors)?.let { ErrorText(it.userMessage()) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = viewModel::submit) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = viewModel::dismissForm) { Text("Cancelar") } }
    )
}

// ---------------- Modificar y eliminar (CU-09) ----------------

@Composable
private fun IncomeEditDialog(edit: IncomeEditState, viewModel: IncomesViewModel) {
    val isSalary = edit.type == IncomeType.SALARIO

    if (edit.confirmingDelete) {
        // CU-09, flujo alterno 3a: confirmar antes de eliminar.
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text("Eliminar ingreso") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("¿Seguro que quieres eliminar \"${edit.name}\"?")
                    if (isSalary) {
                        FormField(
                            label = "Rige desde (dd/MM/aaaa)",
                            value = edit.effectiveDateText,
                            onValueChange = viewModel::onEditDateChange,
                            error = null
                        )
                    }
                    edit.message?.let { ErrorText(it) }
                }
            },
            confirmButton = { TextButton(onClick = viewModel::confirmDelete) { Text("Sí, eliminar") } },
            dismissButton = { TextButton(onClick = viewModel::cancelDelete) { Text("Cancelar") } }
        )
        return
    }

    AlertDialog(
        onDismissRequest = viewModel::dismissEdit,
        title = { Text(if (isSalary) "Editar salario" else "Editar ingreso extra") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormField(
                    label = "Nombre",
                    value = edit.name,
                    onValueChange = viewModel::onEditNameChange,
                    error = if (FieldError.NAME_EMPTY in edit.errors) FieldError.NAME_EMPTY.userMessage() else null
                )
                FormField(
                    label = "Monto (B/.)",
                    value = edit.amountText,
                    onValueChange = viewModel::onEditAmountChange,
                    error = edit.errors.firstIn(amountErrors)?.userMessage(),
                    keyboardType = KeyboardType.Decimal
                )

                if (isSalary) {
                    // Flujo alterno 4a: cambiar el periodo o los días (se aplica a todas las fuentes).
                    Text("Periodo de pago (aplica a todas tus fuentes)", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = edit.period == PaymentPeriod.QUINCENAL,
                            onClick = { viewModel.onEditPeriodSelect(PaymentPeriod.QUINCENAL) },
                            label = { Text("Quincenal") }
                        )
                        FilterChip(
                            selected = edit.period == PaymentPeriod.MENSUAL,
                            onClick = { viewModel.onEditPeriodSelect(PaymentPeriod.MENSUAL) },
                            label = { Text("Mensual") }
                        )
                    }
                    edit.errors.firstIn(periodErrors)?.let { ErrorText(it.userMessage()) }
                    if (edit.period != null) {
                        dayLabels(edit.period, "acreditación").forEachIndexed { index, label ->
                            FormField(
                                label = label,
                                value = edit.dayTexts.getOrElse(index) { "" },
                                onValueChange = { viewModel.onEditDayChange(index, it) },
                                error = null,
                                keyboardType = KeyboardType.Number
                            )
                        }
                        edit.errors.firstIn(dayErrors)?.let { ErrorText(it.userMessage()) }
                    }

                    // RC-10: el usuario elige desde cuándo rige el cambio (hoy o una fecha futura).
                    FormField(
                        label = "El cambio rige desde (dd/MM/aaaa)",
                        value = edit.effectiveDateText,
                        onValueChange = viewModel::onEditDateChange,
                        error = null
                    )

                    // Paso 5: conservar el % de ahorro o definir uno nuevo.
                    if (edit.currentAhorro != null) {
                        Text("Tu ahorro actual es ${edit.currentAhorro} %", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = edit.keepSavings,
                                onClick = { viewModel.onKeepSavingsChange(true) },
                                label = { Text("Conservar") }
                            )
                            FilterChip(
                                selected = !edit.keepSavings,
                                onClick = { viewModel.onKeepSavingsChange(false) },
                                label = { Text("Definir uno nuevo") }
                            )
                        }
                        if (!edit.keepSavings) {
                            FormField(
                                label = "Nuevo porcentaje de ahorro (%)",
                                value = edit.newAhorroText,
                                onValueChange = viewModel::onNewAhorroChange,
                                error = null,
                                keyboardType = KeyboardType.Decimal
                            )
                        }
                    }
                }

                edit.message?.let { ErrorText(it) }
                TextButton(onClick = viewModel::askDelete) { Text("Eliminar") }
            }
        },
        confirmButton = { TextButton(onClick = viewModel::saveEdit) { Text("Guardar cambios") } },
        dismissButton = { TextButton(onClick = viewModel::dismissEdit) { Text("Cancelar") } }
    )
}