package com.banv.admob.mediation.pangle

import android.content.Context
import com.banv.admob.AdPrivacy
import com.banv.admob.MediationNetwork
import com.google.ads.mediation.pangle.PangleMediationAdapter

/**
 * Pangle (ByteDance) through AdMob mediation. The app id / placement ids are entered in the AdMob
 * console. Pangle's SDK lives on ByteDance's Maven: the app's settings.gradle.kts must add
 * `maven("https://artifact.bytedance.com/repository/pangle")`.
 */
public class PangleNetwork : MediationNetwork {
    override val name: String = "Pangle"

    override fun applyPrivacy(context: Context, privacy: AdPrivacy) {
        // Pangle: 1 = consent / allow, 0 = no consent / opted out.
        privacy.gdprConsent?.let { PangleMediationAdapter.setGDPRConsent(if (it) 1 else 0) }
        privacy.doNotSell?.let { PangleMediationAdapter.setPAConsent(if (it) 0 else 1) }
    }
}
