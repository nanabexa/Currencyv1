package com.grupo2.currencyv1.ui.theme

import androidx.compose.ui.graphics.Color

// ---- Los tres colores de la marca ----
val Cream = Color(0xFFF7EBDD)   // fondo
val Brown = Color(0xFF403426)   // texto, botones y tarjetas oscuras
val Red = Color(0xFFF31E0E)     // acento: el "+", la pestaña activa y las cifras grandes

// ---- Mezclas de los tres, para tarjetas, bordes y textos secundarios ----
val CardTone = Color(0xFFEFDFC9)       // tarjetas claras (crema un poco más oscuro)
val CreamLight = Color(0xFFFCF6EE)     // diálogos y hojas (crema más claro)
val Muted = Color(0xFF6A5C49)          // texto secundario (marrón suave)
val OutlineTone = Color(0xFF8F816E)    // bordes de campos de texto
val OutlineSoft = Color(0xFFD8C7AE)    // líneas divisorias

// El rojo de la marca sobre el crema da un contraste de unos 3.6:1: sirve para cifras grandes,
// pero no para texto pequeño. Los mensajes de error usan una variante un poco más oscura.
val ErrorRed = Color(0xFFC4160A)
val ErrorSoft = Color(0xFFFBD9D4)
