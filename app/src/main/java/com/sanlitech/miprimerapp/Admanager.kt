package com.sanlitech.miprimerapp

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback

object AdManager {

    // ── IDs reales ────────────────────────────────────────────────────────
    private const val APP_ID               = "ca-app-pub-2226905045742043~1650400960"
    private const val REWARDED_ID          = "ca-app-pub-2226905045742043/2329562397"
    private const val REWARDED_INTER_ID    = "ca-app-pub-2226905045742043/7815345874"
    private const val APP_OPEN_ID          = "ca-app-pub-2226905045742043/6502264201"

    // ── Estado de cada tipo ───────────────────────────────────────────────
    private var rewardedAd:       RewardedAd?             = null
    private var rewardedInterId:  RewardedInterstitialAd? = null
    private var appOpenAd:        AppOpenAd?              = null

    private var loadingRewarded      = false
    private var loadingRewardedInter = false
    private var loadingAppOpen       = false

    // ══════════════════════════════════════════════════════════════════════
    //  Inicialización
    // ══════════════════════════════════════════════════════════════════════
    fun initialize(context: Context) {
        MobileAds.initialize(context) {
            loadRewarded(context)
            loadRewardedInterstitial(context)
            loadAppOpen(context)
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  1. REWARDED — para desbloquear examen
    // ══════════════════════════════════════════════════════════════════════
    fun loadRewarded(context: Context) {
        if (loadingRewarded || rewardedAd != null) return
        loadingRewarded = true
        RewardedAd.load(context, REWARDED_ID, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd     = ad
                    loadingRewarded = false
                }
                override fun onAdFailedToLoad(e: LoadAdError) {
                    rewardedAd     = null
                    loadingRewarded = false
                }
            }
        )
    }

    fun isRewardedReady() = rewardedAd != null

    // ── Alias para compatibilidad con LearningFragment ────────────────────
    fun isAdReady() = isRewardedReady()
    fun loadAd(context: Context) = loadRewarded(context)

    fun showRewardedAd(
        activity:    Activity,
        onRewarded:  () -> Unit,
        onDismissed: () -> Unit = {},
        onFailed:    () -> Unit = {}
    ) {
        val ad = rewardedAd ?: run { onFailed(); loadRewarded(activity); return }
        var rewarded = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadRewarded(activity)
                if (!rewarded) onDismissed()
            }
        }
        ad.show(activity) { rewarded = true; onRewarded() }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  2. REWARDED INTERSTITIAL — cada 10 frases
    // ══════════════════════════════════════════════════════════════════════
    fun loadRewardedInterstitial(context: Context) {
        if (loadingRewardedInter || rewardedInterId != null) return
        loadingRewardedInter = true
        RewardedInterstitialAd.load(context, REWARDED_INTER_ID, AdRequest.Builder().build(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterId      = ad
                    loadingRewardedInter = false
                }
                override fun onAdFailedToLoad(e: LoadAdError) {
                    rewardedInterId      = null
                    loadingRewardedInter = false
                }
            }
        )
    }

    fun isRewardedInterstitialReady() = rewardedInterId != null

    fun showRewardedInterstitial(
        activity:   Activity,
        onRewarded: () -> Unit = {},
        onFailed:   () -> Unit = {}
    ) {
        val ad = rewardedInterId ?: run { onFailed(); loadRewardedInterstitial(activity); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterId = null
                loadRewardedInterstitial(activity)
            }
        }
        ad.show(activity) { onRewarded() }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  3. APP OPEN — al abrir la app
    // ══════════════════════════════════════════════════════════════════════
    fun loadAppOpen(context: Context) {
        if (loadingAppOpen || appOpenAd != null) return
        loadingAppOpen = true
        AppOpenAd.load(context, APP_OPEN_ID, AdRequest.Builder().build(),  // ✅ CORREGIDO: .build()
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd      = ad
                    loadingAppOpen = false
                }
                override fun onAdFailedToLoad(e: LoadAdError) {
                    appOpenAd      = null
                    loadingAppOpen = false
                }
            }
        )
    }

    fun isAppOpenReady() = appOpenAd != null

    fun showAppOpen(activity: Activity, onComplete: () -> Unit = {}) {
        val ad = appOpenAd ?: run { onComplete(); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                loadAppOpen(activity)
                onComplete()
            }
            override fun onAdFailedToShowFullScreenContent(e: com.google.android.gms.ads.AdError) {
                appOpenAd = null
                loadAppOpen(activity)
                onComplete()
            }
        }
        ad.show(activity)
    }
}