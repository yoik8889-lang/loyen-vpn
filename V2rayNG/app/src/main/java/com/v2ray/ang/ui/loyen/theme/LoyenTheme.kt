package com.v2ray.ang.ui.loyen.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.v2ray.ang.R
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * LOYEN VPN Design Token System.
 * All tokens are independent from Material 3 defaults so users can recolor accent,
 * orb glow, glass tint, opacity, and blur radius without restarting the app.
 */
enum class LoyenThemePreset(
    val key: String,
    val displayNameEn: String,
    val displayNameFa: String,
    val isLight: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgDeep: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val defaultAccent: Color,
    val defaultGlow: Color,
    val glassTint: Color,
    val defaultGlassAlpha: Float,
    val dockBase: Color,
    val dockAlpha: Float,
) {
    OBSIDIAN_TITANIUM(
        key = "obsidian",
        displayNameEn = "Obsidian Titanium",
        displayNameFa = "تیتانیوم ابسیدین",
        isLight = false,
        bgTop = Color(0xFF12161E),
        bgMid = Color(0xFF080A0D),
        bgDeep = Color(0xFF030406),
        textPrimary = Color(0xFFF5F7FA),
        textMuted = Color(0x94EBF0F8),
        defaultAccent = Color(0xFFE4ECF5),
        defaultGlow = Color(0xFF8DF0C8),
        glassTint = Color(0xFFFFFFFF),
        defaultGlassAlpha = 0.08f,
        dockBase = Color(0xFF0E1116),
        dockAlpha = 0.56f,
    ),
    ARCTIC_GLASS(
        key = "arctic",
        displayNameEn = "Arctic Glass",
        displayNameFa = "شیشه روشن (iOS 27)",
        isLight = true,
        bgTop = Color(0xFFFFFFFF),
        bgMid = Color(0xFFEFF3F8),
        bgDeep = Color(0xFFDDE5EF),
        textPrimary = Color(0xFF0C1118),
        textMuted = Color(0x940C1118),
        defaultAccent = Color(0xFF0A84FF),
        defaultGlow = Color(0xFF38BDF8),
        glassTint = Color(0xFFFFFFFF),
        defaultGlassAlpha = 0.58f,
        dockBase = Color(0xFFFFFFFF),
        dockAlpha = 0.62f,
    ),
    MIDNIGHT_SAPPHIRE(
        key = "sapphire",
        displayNameEn = "Midnight Sapphire",
        displayNameFa = "یاقوت شبانه",
        isLight = false,
        bgTop = Color(0xFF0F1F3E),
        bgMid = Color(0xFF060C1A),
        bgDeep = Color(0xFF03060E),
        textPrimary = Color(0xFFF2F7FF),
        textMuted = Color(0x94DCEBFF),
        defaultAccent = Color(0xFF5EC8FF),
        defaultGlow = Color(0xFF75A8FF),
        glassTint = Color(0xFFBEDCFF),
        defaultGlassAlpha = 0.08f,
        dockBase = Color(0xFF080F20),
        dockAlpha = 0.58f,
    ),
    CHAMPAGNE_NOIR(
        key = "champagne",
        displayNameEn = "Champagne Noir",
        displayNameFa = "کربن و طلایی",
        isLight = false,
        bgTop = Color(0xFF1B1710),
        bgMid = Color(0xFF0B0A08),
        bgDeep = Color(0xFF050403),
        textPrimary = Color(0xFFFAF6EE),
        textMuted = Color(0x94F5EBD7),
        defaultAccent = Color(0xFFD4AF37),
        defaultGlow = Color(0xFFF2CF6B),
        glassTint = Color(0xFFFFF4DA),
        defaultGlassAlpha = 0.075f,
        dockBase = Color(0xFF120F0B),
        dockAlpha = 0.60f,
    ),
    NEBULA_VIOLET(
        key = "nebula",
        displayNameEn = "Nebula Violet",
        displayNameFa = "بنفش سحابی",
        isLight = false,
        bgTop = Color(0xFF1D1438),
        bgMid = Color(0xFF0B0815),
        bgDeep = Color(0xFF05030B),
        textPrimary = Color(0xFFF7F3FF),
        textMuted = Color(0x94E8E0FF),
        defaultAccent = Color(0xFFB392FF),
        defaultGlow = Color(0xFFF472B6),
        glassTint = Color(0xFFE1D2FF),
        defaultGlassAlpha = 0.08f,
        dockBase = Color(0xFF0F0B1A),
        dockAlpha = 0.58f,
    ),
    CYBER_FOREST(
        key = "forest",
        displayNameEn = "Cyber Forest",
        displayNameFa = "جنگل سایبری (کلاسیک)",
        isLight = false,
        bgTop = Color(0xFF0F2A20),
        bgMid = Color(0xFF091913),
        bgDeep = Color(0xFF040B08),
        textPrimary = Color(0xFFFFFFFF),
        textMuted = Color(0x99E6F5EE),
        defaultAccent = Color(0xFF3BF58D),
        defaultGlow = Color(0xFF3BF58D),
        glassTint = Color(0xFFEBFFF5),
        defaultGlassAlpha = 0.07f,
        dockBase = Color(0xFF091913),
        dockAlpha = 0.60f,
    ),
    SYSTEM(
        key = "system",
        displayNameEn = "System Default",
        displayNameFa = "هماهنگ با سیستم",
        isLight = false,
        bgTop = Color(0xFF12161E),
        bgMid = Color(0xFF080A0D),
        bgDeep = Color(0xFF030406),
        textPrimary = Color(0xFFF5F7FA),
        textMuted = Color(0x94EBF0F8),
        defaultAccent = Color(0xFFE4ECF5),
        defaultGlow = Color(0xFF8DF0C8),
        glassTint = Color(0xFFFFFFFF),
        defaultGlassAlpha = 0.08f,
        dockBase = Color(0xFF0E1116),
        dockAlpha = 0.56f,
    );

    companion object {
        fun fromKey(key: String?): LoyenThemePreset =
            entries.firstOrNull { it.key == key } ?: OBSIDIAN_TITANIUM
    }
}

@Immutable
data class LoyenPalette(
    val preset: LoyenThemePreset,
    val isLight: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgDeep: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val glow: Color,
    val gold: Color = Color(0xFFD4AF37),
    val danger: Color = Color(0xFFFF6B81),
    val warning: Color = Color(0xFFF5B942),
    val success: Color = Color(0xFF3BF58D),
    val glassTint: Color,
    val glassAlpha: Float,
    val glassBlurDp: Float,
    val rimTop: Color,
    val rimBottom: Color,
    val dockBase: Color,
    val dockAlpha: Float,
    val ambientMotion: Boolean,
)

enum class LoyenImportConfirmMode(val key: String) {
    ALWAYS("always"),
    NEVER("never"),
    ASK("ask");

    companion object {
        fun fromKey(key: String?): LoyenImportConfirmMode =
            entries.firstOrNull { it.key == key } ?: ASK
    }
}

enum class LoyenServerLayout(val key: String) {
    HYBRID("hybrid"),
    COMPACT("compact"),
    CARDS("cards");

    companion object {
        fun fromKey(key: String?): LoyenServerLayout =
            entries.firstOrNull { it.key == key } ?: HYBRID
    }
}

data class LoyenPreferences(
    val preset: LoyenThemePreset = LoyenThemePreset.OBSIDIAN_TITANIUM,
    val customAccentArgb: Int? = null,
    val customGlowArgb: Int? = null,
    val glassAlpha: Float = 0.08f,
    val glassBlurDp: Float = 20f,
    val ambientMotion: Boolean = true,
    val splashSoundEnabled: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val hideSubscriptionUrls: Boolean = true,
    val screenshotProtection: Boolean = false,
    val advancedModeEnabled: Boolean = false,
    val serverLayout: LoyenServerLayout = LoyenServerLayout.HYBRID,
    val importConfirmMode: LoyenImportConfirmMode = LoyenImportConfirmMode.ASK,
    val favoriteServerGuids: Set<String> = emptySet(),
    val recentServerGuids: List<String> = emptyList(),
    val notifyConnected: Boolean = true,
    val notifyDisconnected: Boolean = true,
    val notifyExpiryWarning: Boolean = true,
    val notifyLowTraffic: Boolean = true,
    val notifyServerUnavailable: Boolean = true,
)

object LoyenPrefsStore {
    private const val K_THEME = "loyen_theme_preset"
    private const val K_ACCENT = "loyen_custom_accent"
    private const val K_GLOW = "loyen_custom_glow"
    private const val K_GLASS_ALPHA = "loyen_glass_alpha"
    private const val K_GLASS_BLUR = "loyen_glass_blur_dp"
    private const val K_AMBIENT = "loyen_ambient_motion"
    private const val K_SPLASH_SOUND = "loyen_splash_sound"
    private const val K_BIOMETRIC = "loyen_biometric_lock"
    private const val K_HIDE_URLS = "loyen_hide_sub_urls"
    private const val K_FLAG_SECURE = "loyen_screenshot_block"
    private const val K_ADVANCED = "loyen_advanced_mode"
    private const val K_SERVER_LAYOUT = "loyen_server_layout"
    private const val K_IMPORT_CONFIRM = "loyen_import_confirm_mode"
    private const val K_FAVS = "loyen_favorite_guids"
    private const val K_RECENT = "loyen_recent_guids"
    private const val K_N_CONN = "loyen_notify_connected"
    private const val K_N_DISC = "loyen_notify_disconnected"
    private const val K_N_EXP = "loyen_notify_expiry"
    private const val K_N_TRAF = "loyen_notify_traffic"
    private const val K_N_FAIL = "loyen_notify_server_fail"

    private val _state = MutableStateFlow(load())
    val state: StateFlow<LoyenPreferences> = _state.asStateFlow()

    private fun load(): LoyenPreferences {
        val preset = LoyenThemePreset.fromKey(MmkvManager.decodeSettingsString(K_THEME))
        val accentStr = MmkvManager.decodeSettingsString(K_ACCENT)
        val glowStr = MmkvManager.decodeSettingsString(K_GLOW)
        val alpha = MmkvManager.decodeSettingsString(K_GLASS_ALPHA)?.toFloatOrNull()
            ?: preset.defaultGlassAlpha
        val blur = MmkvManager.decodeSettingsString(K_GLASS_BLUR)?.toFloatOrNull() ?: 20f
        val favs = MmkvManager.decodeSettingsString(K_FAVS)
            ?.split(',')?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
        val recent = MmkvManager.decodeSettingsString(K_RECENT)
            ?.split(',')?.filter { it.isNotBlank() } ?: emptyList()

        return LoyenPreferences(
            preset = preset,
            customAccentArgb = accentStr?.toIntOrNull(),
            customGlowArgb = glowStr?.toIntOrNull(),
            glassAlpha = alpha.coerceIn(0.03f, 0.72f),
            glassBlurDp = blur.coerceIn(4f, 36f),
            ambientMotion = MmkvManager.decodeSettingsBool(K_AMBIENT, true),
            splashSoundEnabled = MmkvManager.decodeSettingsBool(K_SPLASH_SOUND, false),
            biometricLockEnabled = MmkvManager.decodeSettingsBool(K_BIOMETRIC, false),
            hideSubscriptionUrls = MmkvManager.decodeSettingsBool(K_HIDE_URLS, true),
            screenshotProtection = MmkvManager.decodeSettingsBool(K_FLAG_SECURE, false),
            advancedModeEnabled = MmkvManager.decodeSettingsBool(K_ADVANCED, false),
            serverLayout = LoyenServerLayout.fromKey(MmkvManager.decodeSettingsString(K_SERVER_LAYOUT)),
            importConfirmMode = LoyenImportConfirmMode.fromKey(MmkvManager.decodeSettingsString(K_IMPORT_CONFIRM)),
            favoriteServerGuids = favs,
            recentServerGuids = recent,
            notifyConnected = MmkvManager.decodeSettingsBool(K_N_CONN, true),
            notifyDisconnected = MmkvManager.decodeSettingsBool(K_N_DISC, true),
            notifyExpiryWarning = MmkvManager.decodeSettingsBool(K_N_EXP, true),
            notifyLowTraffic = MmkvManager.decodeSettingsBool(K_N_TRAF, true),
            notifyServerUnavailable = MmkvManager.decodeSettingsBool(K_N_FAIL, true),
        )
    }

    fun selectPreset(preset: LoyenThemePreset, resetCustomColors: Boolean = true) {
        MmkvManager.encodeSettings(K_THEME, preset.key)
        if (resetCustomColors) {
            MmkvManager.encodeSettings(K_ACCENT, "")
            MmkvManager.encodeSettings(K_GLOW, "")
            MmkvManager.encodeSettings(K_GLASS_ALPHA, preset.defaultGlassAlpha.toString())
        }
        _state.value = _state.value.copy(
            preset = preset,
            customAccentArgb = if (resetCustomColors) null else _state.value.customAccentArgb,
            customGlowArgb = if (resetCustomColors) null else _state.value.customGlowArgb,
            glassAlpha = if (resetCustomColors) preset.defaultGlassAlpha else _state.value.glassAlpha,
        )
    }

    fun setAccent(color: Color) {
        val argb = color.toArgb()
        MmkvManager.encodeSettings(K_ACCENT, argb.toString())
        _state.value = _state.value.copy(customAccentArgb = argb)
    }

    fun setGlow(color: Color) {
        val argb = color.toArgb()
        MmkvManager.encodeSettings(K_GLOW, argb.toString())
        _state.value = _state.value.copy(customGlowArgb = argb)
    }

    fun setGlassAlpha(alpha: Float) {
        val v = alpha.coerceIn(0.03f, 0.72f)
        MmkvManager.encodeSettings(K_GLASS_ALPHA, v.toString())
        _state.value = _state.value.copy(glassAlpha = v)
    }

    fun setGlassBlur(blurDp: Float) {
        val v = blurDp.coerceIn(4f, 36f)
        MmkvManager.encodeSettings(K_GLASS_BLUR, v.toString())
        _state.value = _state.value.copy(glassBlurDp = v)
    }

    fun setAmbientMotion(enabled: Boolean) {
        MmkvManager.encodeSettings(K_AMBIENT, enabled)
        _state.value = _state.value.copy(ambientMotion = enabled)
    }

    fun setSplashSound(enabled: Boolean) {
        MmkvManager.encodeSettings(K_SPLASH_SOUND, enabled)
        _state.value = _state.value.copy(splashSoundEnabled = enabled)
    }

    fun setBiometricLock(enabled: Boolean) {
        MmkvManager.encodeSettings(K_BIOMETRIC, enabled)
        _state.value = _state.value.copy(biometricLockEnabled = enabled)
    }

    fun setHideSubscriptionUrls(enabled: Boolean) {
        MmkvManager.encodeSettings(K_HIDE_URLS, enabled)
        _state.value = _state.value.copy(hideSubscriptionUrls = enabled)
    }

    fun setScreenshotProtection(enabled: Boolean) {
        MmkvManager.encodeSettings(K_FLAG_SECURE, enabled)
        _state.value = _state.value.copy(screenshotProtection = enabled)
    }

    fun setAdvancedMode(enabled: Boolean) {
        MmkvManager.encodeSettings(K_ADVANCED, enabled)
        _state.value = _state.value.copy(advancedModeEnabled = enabled)
    }

    fun setServerLayout(layout: LoyenServerLayout) {
        MmkvManager.encodeSettings(K_SERVER_LAYOUT, layout.key)
        _state.value = _state.value.copy(serverLayout = layout)
    }

    fun setImportConfirmMode(mode: LoyenImportConfirmMode) {
        MmkvManager.encodeSettings(K_IMPORT_CONFIRM, mode.key)
        _state.value = _state.value.copy(importConfirmMode = mode)
    }

    fun toggleFavorite(guid: String) {
        val next = _state.value.favoriteServerGuids.toMutableSet()
        if (!next.add(guid)) next.remove(guid)
        MmkvManager.encodeSettings(K_FAVS, next.joinToString(","))
        _state.value = _state.value.copy(favoriteServerGuids = next)
    }

    fun recordRecent(guid: String) {
        if (guid.isBlank()) return
        val next = (listOf(guid) + _state.value.recentServerGuids.filter { it != guid }).take(8)
        MmkvManager.encodeSettings(K_RECENT, next.joinToString(","))
        _state.value = _state.value.copy(recentServerGuids = next)
    }

    fun setNotificationPref(
        connected: Boolean = _state.value.notifyConnected,
        disconnected: Boolean = _state.value.notifyDisconnected,
        expiry: Boolean = _state.value.notifyExpiryWarning,
        lowTraffic: Boolean = _state.value.notifyLowTraffic,
        serverUnavailable: Boolean = _state.value.notifyServerUnavailable,
    ) {
        MmkvManager.encodeSettings(K_N_CONN, connected)
        MmkvManager.encodeSettings(K_N_DISC, disconnected)
        MmkvManager.encodeSettings(K_N_EXP, expiry)
        MmkvManager.encodeSettings(K_N_TRAF, lowTraffic)
        MmkvManager.encodeSettings(K_N_FAIL, serverUnavailable)
        _state.value = _state.value.copy(
            notifyConnected = connected,
            notifyDisconnected = disconnected,
            notifyExpiryWarning = expiry,
            notifyLowTraffic = lowTraffic,
            notifyServerUnavailable = serverUnavailable,
        )
    }
}

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private fun buildTypography(fontFamily: FontFamily): Typography = Typography(
    displaySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Light, fontSize = 28.sp, lineHeight = 34.sp, fontFeatureSettings = "tnum"),
    headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp),
)

val LocalLoyenPalette = compositionLocalOf {
    resolveLoyenPalette(LoyenPreferences(), systemDark = true)
}

fun resolveLoyenPalette(prefs: LoyenPreferences, systemDark: Boolean): LoyenPalette {
    val effective = if (prefs.preset == LoyenThemePreset.SYSTEM) {
        if (systemDark) LoyenThemePreset.OBSIDIAN_TITANIUM else LoyenThemePreset.ARCTIC_GLASS
    } else {
        prefs.preset
    }
    val accent = prefs.customAccentArgb?.let { Color(it) } ?: effective.defaultAccent
    val glow = prefs.customGlowArgb?.let { Color(it) } ?: effective.defaultGlow
    val lum = 0.299f * accent.red + 0.587f * accent.green + 0.114f * accent.blue
    val onAccent = if (lum > 0.58f) Color(0xFF0A0F16) else Color(0xFFFFFFFF)
    return LoyenPalette(
        preset = effective,
        isLight = effective.isLight,
        bgTop = effective.bgTop,
        bgMid = effective.bgMid,
        bgDeep = effective.bgDeep,
        textPrimary = effective.textPrimary,
        textMuted = effective.textMuted,
        accent = accent,
        onAccent = onAccent,
        glow = glow,
        glassTint = effective.glassTint,
        glassAlpha = prefs.glassAlpha,
        glassBlurDp = prefs.glassBlurDp,
        rimTop = if (effective.isLight) Color.White.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.44f),
        rimBottom = if (effective.isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.16f),
        dockBase = effective.dockBase,
        dockAlpha = effective.dockAlpha,
        ambientMotion = prefs.ambientMotion,
    )
}

@Composable
fun LoyenTheme(
    previewPrefs: LoyenPreferences? = null,
    content: @Composable () -> Unit,
) {
    val storedPrefs by LoyenPrefsStore.state.collectAsState()
    val prefs = previewPrefs ?: storedPrefs
    val systemDark = isSystemInDarkTheme()
    val palette = resolveLoyenPalette(prefs, systemDark)

    val locales = LocalConfiguration.current.locales
    val isPersian = !locales.isEmpty && (locales[0].language == "fa" || locales[0].language == "ar" || locales[0].language == "ps")
    val fontFamily = if (isPersian) VazirmatnFontFamily else FontFamily.SansSerif

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = palette.isLight
            controller.isAppearanceLightNavigationBars = palette.isLight
        }
    }

    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.bgMid,
            onBackground = palette.textPrimary,
            surface = Color.White,
            onSurface = palette.textPrimary,
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.bgMid,
            onBackground = palette.textPrimary,
            surface = palette.bgTop,
            onSurface = palette.textPrimary,
        )
    }

    CompositionLocalProvider(LocalLoyenPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(fontFamily),
            content = content,
        )
    }
}
