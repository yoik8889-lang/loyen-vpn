package com.v2ray.ang.ui.loyen.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.v2ray.ang.R
import com.v2ray.ang.dto.entities.SubscriptionCache
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.ui.loyen.screens.LoyenDataHelpers
import com.v2ray.ang.ui.loyen.theme.LoyenPrefsStore
import com.v2ray.ang.ui.mobile.main.MainActivity

/**
 * Smart, non-spammy notification alerts for LOYEN VPN.
 * Enforces a 24-hour cooldown per subscription alert key and respects user category toggles.
 */
object LoyenAlertsManager {
    private const val CHANNEL_STATUS = "loyen_connection_status"
    private const val CHANNEL_SUB_ALERTS = "loyen_subscription_alerts"
    private const val COOLDOWN_MS = 24L * 60L * 60L * 1000L
    private const val PREF_ALERT_PREFIX = "loyen_alert_ts_"

    private fun ensureChannels(context: Context, isPersian: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_STATUS,
                if (isPersian) "وضعیت اتصال LOYEN" else "LOYEN Connection Status",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                setShowBadge(false)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_SUB_ALERTS,
                if (isPersian) "هشدارهای اشتراک LOYEN" else "LOYEN Subscription Alerts",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        )
    }

    private fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    private fun post(context: Context, channelId: String, id: Int, title: String, body: String) {
        if (!canNotify(context)) return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pi)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
    }

    fun notifyConnectionChanged(context: Context, connected: Boolean, serverName: String, isPersian: Boolean) {
        val prefs = LoyenPrefsStore.state.value
        if (connected && !prefs.notifyConnected) return
        if (!connected && !prefs.notifyDisconnected) return
        ensureChannels(context, isPersian)
        val title = if (connected) {
            if (isPersian) "LOYEN VPN متصل شد" else "LOYEN VPN Connected"
        } else {
            if (isPersian) "اتصال LOYEN VPN قطع شد" else "LOYEN VPN Disconnected"
        }
        val body = serverName.ifBlank { "LOYEN VPN" }
        post(context, CHANNEL_STATUS, if (connected) 4101 else 4102, title, body)
    }

    fun evaluateSubscriptions(context: Context, subscriptions: List<SubscriptionCache>, isPersian: Boolean) {
        val prefs = LoyenPrefsStore.state.value
        if (!prefs.notifyExpiryWarning && !prefs.notifyLowTraffic) return
        ensureChannels(context, isPersian)
        val now = System.currentTimeMillis()

        subscriptions.forEach { cache ->
            val usage = cache.subscription.usageInfo ?: return@forEach
            val name = cache.subscription.remarks.ifBlank { usage.title ?: "Subscription" }

            if (prefs.notifyExpiryWarning && usage.expire > 0L) {
                val days = LoyenDataHelpers.remainingDays(usage.expire)
                if (days != null && days in 0L..3L) {
                    val key = "${PREF_ALERT_PREFIX}exp_${cache.guid}"
                    val last = MmkvManager.decodeSettingsString(key)?.toLongOrNull() ?: 0L
                    if (now - last > COOLDOWN_MS) {
                        MmkvManager.encodeSettings(key, now.toString())
                        val title = if (isPersian) "اعتبار اشتراک رو به اتمام است" else "Subscription expiring soon"
                        val body = if (isPersian) "$name: تنها $days روز باقی مانده است." else "$name: $days day(s) remaining."
                        post(context, CHANNEL_SUB_ALERTS, cache.guid.hashCode(), title, body)
                    }
                }
            }

            if (prefs.notifyLowTraffic && usage.total > 0L) {
                val rem = (usage.total - usage.used).coerceAtLeast(0L)
                val ratio = rem.toFloat() / usage.total.toFloat()
                if (ratio < 0.15f) {
                    val key = "${PREF_ALERT_PREFIX}traf_${cache.guid}"
                    val last = MmkvManager.decodeSettingsString(key)?.toLongOrNull() ?: 0L
                    if (now - last > COOLDOWN_MS) {
                        MmkvManager.encodeSettings(key, now.toString())
                        val title = if (isPersian) "حجم اشتراک رو به پایان است" else "Low subscription traffic"
                        val body = if (isPersian) {
                            "$name: ${LoyenDataHelpers.formatBytes(rem)} باقی مانده است."
                        } else {
                            "$name: ${LoyenDataHelpers.formatBytes(rem)} remaining."
                        }
                        post(context, CHANNEL_SUB_ALERTS, cache.guid.hashCode() + 1, title, body)
                    }
                }
            }
        }
    }
}
