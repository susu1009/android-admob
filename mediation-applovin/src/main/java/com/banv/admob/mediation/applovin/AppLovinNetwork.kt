package com.banv.admob.mediation.applovin

import android.content.Context
import com.applovin.sdk.AppLovinPrivacySettings
import com.banv.admob.AdPrivacy
import com.banv.admob.MediationNetwork

/**
 * AppLovin through AdMob mediation. The SDK key is entered in the AdMob console (ad source
 * mapping), not here. AppLovin also reads the TCF string UMP writes; the explicit flags below
 * are only sent when the app sets them via `AdKit.setPrivacy`.
 */
public class AppLovinNetwork : MediationNetwork {
    override val name: String = "AppLovin"

    override fun applyPrivacy(context: Context, privacy: AdPrivacy) {
        privacy.gdprConsent?.let { AppLovinPrivacySettings.setHasUserConsent(it, context) }
        privacy.doNotSell?.let { AppLovinPrivacySettings.setDoNotSell(it, context) }
    }
}
