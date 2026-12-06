package com.grupo2.currencyv1.ui.goals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.grupo2.currencyv1.CurrencyApplication
import com.grupo2.currencyv1.domain.Money
import com.grupo2.currencyv1.domain.Percent
import com.grupo2.currencyv1.ui.common.BigMoney
import com.grupo2.currencyv1.ui.common.CapsLabel
import com.grupo2.currencyv1.ui.common.MoneyRow
import com.grupo2.currencyv1.ui.common.RoundedBar
import com.grupo2.currencyv1.ui.common.ScreenHeader
import com.grupo2.currencyv1.ui.common.shortText

/** Punto de entrada: crea el ViewModel con las dependencias de la app. */
@Composable
fun GoalsRoute(onOpenSettings: () -> Unit, onGoToBudget: () -> Unit) {
    val container = (LocalContext.current.applicationContext as CurrencyApplication).container
    val viewModel: GoalsViewModel = viewModel(
        factory = viewModelFactory {
            initializer { GoalsViewModel(container.budgetRepository) }
        }
    )
    GoalsScreen(viewModel, onOpenSettings, onGoToBudget)
}

@Composable
fun GoalsScreen(viewModel: GoalsViewModel, onOpenSettings: () -> Unit, onGoToBudget: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    val overview = state.overview
    val budget = overview?.budget

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { ScreenHeader("Metas", "Tu ahorro, paso a paso", onOpenSettings) }

        if (state.loaded && overview == null) {
            item {
                Text(
                    "Registra tu salario para empezar a ahorrar.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)
                )
            }
        }

        if (overview != null && budget == null) {
            item {
                Column(
                    Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Define cuánto quieres ahorrar de cada sueldo y aquí verás cómo crece tu ahorro.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(onClick = onGoToBudget) { Text("Configurar presupuesto") }
                }
            }
        }

        if (overview != null && budget != null) {
            item { SavingsHero(overview.ahorroAcumulado + budget.ahorro) }
            item {
                MoneyRow(
                    "Ahorro de este periodo",
                    "${budget.ahorroPercent.shortText()} % de tu sueldo",
                    "B/. ${budget.ahorro}"
                )
            }
            item {
                MoneyRow(
                    "Ahorrado en periodos anteriores",
                    "Lo que apartaste y lo que te sobró",
                    "B/. ${overview.ahorroAcumulado}"
                )
            }
            item { PercentCard(budget.ahorroPercent, onGoToBudget) }
        }
    }
}

/** Tarjeta oscura con el ahorro acumulado. */
@Composable
private fun SavingsHero(total: Money) {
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
            CapsLabel("AHORRO ACUMULADO", soft)
            BigMoney(total, scheme.onPrimary, mainSize = 48.sp, decimalSize = 24.sp)
            Text(
                "Suma lo que apartas en este periodo y lo que ya ahorraste en los anteriores. " +
                        "Cada periodo, lo que te sobra también pasa al ahorro.",
                style = MaterialTheme.typography.bodyMedium,
                color = soft
            )
        }
    }
}

/** Tu porcentaje de ahorro, con una barra y el acceso para cambiarlo. */
@Composable
private fun PercentCard(percent: Percent, onChange: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, scheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.foundation.layout.Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text("Tu porcentaje de ahorro", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${percent.shortText()} %",
                    style = MaterialTheme.typography.headlineMedium,
                    color = scheme.tertiary
                )
            }
            RoundedBar(percent.centesimas / 10_000f, fill = scheme.primary, track = scheme.surfaceVariant)
            OutlinedButton(onClick = onChange, modifier = Modifier.fillMaxWidth()) {
                Text("Cambiar porcentaje")
            }
        }
    }
}
