package com.sanlitech.miprimerapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.sanlitech.miprimerapp.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var analytics: FirebaseAnalytics
    private lateinit var crashlytics: FirebaseCrashlytics
    private lateinit var googleSignInClient: GoogleSignInClient

    companion object {
        private const val RC_SIGN_IN = 9001
        private const val PRIVACY_URL = "https://sites.google.com/view/mimicry-speak-legal/inicio"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth       = FirebaseAuth.getInstance()
        analytics  = FirebaseAnalytics.getInstance(this)
        crashlytics = FirebaseCrashlytics.getInstance()

        if (auth.currentUser != null) {
            irAlHome()
            return
        }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // ✅ ANIMACIONES AL CARGAR LA PANTALLA
        inicializarAnimaciones()

        setupPrivacyLink()
        setupCheckbox()

        binding.btnGoogleSignIn.setOnClickListener {
            // ✅ ANIMACIÓN DE CLICK
            AnimationHelper.onClickAnimation(binding.btnGoogleSignIn, this)

            if (!binding.checkPrivacy.isChecked) {
                // ✅ ANIMACIÓN MEJORADA PARA EL CHECKBOX (shake + pulse)
                AnimationHelper.shake(binding.checkPrivacy, 400)
                binding.checkPrivacy.postDelayed({
                    AnimationHelper.pulse(binding.checkPrivacy, this)
                }, 400)

                Toast.makeText(
                    this,
                    "Debes aceptar la Política de Privacidad para continuar",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            analytics.logEvent("btn_google_login_click", null)
            iniciarFlujoDeGoogle()
        }
    }

    /**
     * ✅ INICIALIZA TODAS LAS ANIMACIONES DE ENTRADA
     */
    private fun inicializarAnimaciones() {
        // ✅ CORREGIDO: Usar zoomIn en lugar de fadeInFromBottom
        binding.btnGoogleSignIn.alpha = 0f
        binding.btnGoogleSignIn.postDelayed({
            binding.btnGoogleSignIn.animate()
                .alpha(1f)
                .setDuration(300)
                .start()
            AnimationHelper.zoomIn(binding.btnGoogleSignIn, this)
        }, 300)

        // Animación del checkbox y texto de privacidad
        binding.checkPrivacy.alpha = 0f
        binding.checkPrivacy.postDelayed({
            binding.checkPrivacy.animate()
                .alpha(1f)
                .setDuration(300)
                .start()
        }, 500)

        binding.tvPrivacyPolicy.alpha = 0f
        binding.tvPrivacyPolicy.postDelayed({
            binding.tvPrivacyPolicy.animate()
                .alpha(1f)
                .setDuration(300)
                .start()
        }, 600)
    }

    // ── Checkbox: habilita/deshabilita el botón de Google ─────────────────
    private fun setupCheckbox() {
        binding.checkPrivacy.setOnCheckedChangeListener { _, isChecked ->
            // ✅ CORREGIDO: Usar pulse en lugar de checkboxAnimation
            AnimationHelper.pulse(binding.checkPrivacy, this)

            binding.btnGoogleSignIn.animate()
                .alpha(if (isChecked) 1.0f else 0.4f)
                .scaleX(if (isChecked) 1.0f else 0.95f)
                .scaleY(if (isChecked) 1.0f else 0.95f)
                .setDuration(200)
                .start()
        }
    }

    // ── Link clickeable en el texto del checkbox ───────────────────────────
    private fun setupPrivacyLink() {
        val fullText = "Acepto la Política de Privacidad"
        val linkText = "Política de Privacidad"
        val spannable = SpannableString(fullText)
        val start = fullText.indexOf(linkText)
        val end   = start + linkText.length

        spannable.setSpan(
            ForegroundColorSpan(0xFF1a73e8.toInt()),
            start, end,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                // ✅ ANIMACIÓN AL HACER CLICK EN EL LINK
                AnimationHelper.onClickAnimation(binding.tvPrivacyPolicy, this@LoginActivity)
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL)))
            }
        }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        binding.tvPrivacyPolicy.text = spannable
        binding.tvPrivacyPolicy.movementMethod = LinkMovementMethod.getInstance()
        binding.tvPrivacyPolicy.highlightColor = android.graphics.Color.TRANSPARENT
    }

    private fun iniciarFlujoDeGoogle() {
        // ✅ ANIMACIÓN DE CARGA (rotación suave del botón)
        AnimationHelper.rotateSmooth(binding.btnGoogleSignIn, 1000)
        binding.btnGoogleSignIn.isEnabled = false

        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                autenticarConFirebase(account.idToken!!)
            } catch (e: ApiException) {
                // ✅ ANIMACIÓN DE ERROR
                binding.btnGoogleSignIn.isEnabled = true
                AnimationHelper.shake(binding.btnGoogleSignIn, 500)

                crashlytics.log("Google Sign-In falló. Código: ${e.statusCode}")
                crashlytics.recordException(e)
                mostrarError("No se pudo iniciar sesión. Código: ${e.statusCode}")
            }
        }
    }

    private fun autenticarConFirebase(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // ✅ CORREGIDO: Usar writingCheckAnimation en lugar de successAnimation
                    AnimationHelper.writingCheckAnimation(binding.btnGoogleSignIn)

                    val user = auth.currentUser
                    analytics.setUserId(user?.uid)
                    crashlytics.setUserId(user?.uid ?: "unknown")
                    analytics.logEvent(FirebaseAnalytics.Event.LOGIN, bundleOf(
                        FirebaseAnalytics.Param.METHOD to "google"
                    ))

                    // ✅ FADE OUT ANTES DE IR AL HOME
                    AnimationHelper.fadeOut(binding.root, 300)

                    binding.root.postDelayed({
                        irAlHome()
                    }, 300)
                } else {
                    // ✅ ANIMACIÓN DE ERROR
                    binding.btnGoogleSignIn.isEnabled = true
                    AnimationHelper.shake(binding.btnGoogleSignIn, 500)

                    val ex = task.exception
                    crashlytics.log("Firebase auth falló: ${ex?.message}")
                    ex?.let { crashlytics.recordException(it) }
                    mostrarError("Error al autenticar con Firebase")
                }
            }
    }

    private fun irAlHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
        // ✅ ANIMACIÓN DE TRANSICIÓN ENTRE ACTIVITIES
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}