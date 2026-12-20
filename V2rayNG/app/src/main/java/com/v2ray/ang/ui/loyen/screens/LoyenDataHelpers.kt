package com.v2ray.ang.ui.loyen.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.dto.entities.SubscriptionCache
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.handler.MmkvManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

const val LOYEN_SUPPORT_HANDLE = "@loyen_shop_bot"
const val LOYEN_SUPPORT_TG_URI = "tg://resolve?domain=loyen_shop_bot"
const val LOYEN_SUPPORT_HTTPS = "https://t.me/loyen_shop_bot"

data class LoyenServerRow(
    val guid: String,
    val name: String,
    val protocol: String,
    val countryCode: String,
    val pingMs: Long,
    val subscriptionId: String,
    val profile: ProfileItem,
)

object LoyenDataHelpers {

    fun loadAllServerRows(): List<LoyenServerRow> {
        val guids = MmkvManager.decodeAllServerList()
        return guids.mapNotNull { guid ->
            val profile = MmkvManager.decodeServerConfig(guid) ?: return@mapNotNull null
            val aff = MmkvManager.decodeServerAffiliationInfo(guid)
            val name = profile.remarks.ifBlank { profile.server.orEmpty().ifBlank { "Server" } }
            LoyenServerRow(
                guid = guid,
                name = name,
                protocol = protocolShortName(profile.configType),
                countryCode = detectCountryCode(name),
                pingMs = aff?.testDelayMillis ?: 0L,
                subscriptionId = profile.subscriptionId,
                profile = profile,
            )
        }
    }

    fun protocolShortName(type: EConfigType): String = when (type) {
        EConfigType.VLESS -> "VLESS"
        EConfigType.VMESS -> "VMess"
        EConfigType.TROJAN -> "Trojan"
        EConfigType.SHADOWSOCKS -> "SS"
        EConfigType.WIREGUARD -> "WG"
        EConfigType.HYSTERIA -> "HY"
        EConfigType.HYSTERIA2 -> "HY2"
        EConfigType.SOCKS -> "SOCKS"
        EConfigType.HTTP -> "HTTP"
        EConfigType.MASQUE -> "MASQUE"
        EConfigType.CUSTOM -> "JSON"
        EConfigType.CUSTOM_OUTBOUND -> "OUT"
        EConfigType.POLICYGROUP -> "GRP"
        EConfigType.PROXYCHAIN -> "CHAIN"
    }

    fun detectCountryCode(remarks: String): String {
        val upper = remarks.uppercase(Locale.ROOT)
        val checks = listOf(
            "DE" to listOf("GERMANY", "FRANKFURT", "BERLIN", "MUNICH", "آلمان", "DE-", " DE ", "🇩🇪"),
            "NL" to listOf("NETHERLANDS", "AMSTERDAM", "HOLLAND", "هلند", "NL-", " NL ", "🇳🇱"),
            "TR" to listOf("TURKEY", "ISTANBUL", "ANKARA", "ترکیه", "TR-", " TR ", "🇹🇷"),
            "US" to listOf("USA", "UNITED STATES", "NEW YORK", "DALLAS", "LOS ANGELES", "آمریکا", "US-", " US ", "🇺🇸"),
            "GB" to listOf("UK", "LONDON", "BRITAIN", "ENGLAND", "انگلیس", "GB-", " GB ", "🇬🇧"),
            "FI" to listOf("FINLAND", "HELSINKI", "فنلاند", "FI-", " FI ", "🇫🇮"),
            "FR" to listOf("FRANCE", "PARIS", "فرانسه", "FR-", " FR ", "🇫🇷"),
            "SE" to listOf("SWEDEN", "STOCKHOLM", "سوئد", "SE-", " SE ", "🇸🇪"),
            "CH" to listOf("SWITZERLAND", "ZURICH", "سوئیس", "CH-", " CH ", "🇨🇭"),
            "SG" to listOf("SINGAPORE", "سنگاپور", "SG-", " SG ", "🇸🇬"),
            "JP" to listOf("JAPAN", "TOKYO", "ژاپن", "JP-", " JP ", "🇯🇵"),
            "AE" to listOf("UAE", "DUBAI", "امارات", "دبی", "AE-", " AE ", "🇦🇪"),
            "CA" to listOf("CANADA", "TORONTO", "کانادا", "CA-", " CA ", "🇨🇦"),
            "PL" to listOf("POLAND", "WARSAW", "لهستان", "PL-", " PL ", "🇵🇱"),
            "IT" to listOf("ITALY", "MILAN", "ایتالیا", "IT-", " IT ", "🇮🇹"),
            "RU" to listOf("RUSSIA", "MOSCOW", "روسیه", "RU-", " RU ", "🇷🇺"),
        )
        for ((code, tokens) in checks) {
            if (tokens.any { upper.contains(it.uppercase(Locale.ROOT)) }) return code
        }
        return "GL"
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        if (gb < 1024.0) return String.format(Locale.US, "%.2f GB", gb)
        return String.format(Locale.US, "%.2f TB", gb / 1024.0)
    }

    fun formatSpeed(bytesPerSec: Long): String {
        if (bytesPerSec <= 0L) return "0.0 KB/s"
        val kb = bytesPerSec / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB/s", kb)
        return String.format(Locale.US, "%.2f MB/s", kb / 1024.0)
    }

    fun formatDuration(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun formatExpiryDate(expireEpochSec: Long): String {
        if (expireEpochSec <= 0L) return "∞"
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return df.format(Date(expireEpochSec * 1000L))
    }

    fun remainingDays(expireEpochSec: Long): Long? {
        if (expireEpochSec <= 0L) return null
        val diffSec = expireEpochSec - (System.currentTimeMillis() / 1000L)
        return max(0L, (diffSec + 86_399L) / 86_400L)
    }

    fun serverCountForSubscription(subId: String): Int =
        MmkvManager.decodeServerList(subId).size

    fun activeSubscriptionForServer(subId: String): SubscriptionCache? {
        val all = MmkvManager.decodeSubscriptions()
        return all.firstOrNull { it.guid == subId } ?: all.firstOrNull()
    }

    fun openTelegramSupport(context: Context, isPersian: Boolean) {
        val tgIntent = Intent(Intent.ACTION_VIEW, Uri.parse(LOYEN_SUPPORT_TG_URI)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedTg = runCatching { context.startActivity(tgIntent); true }.getOrDefault(false)
        if (openedTg) return

        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(LOYEN_SUPPORT_HTTPS)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedWeb = runCatching { context.startActivity(webIntent); true }.getOrDefault(false)
        if (openedWeb) return

        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cb?.setPrimaryClip(ClipData.newPlainText("LOYEN Support", LOYEN_SUPPORT_HANDLE))
        Toast.makeText(
            context,
            if (isPersian) "آیدی پشتیبانی $LOYEN_SUPPORT_HANDLE کپی شد" else "Support handle $LOYEN_SUPPORT_HANDLE copied",
            Toast.LENGTH_SHORT,
        ).show()
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cb?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
