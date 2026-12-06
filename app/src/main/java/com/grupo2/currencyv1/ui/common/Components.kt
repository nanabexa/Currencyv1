package com.grupo2.currencyv1.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo2.currencyv1.domain.Money

/** Tono arena para el segmento de gastos variables (mezcla de los colores de la marca). */
val BudgetTan = Color(0xFFCDB79A)

/** Encabezado de las pantallas principales: título, subtítulo y el engrane de Ajustes a la derecha. */
@Composable
fun ScreenHeader(title: String, subtitle: String, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 24.dp, end = 24.dp, top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Surface(
            onClick = onOpenSettings,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = "Ajustes" }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(AppIcons.Gear, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

/** Monto grande con los decimales más pequeños: "B/. 299" y ".00". */
@Composable
fun BigMoney(amount: Money, color: Color, mainSize: TextUnit, decimalSize: TextUnit) {
    val parts = amount.toString().split(".")
    Text(
        text = buildAnnotatedString {
            append("B/. ${parts[0]}")
            withStyle(SpanStyle(fontSize = decimalSize)) { append("." + parts.getOrElse(1) { "00" }) }
        },
        style = MaterialTheme.typography.displayLarge.copy(fontSize = mainSize, lineHeight = mainSize * 1.15f),
        color = color
    )
}

/** Etiqueta pequeña en mayúsculas, como "PUEDES GASTAR". */
@Composable
fun CapsLabel(text: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.2.sp
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 4.dp)
    )
}

/** Fila de lista: título y detalle a la izquierda, monto a la derecha, con una línea arriba. */
@Composable
fun MoneyRow(title: String, subtitle: String, amount: String) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(amount, style = MaterialTheme.typography.titleSmall)
        }
    }
}

/** Barra de progreso redondeada. [fraction] va de 0.0 a 1.0. */
@Composable
fun RoundedBar(fraction: Float, fill: Color, track: Color, height: androidx.compose.ui.unit.Dp = 8.dp) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .background(track, RoundedCornerShape(height / 2))
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(height)
                .background(fill, RoundedCornerShape(height / 2))
        )
    }
}

/** Texto de monto con signo menos, como en una lista de gastos: "−B/. 5.00". */
fun expenseAmountText(amount: Money): String = "−B/. $amount"
