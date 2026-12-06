package com.grupo2.currencyv1.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Pasos de la configuración inicial.
const val SETUP_WELCOME = 0
const val SETUP_INCOME = 1
const val SETUP_FIXED = 2
const val SETUP_SAVINGS = 3
const val SETUP_VARIABLE = 4
const val SETUP_DONE = 5

/** Dónde va el usuario en la configuración inicial. Se guarda para retomarla si cierra la app a medias. */
interface SetupStore {
    val step: StateFlow<Int>
    fun setStep(value: Int)
}

/** Guarda el paso en SharedPreferences (viene con Android; no usa la base de datos ni internet). */
class SharedPrefsSetupStore(context: Context) : SetupStore {
    private val prefs = context.getSharedPreferences("setup", Context.MODE_PRIVATE)
    private val _step = MutableStateFlow(prefs.getInt(KEY_STEP, SETUP_WELCOME))

    override val step: StateFlow<Int> = _step.asStateFlow()

    override fun setStep(value: Int) {
        prefs.edit().putInt(KEY_STEP, value).apply()
        _step.value = value
    }

    private companion object {
        const val KEY_STEP = "step"
    }
}
