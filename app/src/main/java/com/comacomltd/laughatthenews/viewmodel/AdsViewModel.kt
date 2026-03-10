package com.comacomltd.laughatthenews.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.comacomltd.laughatthenews.data.repository.AdsRepository
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.nativead.NativeAd
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AdsViewModel @Inject constructor(
    private val adsRepository: AdsRepository
) : ViewModel() {

    // Load banner ad (already implemented in repository)
    fun loadBanner() {
        adsRepository.loadBannerAd()
    }

    // Load interstitial ad (already implemented)
    fun loadInterstitial() {
        adsRepository.loadInterstitialAd()
    }

    fun showInterstitial() {
        adsRepository.showInterstitialAd()
    }

    // 🔹 Load a native ad for adapter
    fun loadNativeAd(context: Context, callback: (NativeAd) -> Unit) {
        val adLoader = AdLoader.Builder(context, "ca-app-pub-3940256099942544/2247696110") // Google Test Native Ad ID
            .forNativeAd { nativeAd -> callback(nativeAd) }
            .build()
        adLoader.loadAd(AdRequest.Builder().build())
    }
}