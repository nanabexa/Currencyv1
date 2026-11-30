package com.grupo2.currencyv1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grupo2.currencyv1.ui.common.AppIcons

// Pestañas de primer nivel. El "+" del centro no es una pestaña: abre el registro de gastos variables.
const val TAB_HOME = 0
const val TAB_PLAN = 1
const val TAB_GOALS = 2
const val TAB_HISTORY = 3

/**
 * Barra inferior: Hoy, Plan, [+], Metas, Historial.
 * [plusEnabled] es false mientras no exista el presupuesto: el botón se ve apagado y, al tocarlo,
 * explica qué falta (los gastos variables dependen del presupuesto).
 */
@Composable
fun AppBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    plusEnabled: Boolean,
    onPlus: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(scheme.background)) {
        HorizontalDivider(color = scheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BarItem(Modifier.weight(1f), AppIcons.Sun, "Hoy", selected == TAB_HOME) { onSelect(TAB_HOME) }
            BarItem(Modifier.weight(1f), AppIcons.Calendar, "Plan", selected == TAB_PLAN) { onSelect(TAB_PLAN) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                PlusButton(plusEnabled, onPlus)
            }
            BarItem(Modifier.weight(1f), AppIcons.Target, "Metas", selected == TAB_GOALS) { onSelect(TAB_GOALS) }
            BarItem(Modifier.weight(1f), AppIcons.Bars, "Historial", selected == TAB_HISTORY) { onSelect(TAB_HISTORY) }
        }
        // Espacio para la barra de navegación del sistema (gestos o botones).
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

@Composable
private fun BarItem(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val color = if (selected) scheme.onSurface else scheme.onSurfaceVariant
    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Franja roja sobre la pestaña activa.
        Box(
            Modifier
                .width(28.dp)
                .height(3.dp)
                .background(if (selected) scheme.tertiary else Color.Transparent, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.height(9.dp))
        Icon(icon, contentDescription = null, tint = color)
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun PlusButton(enabled: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (enabled) scheme.tertiary else scheme.outlineVariant,
        contentColor = if (enabled) scheme.onTertiary else scheme.onSurfaceVariant,
        shadowElevation = if (enabled) 6.dp else 0.dp,
        modifier = Modifier
            .offset(y = (-22).dp)
            .size(62.dp)
            .semantics { contentDescription = "Registrar gasto variable" }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(AppIcons.Plus, contentDescription = null, modifier = Modifier.size(30.dp))
        }
    }
}
