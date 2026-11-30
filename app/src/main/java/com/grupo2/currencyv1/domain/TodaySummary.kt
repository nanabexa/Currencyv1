package com.grupo2.currencyv1.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Avance del periodo en curso: cuántos días faltan para el próximo pago y qué fracción ya pasó. */
data class PeriodProgress(
    val nextPayDate: LocalDate,
    val daysLeft: Int,
    /** De 0.0 (acaba de empezar) a 1.0 (llega el próximo pago). */
    val elapsed: Float
)

fun periodProgress(range: PayPeriodRange, today: LocalDate): PeriodProgress {
    val nextPay = range.end.plusDays(1)
    val totalDays = ChronoUnit.DAYS.between(range.start, nextPay).coerceAtLeast(1)
    val elapsedDays = ChronoUnit.DAYS.between(range.start, today).coerceIn(0, totalDays)
    val daysLeft = ChronoUnit.DAYS.between(today, nextPay).coerceAtLeast(0).toInt()
    return PeriodProgress(nextPay, daysLeft, elapsedDays.toFloat() / totalDays.toFloat())
}

/** Cuánto se puede gastar por día hasta el próximo pago. null si no hay disponible o no quedan días. */
fun dailyAllowance(available: Money, daysLeft: Int): Money? =
    if (available > Money.ZERO && daysLeft > 0) available.dividedBy(daysLeft) else null

private val NEUTRAL_GREETINGS = listOf(
    "Nuevo día, mismo presupuesto brillante.",
    "Hola otra vez. ¿Cuidamos tus balboas?",
    "Tu presupuesto te estaba esperando."
)

/**
 * Saludo de la pantalla Hoy. Si queda poco presupuesto avisa con calma; si vas por debajo del ritmo
 * del periodo, lo celebra; en cualquier otro caso rota entre saludos neutros según el día.
 */
fun dailyGreeting(today: LocalDate, overview: BudgetOverview?): String {
    val neutral = NEUTRAL_GREETINGS[today.dayOfYear % NEUTRAL_GREETINGS.size]
    if (overview == null) return neutral
    val total = overview.budget?.variables ?: return neutral
    val available = overview.disponible ?: return neutral
    if (total <= Money.ZERO) return neutral

    val ratio = available.centavos.toDouble() / total.centavos.toDouble()
    if (available <= Money.ZERO || ratio < 0.15) return "Ojo, hoy toca ir con calma."
    // Si queda más presupuesto del que correspondería al tiempo que falta, va bien.
    if (ratio >= 1.0 - periodProgress(overview.range, today).elapsed) return "Hoy vas por buen camino."
    return neutral
}
