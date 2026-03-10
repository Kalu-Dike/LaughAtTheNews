package com.comacomltd.laughatthenews

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LaughAtTheNewsApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Initialize AdMob
        MobileAds.initialize(this)

        // AppContextProvider.init(this)
        // SessionManager.init(this)

        /*
        // Optional: AdMob test device configuration (enable if needed)
        if (BuildConfig.DEBUG) {
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder()
                    .setTestDeviceIds(listOf(BuildConfig.ADMOB_TEST_DEVICE_ID))
                    .build()
            )
        }
        */
    }
}