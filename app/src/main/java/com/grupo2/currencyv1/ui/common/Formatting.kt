package com.grupo2.currencyv1.ui.common

import com.grupo2.currencyv1.domain.Percent

/** Porcentaje sin ceros de sobra: 20.00 -> "20", 12.50 -> "12.5", 12.55 -> "12.55". */
fun Percent.shortText(): String {
    val whole = centesimas / 100
    val fraction = centesimas % 100
    return when {
        fraction == 0 -> "$whole"
        fraction % 10 == 0 -> "$whole.${fraction / 10}"
        else -> "$whole.${fraction.toString().padStart(2, '0')}"
    }
}
