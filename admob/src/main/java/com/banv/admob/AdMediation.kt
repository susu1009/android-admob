package com.banv.admob

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.google.android.gms.ads.MobileAds

/**
 * Privacy signals forwarded to mediation networks that don't (only) read the IAB TCF string UMP
 * writes. `null` = leave the network's own default / TCF handling alone.
 */
public data class AdPrivacy(
    /** GDPR: user consented to personalized ads (EEA/UK). */
    val gdprConsent: Boolean? = null,
    /** US state laws (CCPA…): user opted out of the sale/sharing of personal data. */
    val doNotSell: Boolean? = null,
)

/**
 * One mediation network shipped as a `:mediation-<name>` module. Modules announce themselves in
 * their manifest (`<meta-data android:name="com.banv.admob.mediation.<name>"
 * android:value="com.banv.admob.MediationNetwork" />`), so an app only adds the dependency.
 */
public interface MediationNetwork {
    public val name: String

    /** Called on the main thread before the SDK starts and whenever [AdKit.setPrivacy] changes. */
    public fun applyPrivacy(context: Context, privacy: AdPrivacy)
}

/** Mediation networks found in the merged manifest, plus the privacy signals sent to them. */
public class AdMediation internal constructor() {
    private var networks: List<MediationNetwork>? = null

    /** Current privacy signals (see [AdKit.setPrivacy]). */
    public var privacy: AdPrivacy = AdPrivacy()
        internal set

    /** Names of the networks linked into this app, e.g. `[AppLovin, Pangle]`. */
    public fun installed(context: Context): List<String> = networks(context).map { it.name }

    internal fun apply(context: Context) {
        networks(context).forEach { network ->
            runCatching { network.applyPrivacy(context, privacy) }
                .onFailure { Log.w(TAG, "${network.name}: applyPrivacy failed", it) }
        }
    }

    /**
     * Google's Ad Inspector: shows each mediation network's init state and which source filled
     * the last requests. Only opens on test devices ([AdConfig.testDeviceIds] or an emulator).
     */
    public fun openAdInspector(activity: Activity, onDone: (errorMessage: String?) -> Unit = {}) {
        MobileAds.openAdInspector(activity) { error -> onDone(error?.message) }
    }

    private fun networks(context: Context): List<MediationNetwork> =
        networks ?: discover(context.applicationContext).also { networks = it }

    private fun discover(context: Context): List<MediationNetwork> {
        val meta = runCatching {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= 33) {
                pm.getApplicationInfo(context.packageName, PackageManager.ApplicationInfoFlags.of(PackageManager.GET_META_DATA.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
            }
            info.metaData
        }.getOrNull() ?: return emptyList()
        return meta.keySet()
            .filter { it.startsWith(META_PREFIX) && meta.getString(it) == META_VALUE }
            .sorted()
            .mapNotNull { className ->
                runCatching {
                    Class.forName(className).getDeclaredConstructor().newInstance() as MediationNetwork
                }.onFailure { Log.w(TAG, "Cannot load mediation network $className", it) }.getOrNull()
            }
    }

    private companion object {
        const val TAG = "AdKit"
        const val META_PREFIX = "com.banv.admob.mediation."
        val META_VALUE: String = MediationNetwork::class.java.name
    }
}
