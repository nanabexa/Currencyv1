package com.grupo2.currencyv1.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.grupo2.currencyv1.ui.budget.BudgetRoute
import com.grupo2.currencyv1.ui.common.AppIcons
import com.grupo2.currencyv1.ui.expenses.ExpensesRoute
import com.grupo2.currencyv1.ui.incomes.IncomesRoute

/** Pantallas dentro de Ajustes. */
enum class SettingsPage { MENU, INCOMES, EXPENSES, BUDGET }

/**
 * Ajustes: el menú y las pantallas de edición (ingresos, gastos y presupuesto). Los ajustes se abren
 * con el ícono de arriba a la derecha de las pestañas principales.
 */
@Composable
fun SettingsHost(page: SettingsPage, onOpen: (SettingsPage) -> Unit, onBack: () -> Unit) {
    // Al aplicar el espacio de la barra de estado aquí, las pantallas de abajo no lo repiten.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(AppIcons.Back, contentDescription = "Volver") }
            Text("Ajustes", style = MaterialTheme.typography.titleLarge)
        }
        Box(Modifier.weight(1f)) {
            when (page) {
                SettingsPage.MENU -> SettingsMenu(onOpen)
                SettingsPage.INCOMES -> IncomesRoute()
                SettingsPage.EXPENSES -> ExpensesRoute()
                SettingsPage.BUDGET -> BudgetRoute()
            }
        }
    }
}

@Composable
private fun SettingsMenu(onOpen: (SettingsPage) -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Edita tus datos",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SettingsRow("Ingresos", "Tus fuentes de salario y los ingresos extra") { onOpen(SettingsPage.INCOMES) }
        SettingsRow("Gastos", "Gastos fijos y registros del mes") { onOpen(SettingsPage.EXPENSES) }
        SettingsRow("Presupuesto y límite", "Tu ahorro y el aviso de presupuesto bajo") { onOpen(SettingsPage.BUDGET) }
        SettingsRow("Notificaciones", "Permisos y avisos de la app en Android") {
            // Abre la pantalla del sistema donde se activan o desactivan los avisos de esta app.
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            context.startActivity(intent)
        }
    }
}

@Composable
private fun SettingsRow(title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
