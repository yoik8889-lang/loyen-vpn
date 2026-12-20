package com.v2ray.ang.ui.loyen.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.v2ray.ang.BuildConfig
import com.v2ray.ang.enums.Language
import com.v2ray.ang.handler.AppLocaleManager
import com.v2ray.ang.ui.loyen.components.LoyenGlassCard
import com.v2ray.ang.ui.loyen.components.LoyenIcons
import com.v2ray.ang.ui.loyen.components.LoyenLiquidButton
import com.v2ray.ang.ui.loyen.components.LoyenLiquidToggle
import com.v2ray.ang.ui.loyen.theme.LocalLoyenPalette
import com.v2ray.ang.ui.loyen.theme.LoyenImportConfirmMode
import com.v2ray.ang.ui.loyen.theme.LoyenPrefsStore
import com.v2ray.ang.ui.loyen.theme.LoyenThemePreset
import com.v2ray.ang.ui.mobile.main.component.MainDestination

private val ACCENT_SWATCHES = listOf(
    Color(0xFFE4ECF5),
    Color(0xFF7CC4FF),
    Color(0xFF0A84FF),
    Color(0xFFD4AF37),
    Color(0xFFB392FF),
    Color(0xFFFF6B8B),
    Color(0xFF3BF58D),
)

private val GLOW_SWATCHES = listOf(
    Color(0xFF8DF0C8),
    Color(0xFF56C2FF),
    Color(0xFFF3C969),
    Color(0xFFC4B5FD),
    Color(0xFFFB7185),
    Color(0xFFFFFFFF),
    Color(0xFF3BF58D),
)

@Composable
fun LoyenSettingsScreen(
    backdrop: Backdrop,
    isPersian: Boolean,
    onNavigateLegacy: (MainDestination) -> Unit,
    onClearAllLocalData: () -> Unit,
    onToggleScreenshotProtection: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    val prefs by LoyenPrefsStore.state.collectAsState()
    val context = LocalContext.current
    var showClearConfirm by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = if (isPersian) "تنظیمات" else "Settings",
                color = palette.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        // Appearance & Dynamic Theme Studio
        item {
            LoyenGlassCard(backdrop = backdrop, cornerRadius = 26.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(LoyenIcons.Palette, if (isPersian) "ظاهر و شیشه مایع" else "Appearance & Liquid Glass")

                    // Horizontal Theme Preview Gallery
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LoyenThemePreset.entries.forEach { preset ->
                            val selected = prefs.preset == preset
                            Column(
                                modifier = Modifier
                                    .width(96.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(palette.textPrimary.copy(alpha = if (selected) 0.14f else 0.05f))
                                    .border(
                                        width = if (selected) 1.5.dp else 0.6.dp,
                                        color = if (selected) palette.accent else palette.textPrimary.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clickable { LoyenPrefsStore.selectPreset(preset, resetCustomColors = true) }
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.linearGradient(listOf(preset.bgTop, preset.bgMid))),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(5.dp)
                                            .size(12.dp)
                                            .background(preset.defaultAccent, CircleShape)
                                            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                    )
                                }
                                Text(
                                    text = if (isPersian) preset.displayNameFa else preset.displayNameEn,
                                    color = palette.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    // Independent Accent Color Picker
                    Text(if (isPersian) "رنگ تاکیدی (Accent)" else "Accent Color", color = palette.textMuted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ACCENT_SWATCHES.forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(c, CircleShape)
                                    .border(
                                        width = if (palette.accent == c) 2.5.dp else 1.dp,
                                        color = if (palette.accent == c) palette.textPrimary else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape,
                                    )
                                    .clickable { LoyenPrefsStore.setAccent(c) },
                            )
                        }
                    }

                    // Independent Orbital Glow Color Picker
                    Text(if (isPersian) "رنگ کهکشان و هاله دکمه اتصال" else "Orb Galaxy & Halo Glow", color = palette.textMuted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GLOW_SWATCHES.forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(c, CircleShape)
                                    .border(
                                        width = if (palette.glow == c) 2.5.dp else 1.dp,
                                        color = if (palette.glow == c) palette.textPrimary else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape,
                                    )
                                    .clickable { LoyenPrefsStore.setGlow(c) },
                            )
                        }
                    }

                    // Glass Opacity & Blur Controls
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isPersian) "شفافیت شیشه" else "Glass Opacity", color = palette.textMuted, fontSize = 11.sp)
                            Text("${(prefs.glassAlpha * 100).toInt()}%", color = palette.textPrimary, fontSize = 11.sp)
                        }
                        Slider(
                            value = prefs.glassAlpha,
                            onValueChange = LoyenPrefsStore::setGlassAlpha,
                            valueRange = 0.03f..0.68f,
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
                        )
                    }

                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isPersian) "شدت تاری (Blur)" else "Blur Radius", color = palette.textMuted, fontSize = 11.sp)
                            Text("${prefs.glassBlurDp.toInt()} dp", color = palette.textPrimary, fontSize = 11.sp)
                        }
                        Slider(
                            value = prefs.glassBlurDp,
                            onValueChange = LoyenPrefsStore::setGlassBlur,
                            valueRange = 4f..36f,
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
                        )
                    }

                    // Language Switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(if (isPersian) "زبان برنامه" else "Language", color = palette.textPrimary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LoyenLiquidButton(onClick = { AppLocaleManager.setApplicationLanguage(Language.AUTO.code) }, backdrop = backdrop, height = 34.dp) {
                                Text(if (isPersian) "سیستم" else "Auto", color = palette.textPrimary, fontSize = 11.sp)
                            }
                            LoyenLiquidButton(onClick = { AppLocaleManager.setApplicationLanguage("fa") }, backdrop = backdrop, height = 34.dp) {
                                Text("فارسی", color = if (isPersian) palette.accent else palette.textPrimary, fontSize = 11.sp)
                            }
                            LoyenLiquidButton(onClick = { AppLocaleManager.setApplicationLanguage("en") }, backdrop = backdrop, height = 34.dp) {
                                Text("EN", color = if (!isPersian) palette.accent else palette.textPrimary, fontSize = 11.sp)
                            }
                        }
                    }

                    SettingsToggleRow(
                        label = if (isPersian) "انیمیشن کهکشانی و موجی" else "Galaxy & Liquid Motion",
                        checked = prefs.ambientMotion,
                        backdrop = backdrop,
                        onCheckedChange = LoyenPrefsStore::setAmbientMotion,
                    )
                }
            }
        }

        // Subscription import confirmation preference
        item {
            LoyenGlassCard(backdrop = backdrop, cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(LoyenIcons.Plans, if (isPersian) "اشتراک‌ها" else "Subscriptions")
                    Text(
                        text = if (isPersian) "تأییدیه پس از افزودن اشتراک" else "Post-import confirmation preview",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            LoyenImportConfirmMode.ALWAYS to (if (isPersian) "همیشه" else "Always"),
                            LoyenImportConfirmMode.ASK to (if (isPersian) "بپرس" else "Ask"),
                            LoyenImportConfirmMode.NEVER to (if (isPersian) "هرگز" else "Never"),
                        ).forEach { (mode, label) ->
                            val selected = prefs.importConfirmMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.accent.copy(alpha = 0.22f) else palette.textPrimary.copy(alpha = 0.06f))
                                    .clickable { LoyenPrefsStore.setImportConfirmMode(mode) }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(label, color = if (selected) palette.accent else palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Security & Privacy
        item {
            LoyenGlassCard(backdrop = backdrop, cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(LoyenIcons.Shield, if (isPersian) "امنیت و حریم خصوصی" else "Security & Privacy")
                    SettingsToggleRow(
                        label = if (isPersian) "قفل بیومتریک برنامه" else "Biometric App Lock",
                        checked = prefs.biometricLockEnabled,
                        backdrop = backdrop,
                        onCheckedChange = LoyenPrefsStore::setBiometricLock,
                    )
                    SettingsToggleRow(
                        label = if (isPersian) "مخفی کردن لینک اشتراک‌ها" else "Hide Subscription URLs",
                        checked = prefs.hideSubscriptionUrls,
                        backdrop = backdrop,
                        onCheckedChange = LoyenPrefsStore::setHideSubscriptionUrls,
                    )
                    SettingsToggleRow(
                        label = if (isPersian) "جلوگیری از اسکرین‌شات (FLAG_SECURE)" else "Block Screenshots (FLAG_SECURE)",
                        checked = prefs.screenshotProtection,
                        backdrop = backdrop,
                        onCheckedChange = {
                            LoyenPrefsStore.setScreenshotProtection(it)
                            onToggleScreenshotProtection(it)
                        },
                    )
                    LoyenLiquidButton(
                        onClick = { showClearConfirm = true },
                        backdrop = backdrop,
                        tint = palette.danger.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(LoyenIcons.Trash, contentDescription = null, tint = palette.danger, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isPersian) "پاکسازی اطلاعات محلی اشتراک‌ها" else "Clear Local Subscription Data",
                            color = palette.danger,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Notification categories
        item {
            LoyenGlassCard(backdrop = backdrop, cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(LoyenIcons.Bell, if (isPersian) "اعلان‌ها" else "Notifications")
                    SettingsToggleRow(
                        label = if (isPersian) "اعلان برقراری اتصال" else "Connection Established",
                        checked = prefs.notifyConnected,
                        backdrop = backdrop,
                        onCheckedChange = { LoyenPrefsStore.setNotificationPref(connected = it) },
                    )
                    SettingsToggleRow(
                        label = if (isPersian) "اعلان قطع اتصال" else "Connection Lost",
                        checked = prefs.notifyDisconnected,
                        backdrop = backdrop,
                        onCheckedChange = { LoyenPrefsStore.setNotificationPref(disconnected = it) },
                    )
                    SettingsToggleRow(
                        label = if (isPersian) "هشدار نزدیکی انقضا" else "Expiry Warning",
                        checked = prefs.notifyExpiryWarning,
                        backdrop = backdrop,
                        onCheckedChange = { LoyenPrefsStore.setNotificationPref(expiry = it) },
                    )
                    SettingsToggleRow(
                        label = if (isPersian) "هشدار کاهش حجم" else "Low Traffic Warning",
                        checked = prefs.notifyLowTraffic,
                        backdrop = backdrop,
                        onCheckedChange = { LoyenPrefsStore.setNotificationPref(lowTraffic = it) },
                    )
                }
            }
        }

        // Advanced Mode Gate (beginners never overwhelmed!)
        item {
            LoyenGlassCard(backdrop = backdrop, cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(LoyenIcons.Sliders, if (isPersian) "تنظیمات پیشرفته" else "Advanced")
                    SettingsToggleRow(
                        label = if (isPersian) "نمایش ابزارهای فنی Xray و مسیریابی" else "Show Xray & Routing Tools",
                        checked = prefs.advancedModeEnabled,
                        backdrop = backdrop,
                        onCheckedChange = LoyenPrefsStore::setAdvancedMode,
                    )
                    if (prefs.advancedModeEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AdvancedNavRow(if (isPersian) "تنظیمات هسته Xray / DNS / شبکه" else "Core Xray / DNS / Network") { onNavigateLegacy(MainDestination.Settings) }
                            AdvancedNavRow(if (isPersian) "قوانین مسیریابی (Routing)" else "Routing Rules") { onNavigateLegacy(MainDestination.Routing) }
                            AdvancedNavRow(if (isPersian) "پروکسی انتخابی برنامه‌ها (Per-App)" else "Per-App Proxy") { onNavigateLegacy(MainDestination.PerAppProxy) }
                            AdvancedNavRow(if (isPersian) "فایل‌های GeoIP / GeoSite" else "GeoIP / GeoSite Assets") { onNavigateLegacy(MainDestination.UserAssets) }
                            AdvancedNavRow(if (isPersian) "پشتیبان‌گیری و بازیابی" else "Backup & Restore") { onNavigateLegacy(MainDestination.BackupRestore) }
                            AdvancedNavRow(if (isPersian) "گزارش تشخیصی (Logcat)" else "Diagnostic Logs") { onNavigateLegacy(MainDestination.Logcat) }
                        }
                    }
                }
            }
        }

        // Support (@loyen_shop_bot)
        item {
            LoyenGlassCard(
                backdrop = backdrop,
                cornerRadius = 24.dp,
                onClick = { LoyenDataHelpers.openTelegramSupport(context, isPersian) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(palette.accent.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(LoyenIcons.Send, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(if (isPersian) "پشتیبانی تلگرام LOYEN" else "LOYEN Telegram Support", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(LOYEN_SUPPORT_HANDLE, color = palette.textMuted, fontSize = 12.sp)
                        }
                    }
                    Text(if (isPersian) "باز کردن" else "Open", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // About & GPL-3.0 Open Source Licenses
        item {
            LoyenGlassCard(
                backdrop = backdrop,
                cornerRadius = 24.dp,
                onClick = { showLicensesDialog = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(LoyenIcons.Info, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(20.dp))
                        Column {
                            Text("LOYEN VPN v${BuildConfig.VERSION_NAME}", color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (isPersian) "لایسنس‌های متن‌باز (GPL-3.0)" else "Open-source licenses (GPL-3.0)",
                                color = palette.textMuted,
                                fontSize = 11.sp,
                            )
                        }
                    }
                    Icon(LoyenIcons.ChevronEnd, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(if (isPersian) "پاکسازی همه اطلاعات؟" else "Clear all local data?") },
            text = {
                Text(
                    if (isPersian) "همه اشتراک‌ها و سرورهای ذخیره‌شده در این دستگاه حذف می‌شوند."
                    else "All locally saved subscriptions and servers will be deleted."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    onClearAllLocalData()
                }) { Text(if (isPersian) "پاکسازی" else "Clear", color = Color(0xFFFF6B81)) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text(if (isPersian) "انصراف" else "Cancel") }
            },
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            title = { Text(if (isPersian) "منابع متن‌باز و مجوزها" else "Open-Source Licenses") },
            text = {
                Text(
                    "LOYEN VPN is a modified derivative of v2rayNG (https://github.com/2dust/v2rayNG) licensed under GNU GPL v3.0.\n\n" +
                        "• Xray-core / AndroidLibXrayLite — MPL-2.0 / GPL-3.0\n" +
                        "• hev-socks5-tunnel — MIT\n" +
                        "• Kyant0/AndroidLiquidGlass (Backdrop) — Apache-2.0\n" +
                        "• Vazirmatn Font — SIL OFL 1.1\n" +
                        "• Jetpack Compose, CameraX, ZXing, OkHttp, Media3 — Apache-2.0",
                    fontSize = 12.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text(if (isPersian) "بستن" else "Close")
                }
            },
        )
    }
}

@Composable
private fun SectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    val palette = LocalLoyenPalette.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
        Text(title, color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    backdrop: Backdrop,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalLoyenPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = palette.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f).padding(end = 10.dp))
        LoyenLiquidToggle(checked = checked, onCheckedChange = onCheckedChange, backdrop = backdrop)
    }
}

@Composable
private fun AdvancedNavRow(label: String, onClick: () -> Unit) {
    val palette = LocalLoyenPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.textPrimary.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Icon(LoyenIcons.ChevronEnd, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(15.dp))
    }
}
