package com.grupo2.currencyv1.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Íconos propios dibujados con trazo (los mismos de la vista previa del diseño). Se definen aquí
 * para no depender de la librería de íconos de Material. Se usan con Icon(...), que les aplica el color.
 */
object AppIcons {
    val Sun = strokeIcon(
        "Sun",
        "M 8 12 a 4 4 0 1 0 8 0 a 4 4 0 1 0 -8 0",
        "M 12 3 v 2 M 12 19 v 2 M 3 12 h 2 M 19 12 h 2 M 5.6 5.6 l 1.4 1.4 M 17 17 l 1.4 1.4 M 18.4 5.6 L 17 7 M 7 17 l -1.4 1.4"
    )
    val Calendar = strokeIcon(
        "Calendar",
        "M 7 5 h 10 a 3 3 0 0 1 3 3 v 9 a 3 3 0 0 1 -3 3 H 7 a 3 3 0 0 1 -3 -3 V 8 a 3 3 0 0 1 3 -3 z",
        "M 4 10 h 16 M 9 3 v 4 M 15 3 v 4"
    )
    val Target = strokeIcon(
        "Target",
        "M 4 12 a 8 8 0 1 0 16 0 a 8 8 0 1 0 -16 0",
        "M 8 12 a 4 4 0 1 0 8 0 a 4 4 0 1 0 -8 0",
        "M 12 12 h 0.01"
    )
    val Bars = strokeIcon("Bars", "M 4 19 V 9 M 10 19 V 5 M 16 19 v -7 M 21 19 H 3")
    val Plus = strokeIcon("Plus", "M 12 5 v 14 M 5 12 h 14", width = 2.4f)
    val Back = strokeIcon("Back", "M 15 5 l -7 7 l 7 7")
    val Chevron = strokeIcon("Chevron", "M 9 5 l 7 7 l -7 7")
    val Gear = strokeIcon(
        "Gear",
        "M 19 12 a 7 7 0 0 0 -0.1 -1.2 l 2 -1.5 l -2 -3.4 l -2.3 1 a 7 7 0 0 0 -2 -1.2 L 14.3 3 h -4 l -0.3 2.7 " +
            "a 7 7 0 0 0 -2 1.2 l -2.3 -1 l -2 3.4 l 2 1.5 a 7 7 0 0 0 0 2.4 l -2 1.5 l 2 3.4 l 2.3 -1 " +
            "a 7 7 0 0 0 2 1.2 l 0.3 2.7 h 4 l 0.3 -2.7 a 7 7 0 0 0 2 -1.2 l 2.3 1 l 2 -3.4 l -2 -1.5 " +
            "c 0.1 -0.4 0.1 -0.8 0.1 -1.2 z",
        "M 9 12 a 3 3 0 1 0 6 0 a 3 3 0 1 0 -6 0"
    )
    val Bell = strokeIcon(
        "Bell",
        "M 6 17 V 11 a 6 6 0 0 1 12 0 v 6 l 2 2 H 4 z",
        "M 10 21 a 2 2 0 0 0 4 0"
    )
}

private fun strokeIcon(name: String, vararg paths: String, width: Float = 1.8f): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        for (d in paths) {
            addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
    }.build()
