package com.v2ray.ang.ui.loyen.security

import android.app.Activity
import android.view.WindowManager
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.SubscriptionUpdater
import com.v2ray.ang.util.LogUtil

object LoyenSecurityManager {

    fun applyScreenshotProtection(activity: Activity, enabled: Boolean) {
        if (enabled) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    fun canAuthenticate(activity: Activity): Boolean {
        val manager = BiometricManager.from(activity)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        return manager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!canAuthenticate(activity)) {
            onSuccess()
            return
        }
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError(errString.toString())
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()
        prompt.authenticate(info)
    }

    /** Masks sensitive subscription URLs so tokens are never exposed in UI or logs. */
    fun maskUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val schemeEnd = trimmed.indexOf("://")
        if (schemeEnd <= 0) return "••••••••"
        val afterScheme = trimmed.substring(schemeEnd + 3)
        val hostEnd = afterScheme.indexOf('/').takeIf { it >= 0 } ?: afterScheme.length
        val host = afterScheme.substring(0, hostEnd)
        val scheme = trimmed.substring(0, schemeEnd)
        return "$scheme://$host/••••••"
    }

    /** Clears all stored subscriptions and servers safely when explicitly confirmed by the user. */
    fun clearAllLocalSubscriptionsAndServers() {
        runCatching {
            val subs = MmkvManager.decodeSubscriptions()
            subs.forEach {
                SubscriptionUpdater.cancelOne(subId = it.guid)
                MmkvManager.removeSubscription(it.guid)
            }
            MmkvManager.removeAllServer()
        }.onFailure { e ->
            LogUtil.e(AppConfig.TAG, "Failed to clear local subscription data", e)
        }
    }
}
