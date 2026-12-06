package com.grupo2.currencyv1.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.grupo2.currencyv1.AppContainer
import com.grupo2.currencyv1.CurrencyApplication
import com.grupo2.currencyv1.data.SETUP_DONE
import com.grupo2.currencyv1.ui.goals.GoalsRoute
import com.grupo2.currencyv1.ui.history.HistoryRoute
import com.grupo2.currencyv1.ui.plan.PlanRoute
import com.grupo2.currencyv1.ui.quick.QuickExpenseSheet
import com.grupo2.currencyv1.ui.settings.SettingsHost
import com.grupo2.currencyv1.ui.settings.SettingsPage
import com.grupo2.currencyv1.ui.setup.SetupRoute
import com.grupo2.currencyv1.ui.today.TodayRoute

/**
 * Raíz de la app. Decide si mostrar la configuración inicial (bienvenida y cuatro pasos) o la app
 * principal. Quien ya tenía datos antes de existir la configuración inicial entra directo a la app.
 */
@Composable
fun AppRoot() {
    val container = (LocalContext.current.applicationContext as CurrencyApplication).container

    // Hasta saber si el usuario ya tiene datos, se muestra solo el fondo (evita un parpadeo de la bienvenida).
    var checked by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        container.markExistingUserAsSetUp()
        checked = true
    }
    val setupStep by container.setupStore.step.collectAsState()

    when {
        !checked -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        setupStep < SETUP_DONE -> SetupRoute()
        else -> MainApp(container)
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

/**
 * La app principal.
 * - Cuatro pestañas (Hoy, Plan, Metas, Historial) con el "+" al centro para registrar un gasto variable.
 * - Ajustes (ícono de arriba a la derecha): ingresos, gastos y presupuesto.
 * Se navega con estados simples, sin librería de navegación.
 */
@Composable
private fun MainApp(container: AppContainer) {
    var tab by rememberSaveable { mutableIntStateOf(TAB_HOME) }
    // null = fuera de Ajustes; si no, el nombre de la página de Ajustes abierta.
    var settings by rememberSaveable { mutableStateOf<String?>(null) }
    var showQuickExpense by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    // Desde Android 13 las notificaciones necesitan el permiso del usuario. Se pide al terminar la
    // configuración inicial. Si lo niega, los avisos se muestran dentro de la app (CU-07, flujo 6a).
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
        // Cada pantalla trae su propio encabezado, que ya maneja el espacio de la barra de estado.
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
                    TAB_GOALS -> GoalsRoute(
                        onOpenSettings = { settings = SettingsPage.MENU.name },
                        onGoToBudget = { settings = SettingsPage.BUDGET.name }
                    )
                    else -> HistoryRoute(onOpenSettings = { settings = SettingsPage.MENU.name })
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
}
