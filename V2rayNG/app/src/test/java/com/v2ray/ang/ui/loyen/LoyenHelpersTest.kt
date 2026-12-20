package com.v2ray.ang.ui.loyen

import com.v2ray.ang.ui.loyen.screens.LoyenDataHelpers
import com.v2ray.ang.ui.loyen.security.LoyenSecurityManager
import com.v2ray.ang.ui.loyen.theme.LoyenImportConfirmMode
import com.v2ray.ang.ui.loyen.theme.LoyenThemePreset
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LoyenHelpersTest {

    @Test
    fun detectCountryCodeRecognizesMajorLocationsAndPersianNames() {
        assertEquals("DE", LoyenDataHelpers.detectCountryCode("Germany • Frankfurt 01"))
        assertEquals("DE", LoyenDataHelpers.detectCountryCode("آلمان ویژه"))
        assertEquals("NL", LoyenDataHelpers.detectCountryCode("Amsterdam Vision"))
        assertEquals("TR", LoyenDataHelpers.detectCountryCode("TR-Istanbul-LowPing"))
        assertEquals("US", LoyenDataHelpers.detectCountryCode("New York Stream"))
        assertEquals("GL", LoyenDataHelpers.detectCountryCode("Custom Node 99"))
    }

    @Test
    fun formatBytesAndSpeedScaleProperly() {
        assertEquals("0 B", LoyenDataHelpers.formatBytes(0L))
        assertEquals("512 KB", LoyenDataHelpers.formatBytes(512L * 1024L))
        assertEquals("1.5 MB", LoyenDataHelpers.formatBytes((1.5 * 1024 * 1024).toLong()))
        assertEquals("2.00 GB", LoyenDataHelpers.formatBytes(2L * 1024L * 1024L * 1024L))
        assertEquals("0.0 KB/s", LoyenDataHelpers.formatSpeed(0L))
        assertEquals("12.0 KB/s", LoyenDataHelpers.formatSpeed(12L * 1024L))
    }

    @Test
    fun formatDurationFormatsClockCorrectly() {
        assertEquals("00:00:00", LoyenDataHelpers.formatDuration(0L))
        assertEquals("01:02:05", LoyenDataHelpers.formatDuration(3725L))
    }

    @Test
    fun remainingDaysHandlesUnlimitedAndFuture() {
        assertNull(LoyenDataHelpers.remainingDays(0L))
        val future = (System.currentTimeMillis() / 1000L) + (5L * 86_400L)
        val days = LoyenDataHelpers.remainingDays(future)
        assertNotNull(days)
        assertTrue(days!! in 5L..6L)
    }

    @Test
    fun maskUrlRedactsSensitivePathsAndTokens() {
        val masked = LoyenSecurityManager.maskUrl("https://panel.example.com/sub/secretToken123?flag=1")
        assertTrue(masked.startsWith("https://panel.example.com/"))
        assertFalse(masked.contains("secretToken123"))
        assertFalse(masked.contains("flag=1"))
    }

    @Test
    fun themeAndImportModeFallbacksAreSafe() {
        assertEquals(LoyenThemePreset.OBSIDIAN_TITANIUM, LoyenThemePreset.fromKey("unknown"))
        assertEquals(LoyenThemePreset.ARCTIC_GLASS, LoyenThemePreset.fromKey("arctic"))
        assertEquals(LoyenImportConfirmMode.ASK, LoyenImportConfirmMode.fromKey("bad"))
        assertEquals(LoyenImportConfirmMode.NEVER, LoyenImportConfirmMode.fromKey("never"))
    }
}
