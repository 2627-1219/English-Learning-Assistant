package com.sanlitech.miprimerapp

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import android.widget.TextView

/**
 * TutorialManager
 * ────────────────────────────────────────────────────────────────
 * Gestiona dos cosas:
 *  1. Primera vez: detecta si el onboarding ya se mostró
 *  2. Tooltips: muestra globos de ayuda sobre botones específicos
 *     la primera vez que el usuario los ve
 * ────────────────────────────────────────────────────────────────
 */
object TutorialManager {

    private const val PREFS_NAME        = "tutorial_prefs"
    private const val KEY_ONBOARDING    = "onboarding_done"
    private const val KEY_TIP_MIC       = "tip_mic_shown"
    private const val KEY_TIP_EXAM      = "tip_exam_shown"
    private const val KEY_TIP_LISTEN    = "tip_listen_shown"

    // ── Onboarding ────────────────────────────────────────────────

    /** Devuelve true si el onboarding YA se mostró antes */
    fun isOnboardingDone(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_ONBOARDING, false)
    }

    /** Marca el onboarding como completado */
    fun markOnboardingDone(context: Context) {
        prefs(context).edit().putBoolean(KEY_ONBOARDING, true).apply()
    }

    // ── Tooltips ──────────────────────────────────────────────────

    /**
     * Muestra un tooltip sobre [anchor] con el [message] dado,
     * solo si aún no se ha mostrado ese tooltip (identificado por [key]).
     *
     * El tooltip se cierra al tocar en cualquier lugar.
     *
     * @return true si se mostró el tooltip, false si ya se había mostrado
     */
    fun showTooltipOnce(
        context: Context,
        anchor: View,
        message: String,
        key: String,
        gravity: Int = Gravity.TOP
    ): Boolean {
        if (prefs(context).getBoolean(key, false)) return false

        // Inflar layout del tooltip
        val inflater = LayoutInflater.from(context)
        val tooltipView = inflater.inflate(R.layout.tooltip_bubble, null)
        tooltipView.findViewById<TextView>(R.id.tvTooltipText).text = message

        val popup = PopupWindow(
            tooltipView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true // focusable → se cierra al tocar fuera
        ).apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            isOutsideTouchable = true
            elevation = 12f
        }

        // Mostrar encima o debajo según gravity
        anchor.post {
            if (gravity == Gravity.BOTTOM) {
                popup.showAsDropDown(anchor, 0, 8)
            } else {
                // Encima del anchor
                tooltipView.measure(
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                )
                val yOffset = -(anchor.height + tooltipView.measuredHeight + 16)
                popup.showAsDropDown(anchor, 0, yOffset)
            }
        }

        // Marcar como mostrado
        prefs(context).edit().putBoolean(key, true).apply()
        return true
    }

    // Claves públicas para los tooltips concretos de la app
    val KEY_TOOLTIP_MIC    get() = KEY_TIP_MIC
    val KEY_TOOLTIP_EXAM   get() = KEY_TIP_EXAM
    val KEY_TOOLTIP_LISTEN get() = KEY_TIP_LISTEN

    /** Reinicia todos los tutoriales (útil para debug o botón "Ver tutorial") */
    fun reset(context: Context) {
        prefs(context).edit().clear().apply()
    }

    // ── Privado ───────────────────────────────────────────────────
    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}