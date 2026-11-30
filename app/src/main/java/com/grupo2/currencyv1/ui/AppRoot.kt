package com.grupo2.currencyv1.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.grupo2.currencyv1.CurrencyApplication
import com.grupo2.currencyv1.ui.common.AppIcons
import com.grupo2.currencyv1.ui.history.HistoryRoute
import com.grupo2.currencyv1.ui.plan.PlanRoute
import com.grupo2.currencyv1.ui.today.TodayRoute
import com.grupo2.currencyv1.ui.quick.QuickExpenseSheet
import com.grupo2.currencyv1.ui.settings.SettingsHost
import com.grupo2.currencyv1.ui.settings.SettingsPage

/**
 * Raíz de la app.
 * - Cuatro pestañas (Hoy, Plan, Metas, Historial) con el "+" al centro para registrar un gasto variable.
 * - Ajustes (ícono de arriba a la derecha): ingresos, gastos y presupuesto.
 * Se navega con estados simples, sin librería de navegación.
 */
@Composable
fun AppRoot() {
    var tab by rememberSaveable { mutableIntStateOf(TAB_HOME) }
    // null = fuera de Ajustes; si no, el nombre de la página de Ajustes abierta.
    var settings by rememberSaveable { mutableStateOf<String?>(null) }
    var showQuickExpense by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val container = (context.applicationContext as CurrencyApplication).container

    // Desde Android 13 las notificaciones necesitan el permiso del usuario. Si lo niega, los avisos
    // se muestran dentro de la app (CU-07, flujo alterno 6a).
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        val needsPermission = Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (needsPermission) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    // El "+" se ve apagado hasta que exista el presupuesto.
    val hasBudget by container.expenseRepository.observeHasBudget().collectAsState(initial = false)

    val currentSettings = settings?.let { SettingsPage.valueOf(it) }

    // El botón "atrás" del teléfono: de una pantalla de Ajustes vuelve al menú; del menú, a las pestañas.
    BackHandler(enabled = currentSettings != null) {
        settings = if (currentSettings == SettingsPage.MENU) null else SettingsPage.MENU.name
    }

    if (currentSettings != null) {
        SettingsHost(
            page = currentSettings,
            onOpen = { settings = it.name },
            onBack = { settings = if (currentSettings == SettingsPage.MENU) null else SettingsPage.MENU.name }
        )
    } else {
        // Cada pantalla trae su propia barra superior, que ya maneja el espacio de la barra de estado.
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                AppBottomBar(
                    selected = tab,
                    onSelect = { tab = it },
                    plusEnabled = hasBudget,
                    onPlus = { showQuickExpense = true }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (tab) {
                    TAB_HOME -> TodayRoute(
                        onOpenSettings = { settings = SettingsPage.MENU.name },
                        onGoToIncomes = { settings = SettingsPage.INCOMES.name },
                        onGoToBudget = { settings = SettingsPage.BUDGET.name }
                    )
                    TAB_PLAN -> PlanRoute(
                        onOpenSettings = { settings = SettingsPage.MENU.name },
                        onGoToIncomes = { settings = SettingsPage.INCOMES.name },
                        onGoToBudget = { settings = SettingsPage.BUDGET.name }
                    )
                    TAB_GOALS -> GoalsPlaceholder()
                    else -> HistoryRoute()
                }
                // Hoy y Plan ya traen su propio engrane en el encabezado. Metas e Historial todavía usan
                // la barra superior de antes (se rediseñan en D4), así que ahí el engrane flota encima.
                if (tab == TAB_GOALS || tab == TAB_HISTORY) IconButton(
                    onClick = { settings = SettingsPage.MENU.name },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .size(64.dp)
                ) {
                    Icon(AppIcons.Gear, contentDescription = "Ajustes")
                }
            }
        }
    }

    if (showQuickExpense) {
        QuickExpenseSheet(
            onDismiss = { showQuickExpense = false },
            onConfigureBudget = {
                showQuickExpense = false
                settings = SettingsPage.BUDGET.name
            }
        )
    }

    // Aviso dentro de la app cuando no se pudo mostrar la notificación del sistema.
    val inAppAlert by container.alertEngine.inAppAlert.collectAsState()
    inAppAlert?.let { message ->
        AlertDialog(
            onDismissRequest = container.alertEngine::dismissInAppAlert,
            title = { Text("Aviso de tu presupuesto") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = container.alertEngine::dismissInAppAlert) { Text("Entendido") }
            }
        )
    }
}

/** Provisional hasta la iteración D4, donde se diseña la pantalla de Metas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalsPlaceholder() {
    Scaffold(topBar = { TopAppBar(title = { Text("Metas") }) }) { padding ->
        Box(Modifier.padding(padding).padding(24.dp)) {
            Text(
                "Aquí verás tu ahorro, paso a paso. Esta pantalla se diseña en el siguiente paso del rediseño.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
