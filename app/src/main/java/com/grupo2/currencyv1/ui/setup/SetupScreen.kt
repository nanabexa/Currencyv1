package com.grupo2.currencyv1.ui.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.grupo2.currencyv1.CurrencyApplication
import com.grupo2.currencyv1.data.SETUP_FIXED
import com.grupo2.currencyv1.data.SETUP_INCOME
import com.grupo2.currencyv1.data.SETUP_SAVINGS
import com.grupo2.currencyv1.data.SETUP_WELCOME
import com.grupo2.currencyv1.domain.FieldError
import com.grupo2.currencyv1.domain.PaymentPeriod
import com.grupo2.currencyv1.ui.common.ErrorText
import com.grupo2.currencyv1.ui.common.FormField
import com.grupo2.currencyv1.ui.common.userMessage

/** Punto de entrada: crea el ViewModel con las dependencias de la app. */
@Composable
fun SetupRoute() {
    val container = (LocalContext.current.applicationContext as CurrencyApplication).container
    val viewModel: SetupViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SetupViewModel(
                    container.setupStore,
                    container.incomeRepository,
                    container.expenseRepository,
                    container.budgetRepository
                )
            }
        }
    )
    SetupScreen(viewModel)
}

@Composable
fun SetupScreen(viewModel: SetupViewModel) {
    val state by viewModel.uiState.collectAsState()
    when (state.step) {
        SETUP_WELCOME -> WelcomeStep(onStart = viewModel::start)
        SETUP_INCOME -> IncomeStep(state, viewModel)
        SETUP_FIXED -> FixedStep(state, viewModel)
        SETUP_SAVINGS -> SavingsStep(state, viewModel)
        else -> VariableStep(state, viewModel)
    }
}

// ---------------------------------------------------------------------------------------------
// Bienvenida
// ---------------------------------------------------------------------------------------------

@Composable
private fun WelcomeStep(onStart: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxSize()
            .background(scheme.background)
            .clipToBounds()
    ) {
        // Decoración: un círculo rojo grande y un anillo, en la esquina de arriba a la derecha.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-60).dp)
                .size(240.dp)
                .background(scheme.tertiary, CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 10.dp, y = 10.dp)
                .size(150.dp)
                .border(2.dp, scheme.background, CircleShape)
        )

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Text(
                "Currency",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                color = scheme.tertiary
            )
            Spacer(Modifier.weight(1f))
            Text(
                "Hoy también vas a ahorrar, ¿verdad?",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, lineHeight = 46.sp)
            )
            Text(
                "Yo te ayudo a que sea fácil y bonito.",
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
            Spacer(Modifier.weight(1f))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Tu ingreso", "Tus gastos fijos", "Tu ahorro", "Tus gastos variables")
                    .forEachIndexed { index, label ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                Modifier
                                    .size(24.dp)
                                    .background(scheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${index + 1}", style = MaterialTheme.typography.labelMedium, color = scheme.onPrimary)
                            }
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
            }
            Button(
                onClick = onStart,
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth()
                    .height(56.dp)
            ) { Text("Comenzar") }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Estructura común de los pasos
// ---------------------------------------------------------------------------------------------

@Composable
private fun StepBar(step: Int) {
    val scheme = MaterialTheme.colorScheme
    Column {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 1..4) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(5.dp)
                        .background(if (i <= step) scheme.primary else scheme.surfaceVariant, RoundedCornerShape(3.dp))
                )
            }
        }
        Text(
            "Paso $step de 4",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

/** Página de un paso: barra de progreso, título, contenido que se desplaza y botones abajo. */
@Composable
private fun SetupPage(
    step: Int,
    title: String,
    subtitle: String,
    primaryText: String,
    onPrimary: () -> Unit,
    secondaryText: String? = null,
    onSecondary: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.systemBars)
            .imePadding()
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StepBar(step)
            Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 8.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            content()
        }
        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onPrimary, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text(primaryText) }
            if (secondaryText != null) {
                TextButton(onClick = onSecondary, modifier = Modifier.fillMaxWidth()) { Text(secondaryText) }
            }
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

// ---------------------------------------------------------------------------------------------
// Paso 1: ingreso
// ---------------------------------------------------------------------------------------------

@Composable
private fun IncomeStep(state: SetupUiState, viewModel: SetupViewModel) {
    val f = state.forms
    SetupPage(
        step = 1,
        title = "¿Cuánto ganas?",
        subtitle = "Con tu sueldo calculamos cuánto puedes gastar. Si tienes más de una fuente, las agregas después en Ajustes.",
        primaryText = "Continuar",
        onPrimary = viewModel::submitIncome
    ) {
        FormField(
            label = "Nombre",
            value = f.incomeName,
            onValueChange = viewModel::onIncomeName,
            error = if (FieldError.NAME_EMPTY in f.incomeErrors) FieldError.NAME_EMPTY.userMessage() else null
        )
        FormField(
            label = "Monto (B/.)",
            value = f.incomeAmount,
            onValueChange = viewModel::onIncomeAmount,
            error = f.incomeErrors.firstIn(amountErrors)?.userMessage(),
            keyboardType = KeyboardType.Decimal
        )
        Text("Periodo de pago", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = f.incomePeriod == PaymentPeriod.QUINCENAL,
                onClick = { viewModel.onIncomePeriod(PaymentPeriod.QUINCENAL) },
                label = { Text("Quincenal") }
            )
            FilterChip(
                selected = f.incomePeriod == PaymentPeriod.MENSUAL,
                onClick = { viewModel.onIncomePeriod(PaymentPeriod.MENSUAL) },
                label = { Text("Mensual") }
            )
        }
        f.incomeErrors.firstIn(periodErrors)?.let { ErrorText(it.userMessage()) }
        if (f.incomePeriod != null) {
            dayLabels(f.incomePeriod, "acreditación").forEachIndexed { index, label ->
                FormField(
                    label = label,
                    value = f.incomeDays.getOrElse(index) { "" },
                    onValueChange = { viewModel.onIncomeDay(index, it) },
                    error = null,
                    keyboardType = KeyboardType.Number
                )
            }
            f.incomeErrors.firstIn(dayErrors)?.let { ErrorText(it.userMessage()) }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Paso 2: gastos fijos
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FixedStep(state: SetupUiState, viewModel: SetupViewModel) {
    val f = state.forms
    SetupPage(
        step = 2,
        title = "¿Qué pagas siempre?",
        subtitle = "Alquiler, servicios, préstamos. Los descontamos solos en su día. Puedes omitir este paso y agregarlos después.",
        primaryText = if (state.fixedAdded.isEmpty()) "Omitir por ahora" else "Continuar",
        onPrimary = viewModel::finishFixed
    ) {
        state.fixedAdded.forEach { item ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(item.categoryName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        item.schedule,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("B/. ${item.amount}", style = MaterialTheme.typography.titleSmall)
            }
        }

        Text("Categoría", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            state.categories.forEach { category ->
                FilterChip(
                    selected = f.fixedCategory == category.id,
                    onClick = { viewModel.onFixedCategory(category.id) },
                    label = { Text(category.name) }
                )
            }
        }
        if (FieldError.CATEGORY_MISSING in f.fixedErrors) ErrorText(FieldError.CATEGORY_MISSING.userMessage())

        FormField(
            label = "Monto (B/.)",
            value = f.fixedAmount,
            onValueChange = viewModel::onFixedAmount,
            error = f.fixedErrors.firstIn(amountErrors)?.userMessage(),
            keyboardType = KeyboardType.Decimal
        )
        Text("Frecuencia", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = f.fixedFrequency == PaymentPeriod.QUINCENAL,
                onClick = { viewModel.onFixedFrequency(PaymentPeriod.QUINCENAL) },
                label = { Text("Quincenal") }
            )
            FilterChip(
                selected = f.fixedFrequency == PaymentPeriod.MENSUAL,
                onClick = { viewModel.onFixedFrequency(PaymentPeriod.MENSUAL) },
                label = { Text("Mensual") }
            )
        }
        if (FieldError.FREQUENCY_MISSING in f.fixedErrors) ErrorText(FieldError.FREQUENCY_MISSING.userMessage())
        if (f.fixedFrequency != null) {
            dayLabels(f.fixedFrequency, "descuento").forEachIndexed { index, label ->
                FormField(
                    label = label,
                    value = f.fixedDays.getOrElse(index) { "" },
                    onValueChange = { viewModel.onFixedDay(index, it) },
                    error = null,
                    keyboardType = KeyboardType.Number
                )
            }
            f.fixedErrors.firstIn(dayErrors)?.let { ErrorText(it.userMessage()) }
        }
        f.fixedMessage?.let { ErrorText(it) }
        OutlinedButton(onClick = viewModel::addFixed, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar gasto fijo")
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Paso 3: ahorro
// ---------------------------------------------------------------------------------------------

@Composable
private fun SavingsStep(state: SetupUiState, viewModel: SetupViewModel) {
    val f = state.forms
    SetupPage(
        step = 3,
        title = "¿Cuánto quieres ahorrar?",
        subtitle = "Después de tus gastos fijos te quedan B/. ${state.remaining} (${state.remainingPercent} %). " +
            "Elige qué porcentaje de tu sueldo apartar; el resto es para tus gastos variables.",
        primaryText = "Guardar y continuar",
        onPrimary = viewModel::saveSavings,
        secondaryText = "Omitir por ahora",
        onSecondary = viewModel::skipSavings
    ) {
        if (state.maxAhorro == null) {
            ErrorText(
                "Tus gastos fijos son iguales o mayores a tu salario. Puedes omitir este paso y corregirlos en Ajustes."
            )
        } else {
            FormField(
                label = "Porcentaje de ahorro (%)",
                value = f.savingsText,
                onValueChange = viewModel::onSavingsChange,
                error = null,
                keyboardType = KeyboardType.Decimal
            )
            Text(
                "Máximo permitido: ${state.maxAhorro} %",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            state.preview?.let { preview ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Ahorro")
                            Text("B/. ${preview.ahorro} · ${preview.ahorroPercent} %", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Gastos variables")
                            Text("B/. ${preview.variables} · ${preview.variablesPercent} %", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }
        f.savingsMessage?.let { msg ->
            if (msg.isError) ErrorText(msg.text) else Text(msg.text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Paso 4: gastos variables
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VariableStep(state: SetupUiState, viewModel: SetupViewModel) {
    val f = state.forms
    SetupPage(
        step = 4,
        title = "¿Algún gasto de hoy?",
        subtitle = "Registra un gasto variable si ya hiciste alguno. Después lo harás con el botón + de la barra de abajo.",
        primaryText = "Terminar",
        onPrimary = viewModel::finish
    ) {
        if (!state.hasBudget) {
            // Los gastos variables dependen del presupuesto: hasta que exista, esta parte está desactivada.
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Los gastos variables se activan cuando tienes tu presupuesto. " +
                            "Si omitiste el ahorro, puedes configurarlo ahora o después desde Ajustes.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(onClick = viewModel::goToSavings, modifier = Modifier.fillMaxWidth()) {
                        Text("Configurar ahorro")
                    }
                }
            }
        } else {
            FormField(
                label = "Monto (B/.)",
                value = f.variableAmount,
                onValueChange = viewModel::onVariableAmount,
                error = f.variableErrors.firstIn(amountErrors)?.userMessage(),
                keyboardType = KeyboardType.Decimal
            )
            Text("Categoría", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.categories.forEach { category ->
                    FilterChip(
                        selected = f.variableCategory == category.id,
                        onClick = { viewModel.onVariableCategory(category.id) },
                        label = { Text(category.name) }
                    )
                }
            }
            if (FieldError.CATEGORY_MISSING in f.variableErrors) ErrorText(FieldError.CATEGORY_MISSING.userMessage())
            f.variableMessage?.let { ErrorText(it) }
            OutlinedButton(onClick = viewModel::addVariable, modifier = Modifier.fillMaxWidth()) {
                Text("Agregar gasto")
            }
            if (f.variablesAdded > 0) {
                Text(
                    if (f.variablesAdded == 1) "Agregaste 1 gasto." else "Agregaste ${f.variablesAdded} gastos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
