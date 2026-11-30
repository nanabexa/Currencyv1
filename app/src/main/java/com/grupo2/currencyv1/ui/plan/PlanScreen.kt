package com.grupo2.currencyv1.ui.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.grupo2.currencyv1.CurrencyApplication
import com.grupo2.currencyv1.domain.BudgetOverview
import com.grupo2.currencyv1.domain.Money
import com.grupo2.currencyv1.domain.PaymentPeriod
import com.grupo2.currencyv1.domain.Percent
import com.grupo2.currencyv1.domain.percentOf
import com.grupo2.currencyv1.ui.common.BigMoney
import com.grupo2.currencyv1.ui.common.BudgetTan
import com.grupo2.currencyv1.ui.common.CapsLabel
import com.grupo2.currencyv1.ui.common.RoundedBar
import com.grupo2.currencyv1.ui.common.ScreenHeader
import java.time.format.DateTimeFormatter

private val RANGE_DATE = DateTimeFormatter.ofPattern("dd/MM")

/** Punto de entrada: crea el ViewModel con las dependencias de la app. */
@Composable
fun PlanRoute(onOpenSettings: () -> Unit, onGoToIncomes: () -> Unit, onGoToBudget: () -> Unit) {
    val container = (LocalContext.current.applicationContext as CurrencyApplication).container
    val viewModel: PlanViewModel = viewModel(
        factory = viewModelFactory {
            initializer { PlanViewModel(container.budgetRepository) }
        }
    )
    PlanScreen(viewModel, onOpenSettings, onGoToIncomes, onGoToBudget)
}

@Composable
fun PlanScreen(
    viewModel: PlanViewModel,
    onOpenSettings: () -> Unit,
    onGoToIncomes: () -> Unit,
    onGoToBudget: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val overview = state.overview

    val subtitle = if (overview == null) {
        "Tu presupuesto, de pago a pago"
    } else {
        val tipo = if (overview.period == PaymentPeriod.MENSUAL) "sueldo mensual" else "sueldo quincenal"
        "Del ${overview.range.start.format(RANGE_DATE)} al ${overview.range.end.format(RANGE_DATE)} · $tipo"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { ScreenHeader("Plan", subtitle, onOpenSettings) }

        if (state.loaded && overview == null) {
            item {
                Column(
                    Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Registra tu salario para ver tu plan.", style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = onGoToIncomes) { Text("Registrar salario") }
                }
            }
        }

        if (overview != null) {
            item { SalaryCard(overview) }

            if (overview.budget == null) {
                item {
                    Column(
                        Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Define cuánto quieres ahorrar y el resto de tu sueldo se reparte en gastos variables.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = onGoToBudget) { Text("Configurar presupuesto") }
                    }
                }
            } else {
                item { SpentSection(overview) }
                item { LimitCard(state.limit, onGoToBudget) }
            }

            if (overview.extras > Money.ZERO) {
                item {
                    Text(
                        "Ingresos extra de este periodo: B/. ${overview.extras}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

/** Sueldo del periodo y cómo se reparte: fijos, ahorro y variables. */
@Composable
private fun SalaryCard(overview: BudgetOverview) {
    val scheme = MaterialTheme.colorScheme
    val budget = overview.budget

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(Modifier.padding(22.dp)) {
            CapsLabel("SUELDO DEL PERIODO")
            BigMoney(overview.salarioTotal, scheme.onSurface, mainSize = 40.sp, decimalSize = 22.sp)

            // Barra repartida en tres segmentos, con el ancho de cada porcentaje.
            val fijosPercent = overview.fijosPercent
            val remainingPercent = Percent((10_000 - fijosPercent.centesimas).coerceAtLeast(0))
            Row(
                Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .height(16.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                if (budget != null) {
                    Segment(budget.fijosPercent, scheme.primary)
                    Segment(budget.ahorroPercent, scheme.tertiary)
                    Segment(budget.variablesPercent, BudgetTan)
                } else {
                    Segment(fijosPercent, scheme.primary)
                    Segment(remainingPercent, BudgetTan)
                }
            }

            Column(Modifier.padding(top = 8.dp)) {
                if (budget != null) {
                    LegendRow(scheme.primary, "Gastos fijos", budget.fijos, budget.fijosPercent)
                    LegendRow(scheme.tertiary, "Ahorro", budget.ahorro, budget.ahorroPercent)
                    LegendRow(BudgetTan, "Gastos variables", budget.variables, budget.variablesPercent)
                } else {
                    LegendRow(scheme.primary, "Gastos fijos", overview.fijos, fijosPercent)
                    LegendRow(
                        BudgetTan,
                        "Te queda",
                        overview.salarioTotal - overview.fijos,
                        remainingPercent
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Segment(percent: Percent, color: Color) {
    if (percent.centesimas > 0) {
        Box(
            Modifier
                .weight(percent.centesimas.toFloat())
                .height(16.dp)
                .background(color)
        )
    }
}

@Composable
private fun LegendRow(color: Color, title: String, amount: Money, percent: Percent) {
    Column {
        androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(14.dp).background(color, RoundedCornerShape(4.dp)))
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
            Column(horizontalAlignment = Alignment.End) {
                Text("B/. $amount", style = MaterialTheme.typography.titleSmall)
                Text(
                    "$percent %",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Cuánto se ha gastado en variables del total del periodo, con su porcentaje en rojo. */
@Composable
private fun SpentSection(overview: BudgetOverview) {
    val scheme = MaterialTheme.colorScheme
    val total = overview.budget?.variables ?: return
    val spentPercent = if (total > Money.ZERO) percentOf(overview.gastosVariables, total) else Percent.ZERO
    val fraction = spentPercent.centesimas / 10_000f

    Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(Modifier.weight(1f)) {
                CapsLabel("GASTADO EN VARIABLES")
                Text(
                    "B/. ${overview.gastosVariables}",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    "de B/. $total",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }
            Text(
                "${spentPercent.centesimas / 100} %",
                style = MaterialTheme.typography.headlineMedium,
                color = if (overview.excedido) scheme.error else scheme.tertiary
            )
        }
        Box(Modifier.padding(top = 10.dp)) {
            RoundedBar(fraction, fill = scheme.primary, track = scheme.surfaceVariant)
        }
    }
}

/** Aviso de presupuesto bajo: muestra el límite y lleva a configurarlo. */
@Composable
private fun LimitCard(limit: Money?, onGoToBudget: () -> Unit) {
    Card(
        onClick = onGoToBudget,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Aviso de presupuesto bajo", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (limit != null) "Te avisamos al llegar a este monto" else "Aún no tienes un límite",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (limit != null) {
                Text("B/. $limit", style = MaterialTheme.typography.titleLarge)
            } else {
                TextButton(onClick = onGoToBudget) { Text("Configurar") }
            }
        }
    }
}
