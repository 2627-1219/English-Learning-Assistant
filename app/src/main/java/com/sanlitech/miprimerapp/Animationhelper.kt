package com.sanlitech.miprimerapp

import android.view.View
import android.view.animation.AnimationUtils
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.animation.AnimatorSet
import android.content.Context

/**
 * 🎬 ANIMATION HELPER PERSONALIZADO PARA MIMICRY SPEAK
 *
 * Optimizado para:
 * - LoginActivity
 * - OnboardingActivity
 * - MainActivity + 5 Fragments
 * - Dark theme
 * - BottomNavigationView
 */
object AnimationHelper {

    // ════════════════════════════════════════════════════════════════════
    // 🔐 ANIMACIONES PARA LOGIN
    // ════════════════════════════════════════════════════════════════════

    fun loginTitleAnimation(view: View) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 0.8f, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.8f, 1.0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY, alpha)
        set.duration = 800
        set.start()
    }

    fun loginInputAnimation(view: View, index: Int = 0) {
        view.postDelayed({
            val translateX = ObjectAnimator.ofFloat(view, "translationX", 200f, 0f)
            val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

            val set = AnimatorSet()
            set.playTogether(translateX, alpha)
            set.duration = 600
            set.start()
        }, index * 150L)
    }

    fun loginButtonAnimation(view: View) {
        view.postDelayed({
            val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 0.5f, 1.0f)
            val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.5f, 1.0f)
            val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

            val set = AnimatorSet()
            set.playTogether(scaleX, scaleY, alpha)
            set.duration = 700
            set.start()
        }, 600)
    }

    fun loginErrorAnimation(view: View) {
        val shake = ObjectAnimator.ofFloat(view, "translationX", 0f, 20f, -20f, 20f, -20f, 0f)
        shake.duration = 500
        shake.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // 🎯 ANIMACIONES PARA ONBOARDING
    // ════════════════════════════════════════════════════════════════════

    fun onboardingSlideIn(view: View) {
        val translateX = ObjectAnimator.ofFloat(view, "translationX", 500f, 0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

        val set = AnimatorSet()
        set.playTogether(translateX, alpha)
        set.duration = 600
        set.start()
    }

    fun onboardingSlideOut(view: View) {
        val translateX = ObjectAnimator.ofFloat(view, "translationX", 0f, -500f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 0f)

        val set = AnimatorSet()
        set.playTogether(translateX, alpha)
        set.duration = 600
        set.start()
    }

    fun onboardingDotAnimation(view: View) {
        val scale = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.3f, 1f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0.5f, 1f, 0.5f)

        val set = AnimatorSet()
        set.playTogether(scale, alpha)
        set.duration = 500
        set.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // 📱 ANIMACIONES PARA BOTTOM NAVIGATION
    // ════════════════════════════════════════════════════════════════════

    fun navItemClick(view: View?) {
        if (view == null) return
        val scale = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.85f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.85f, 1f)

        val set = AnimatorSet()
        set.playTogether(scale, scaleY)
        set.duration = 300
        set.start()
    }

    fun fragmentEnter(view: View) {
        val translateY = ObjectAnimator.ofFloat(view, "translationY", 100f, 0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

        val set = AnimatorSet()
        set.playTogether(translateY, alpha)
        set.duration = 400
        set.start()
    }

    fun fragmentExit(view: View) {
        val translateY = ObjectAnimator.ofFloat(view, "translationY", 0f, 100f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 0f)

        val set = AnimatorSet()
        set.playTogether(translateY, alpha)
        set.duration = 300
        set.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // 📚 LEARNING (A1→C1)
    // ════════════════════════════════════════════════════════════════════

    fun learningCardAnimation(view: View) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 0.9f, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.9f, 1.0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY, alpha)
        set.duration = 500
        set.start()
    }

    fun learningFlipCard(view: View) {
        val rotationY = ObjectAnimator.ofFloat(view, "rotationY", 0f, 180f)
        rotationY.duration = 600
        rotationY.start()
    }

    fun learningProgressAnimation(view: View) {
        val rotate = ObjectAnimator.ofFloat(view, "rotation", 0f, 360f)
        rotate.duration = 2000
        rotate.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // 🎤 SHADOWING (Shadow)
    // ════════════════════════════════════════════════════════════════════

    fun shadowingRecordAnimation(view: View) {
        val pulse = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.15f, 1f)
        val pulseY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.15f, 1f)

        pulse.duration = 800
        pulseY.duration = 800
        pulse.repeatCount = ValueAnimator.INFINITE
        pulse.repeatMode = ValueAnimator.RESTART
        pulseY.repeatCount = ValueAnimator.INFINITE
        pulseY.repeatMode = ValueAnimator.RESTART

        val set = AnimatorSet()
        set.playTogether(pulse, pulseY)
        set.start()
    }

    fun shadowingPlayAnimation(view: View) {
        val rotate = ObjectAnimator.ofFloat(view, "rotation", 0f, 360f)
        rotate.duration = 1500
        rotate.start()
    }

    fun shadowingWaveAnimation(view: View) {
        val translateY = ObjectAnimator.ofFloat(view, "translationY", 0f, -20f, 0f)
        translateY.duration = 1000
        translateY.repeatCount = ValueAnimator.INFINITE
        translateY.repeatMode = ValueAnimator.REVERSE
        translateY.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // 🔤 PHONETICS
    // ════════════════════════════════════════════════════════════════════

    fun phoneticsLetterAnimation(view: View) {
        val slideIn = ObjectAnimator.ofFloat(view, "translationX", -100f, 0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

        val set = AnimatorSet()
        set.playTogether(slideIn, alpha)
        set.duration = 500
        set.start()
    }

    fun phoneticsSoundAnimation(view: View) {
        val rotate = ObjectAnimator.ofFloat(view, "rotation", -15f, 15f, -15f, 0f)
        rotate.duration = 400
        rotate.start()
    }

    fun phoneticsPulseAnimation(view: View) {
        val scale = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.2f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.2f, 1f)

        scale.duration = 600
        scaleY.duration = 600
        scale.repeatCount = ValueAnimator.INFINITE
        scale.repeatMode = ValueAnimator.RESTART
        scaleY.repeatCount = ValueAnimator.INFINITE
        scaleY.repeatMode = ValueAnimator.RESTART

        val set = AnimatorSet()
        set.playTogether(scale, scaleY)
        set.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // ✍️ WRITING
    // ════════════════════════════════════════════════════════════════════

    fun writingInputAnimation(view: View) {
        val translateX = ObjectAnimator.ofFloat(view, "translationX", 50f, 0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

        val set = AnimatorSet()
        set.playTogether(translateX, alpha)
        set.duration = 500
        set.start()
    }

    fun writingCheckAnimation(view: View) {
        val scale = ObjectAnimator.ofFloat(view, "scaleX", 0f, 1.1f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0f, 1.1f, 1f)

        val set = AnimatorSet()
        set.playTogether(scale, scaleY)
        set.duration = 600
        set.start()
    }

    fun writingErrorAnimation(view: View) {
        val shake = ObjectAnimator.ofFloat(view, "translationX", 0f, 10f, -10f, 10f, -10f, 0f)
        shake.duration = 400
        shake.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // 🗂️ FLASHCARD (Vocab)
    // ════════════════════════════════════════════════════════════════════

    fun flashcardFlipAnimation(view: View) {
        val rotationY = ObjectAnimator.ofFloat(view, "rotationY", 0f, 360f)
        rotationY.duration = 600
        rotationY.start()
    }

    fun flashcardBounceAnimation(view: View) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.1f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.1f, 1f)

        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY)
        set.duration = 500
        set.start()
    }

    fun flashcardNextAnimation(view: View) {
        val translateX = ObjectAnimator.ofFloat(view, "translationX", 0f, 200f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 0f)

        val set = AnimatorSet()
        set.playTogether(translateX, alpha)
        set.duration = 400
        set.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // 🎯 ANIMACIONES GENERALES REUTILIZABLES
    // ════════════════════════════════════════════════════════════════════

    fun rotateSmooth(view: View, duration: Long = 2000) {
        val rotation = ObjectAnimator.ofFloat(view, "rotation", 0f, 360f)
        rotation.duration = duration
        rotation.repeatCount = ValueAnimator.INFINITE
        rotation.repeatMode = ValueAnimator.RESTART
        rotation.start()
    }

    fun bounce(view: View, context: Context) {
        val anim = AnimationUtils.loadAnimation(context, R.anim.bounce)
        view.startAnimation(anim)
    }

    fun pulse(view: View, context: Context) {
        val anim = AnimationUtils.loadAnimation(context, R.anim.pulse)
        view.startAnimation(anim)
    }

    fun shake(view: View, duration: Long = 500) {
        val shakeAmount = 10f
        val shake = ObjectAnimator.ofFloat(view, "translationX", 0f, shakeAmount, -shakeAmount, shakeAmount, -shakeAmount, 0f)
        shake.duration = duration
        shake.start()
    }

    fun fadeIn(view: View, duration: Long = 600) {
        val fadeIn = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)
        fadeIn.duration = duration
        fadeIn.start()
    }

    fun fadeOut(view: View, duration: Long = 600) {
        val fadeOut = ObjectAnimator.ofFloat(view, "alpha", 1f, 0f)
        fadeOut.duration = duration
        fadeOut.start()
    }

    fun slideInLeft(view: View, context: Context) {
        val anim = AnimationUtils.loadAnimation(context, R.anim.slide_in_left)
        view.startAnimation(anim)
    }

    fun slideInRight(view: View, context: Context) {
        val anim = AnimationUtils.loadAnimation(context, R.anim.slide_in_right)
        view.startAnimation(anim)
    }

    fun zoomIn(view: View, context: Context) {
        val anim = AnimationUtils.loadAnimation(context, R.anim.zoom_in)
        view.startAnimation(anim)
    }

    fun onClickAnimation(view: View, context: Context) {
        bounce(view, context)
    }

    fun rotate(view: View, duration: Long = 1000) {
        val rotation = ObjectAnimator.ofFloat(view, "rotation", 0f, 360f)
        rotation.duration = duration
        rotation.start()
    }

    fun scale(view: View, fromScale: Float, toScale: Float, duration: Long = 600) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", fromScale, toScale)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", fromScale, toScale)
        scaleX.duration = duration
        scaleY.duration = duration

        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY)
        set.start()
    }

    fun translateX(view: View, fromX: Float, toX: Float, duration: Long = 600) {
        val translateX = ObjectAnimator.ofFloat(view, "translationX", fromX, toX)
        translateX.duration = duration
        translateX.start()
    }

    fun translateY(view: View, fromY: Float, toY: Float, duration: Long = 600) {
        val translateY = ObjectAnimator.ofFloat(view, "translationY", fromY, toY)
        translateY.duration = duration
        translateY.start()
    }

    fun vibrate(view: View, duration: Long = 300) {
        val vibrate = ObjectAnimator.ofFloat(view, "translationX", 0f, 5f, -5f, 5f, -5f, 0f)
        vibrate.duration = duration
        vibrate.start()
    }

    // ════════════════════════════════════════════════════════════════════
    // 🎬 SECUENCIAS DE ANIMACIONES (Múltiples vistas)
    // ════════════════════════════════════════════════════════════════════

    fun animateStaggered(
        views: List<View>,
        animationType: String = "slideInLeft",
        delayIncrement: Long = 100,
        context: Context? = null
    ) {
        views.forEachIndexed { index, view ->
            val delay = index * delayIncrement
            view.postDelayed({
                when (animationType) {
                    "slideInLeft" -> if (context != null) slideInLeft(view, context)
                    "slideInRight" -> if (context != null) slideInRight(view, context)
                    "zoomIn" -> if (context != null) zoomIn(view, context)
                    "bounce" -> if (context != null) bounce(view, context)
                    "fadeIn" -> fadeIn(view, 600)
                    else -> if (context != null) slideInLeft(view, context)
                }
            }, delay)
        }
    }

    fun animateButtonGroup(
        buttons: List<View>,
        context: Context,
        delayIncrement: Long = 100
    ) {
        buttons.forEachIndexed { index, button ->
            button.postDelayed({
                val scale = ObjectAnimator.ofFloat(button, "scaleX", 0.5f, 1.0f)
                val scaleY = ObjectAnimator.ofFloat(button, "scaleY", 0.5f, 1.0f)
                val alpha = ObjectAnimator.ofFloat(button, "alpha", 0f, 1f)

                val set = AnimatorSet()
                set.playTogether(scale, scaleY, alpha)
                set.duration = 600
                set.start()
            }, index * delayIncrement)
        }
    }

    fun animateElementGroup(
        elements: List<View>,
        context: Context,
        delayIncrement: Long = 150
    ) {
        elements.forEachIndexed { index, element ->
            val delay = index * delayIncrement
            element.postDelayed({
                val scale = ObjectAnimator.ofFloat(element, "scaleX", 0.8f, 1.0f)
                val scaleY = ObjectAnimator.ofFloat(element, "scaleY", 0.8f, 1.0f)
                val alpha = ObjectAnimator.ofFloat(element, "alpha", 0f, 1f)

                val set = AnimatorSet()
                set.playTogether(scale, scaleY, alpha)
                set.duration = 500
                set.start()
            }, delay)
        }
    }

    // ════════════════════════════════════════════════════════════════════
    // 🔄 ANIMACIONES REPETITIVAS
    // ════════════════════════════════════════════════════════════════════

    fun heartbeat(view: View, duration: Long = 800) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.1f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.1f, 1f)

        scaleX.duration = duration
        scaleY.duration = duration
        scaleX.repeatCount = ValueAnimator.INFINITE
        scaleX.repeatMode = ValueAnimator.RESTART
        scaleY.repeatCount = ValueAnimator.INFINITE
        scaleY.repeatMode = ValueAnimator.RESTART

        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY)
        set.start()
    }

    fun breathing(view: View, duration: Long = 2000) {
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.5f, 1f)
        alpha.duration = duration
        alpha.repeatCount = ValueAnimator.INFINITE
        alpha.repeatMode = ValueAnimator.REVERSE
        alpha.start()
    }

    fun floating(view: View, distance: Float = 30f, duration: Long = 2000) {
        val translate = ObjectAnimator.ofFloat(view, "translationY", 0f, -distance, 0f)
        translate.duration = duration
        translate.repeatCount = ValueAnimator.INFINITE
        translate.repeatMode = ValueAnimator.REVERSE
        translate.start()
    }

    fun shakeAndPulse(view: View, duration: Long = 500) {
        val shake = ObjectAnimator.ofFloat(view, "translationX", 0f, 20f, -20f, 20f, -20f, 0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.7f, 1f)

        shake.duration = duration
        alpha.duration = duration

        val set = AnimatorSet()
        set.playTogether(shake, alpha)
        set.start()
    }

    fun flipCardWithPulse(view: View, duration: Long = 600) {
        val rotationY = ObjectAnimator.ofFloat(view, "rotationY", 0f, 360f)
        val scale = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.1f, 1f)

        rotationY.duration = duration
        scale.duration = duration

        val set = AnimatorSet()
        set.playTogether(rotationY, scale)
        set.start()
    }

    fun bounceWithGlow(view: View, context: Context) {
        bounce(view, context)
        view.postDelayed({
            val glow = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.8f, 1f)
            glow.duration = 400
            glow.start()
        }, 100)
    }

    fun animateCardAppearance(view: View, duration: Long = 700, delay: Long = 0) {
        view.postDelayed({
            val scale = ObjectAnimator.ofFloat(view, "scaleX", 0.8f, 1.0f)
            val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.8f, 1.0f)
            val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)
            val translationY = ObjectAnimator.ofFloat(view, "translationY", 50f, 0f)

            val set = AnimatorSet()
            set.playTogether(scale, scaleY, alpha, translationY)
            set.duration = duration
            set.start()
        }, delay)
    }

    fun animateButtonAppearance(view: View, duration: Long = 600, delay: Long = 0) {
        view.postDelayed({
            val scale = ObjectAnimator.ofFloat(view, "scaleX", 0.5f, 1.0f)
            val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.5f, 1.0f)
            val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

            val set = AnimatorSet()
            set.playTogether(scale, scaleY, alpha)
            set.duration = duration
            set.start()
        }, delay)
    }

    fun exitWithFade(view: View, duration: Long = 400) {
        val fadeOut = ObjectAnimator.ofFloat(view, "alpha", 1f, 0f)
        val scaleDown = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.8f)
        val scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.8f)

        val set = AnimatorSet()
        set.playTogether(fadeOut, scaleDown, scaleDownY)
        set.duration = duration
        set.start()
    }

    fun slideUpAndFade(view: View, distance: Float = 100f, duration: Long = 600) {
        val translate = ObjectAnimator.ofFloat(view, "translationY", 0f, -distance)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 0f)

        val set = AnimatorSet()
        set.playTogether(translate, alpha)
        set.duration = duration
        set.start()
    }

    fun slideDownAndFadeIn(view: View, distance: Float = 100f, duration: Long = 600) {
        view.translationY = distance
        view.alpha = 0f

        val translate = ObjectAnimator.ofFloat(view, "translationY", distance, 0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)

        val set = AnimatorSet()
        set.playTogether(translate, alpha)
        set.duration = duration
        set.start()
    }

    fun onClickWithRipple(view: View) {
        val scaleDown = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.95f)
        val scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.95f)

        scaleDown.duration = 150
        scaleDownY.duration = 150

        val scaleUp = ObjectAnimator.ofFloat(view, "scaleX", 0.95f, 1f)
        val scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 0.95f, 1f)

        scaleUp.duration = 150
        scaleUpY.duration = 150

        val set = AnimatorSet()
        set.playSequentially(
            AnimatorSet().apply { playTogether(scaleDown, scaleDownY) },
            AnimatorSet().apply { playTogether(scaleUp, scaleUpY) }
        )
        set.start()
    }

    fun onClickWithRotation(view: View) {
        val rotation = ObjectAnimator.ofFloat(view, "rotation", 0f, 5f, -5f, 0f)
        rotation.duration = 300
        rotation.start()
    }
}