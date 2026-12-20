package com.v2ray.ang.ui.loyen.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.v2ray.ang.R
import com.v2ray.ang.dto.entities.SubscriptionCache
import com.v2ray.ang.ui.loyen.components.LoyenConnectionOrb
import com.v2ray.ang.ui.loyen.components.LoyenConnectionState
import com.v2ray.ang.ui.loyen.components.LoyenGlassCard
import com.v2ray.ang.ui.loyen.components.LoyenIcons
import com.v2ray.ang.ui.loyen.components.LoyenLiquidButton
import com.v2ray.ang.ui.loyen.theme.LocalLoyenPalette

@Composable
fun LoyenHomeScreen(
    backdrop: Backdrop,
    isPersian: Boolean,
    connectionState: LoyenConnectionState,
    durationSeconds: Long,
    downloadBytesPerSec: Long,
    uploadBytesPerSec: Long,
    publicIpText: String,
    selectedServer: LoyenServerRow?,
    activeSubscription: SubscriptionCache?,
    onToggleConnection: () -> Unit,
    onQuickBestServer: () -> Unit,
    onOpenServers: () -> Unit,
    onImportSubUrl: () -> Unit,
    onScanQrCamera: () -> Unit,
    onImportQrGallery: () -> Unit,
    onImportSingleConfig: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    var showImportMenu by remember { mutableStateOf(false) }

    val statusLabel = when (connectionState) {
        LoyenConnectionState.DISCONNECTED -> if (isPersian) "آماده اتصال" else "READY TO CONNECT"
        LoyenConnectionState.CONNECTING -> if (isPersian) "در حال برقراری مدار..." else "ESTABLISHING ORBIT..."
        LoyenConnectionState.CONNECTED -> if (isPersian) "متصل • مدار پایدار" else "CONNECTED • STABLE"
        LoyenConnectionState.DISCONNECTING -> if (isPersian) "در حال قطع اتصال..." else "DISCONNECTING..."
    }
    val statusDotColor = when (connectionState) {
        LoyenConnectionState.CONNECTED -> palette.glow
        LoyenConnectionState.CONNECTING -> palette.gold
        LoyenConnectionState.DISCONNECTING -> palette.warning
        LoyenConnectionState.DISCONNECTED -> palette.textMuted.copy(alpha = 0.55f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LoyenGlassCard(
                        backdrop = backdrop,
                        cornerRadius = 14.dp,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.loyen_logo_crystal),
                            contentDescription = "LOYEN VPN",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "LOYEN VPN",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(statusDotColor, CircleShape)
                            )
                            Text(
                                text = when (connectionState) {
                                    LoyenConnectionState.CONNECTED -> if (isPersian) "متصل" else "Connected"
                                    LoyenConnectionState.CONNECTING -> if (isPersian) "در حال اتصال" else "Connecting"
                                    LoyenConnectionState.DISCONNECTING -> if (isPersian) "در حال قطع" else "Disconnecting"
                                    LoyenConnectionState.DISCONNECTED -> if (isPersian) "قطع" else "Disconnected"
                                },
                                color = palette.textMuted,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LoyenLiquidButton(
                        onClick = onQuickBestServer,
                        backdrop = backdrop,
                        height = 40.dp,
                    ) {
                        Icon(LoyenIcons.Bolt, contentDescription = null, tint = palette.accent, modifier = Modifier.size(15.dp))
                        Text(
                            text = if (isPersian) "بهترین" else "Best",
                            color = palette.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    LoyenLiquidButton(
                        onClick = { showImportMenu = !showImportMenu },
                        backdrop = backdrop,
                        height = 42.dp,
                        horizontalPadding = 0.dp,
                        shape = CircleShape,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Icon(
                            imageVector = if (showImportMenu) LoyenIcons.Close else LoyenIcons.Plus,
                            contentDescription = if (isPersian) "افزودن" else "Add",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Signature Central Laser-Etched Glass Orb
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = statusLabel,
                    color = if (connectionState == LoyenConnectionState.CONNECTED) palette.glow else palette.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                )
                Spacer(Modifier.height(4.dp))
                LoyenConnectionOrb(
                    state = connectionState,
                    backdrop = backdrop,
                    contentDescriptionText = statusLabel,
                    onToggle = onToggleConnection,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = LoyenDataHelpers.formatDuration(durationSeconds),
                    color = palette.textPrimary,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp,
                )
                Spacer(Modifier.height(10.dp))
                LoyenGlassCard(
                    backdrop = backdrop,
                    cornerRadius = 99.dp,
                    onClick = onOpenServers,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(palette.accent.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = selectedServer?.countryCode ?: "--",
                                color = palette.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = selectedServer?.name ?: if (isPersian) "سروری انتخاب نشده" else "No server selected",
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        val ping = selectedServer?.pingMs ?: 0L
                        if (ping > 0L) {
                            Text(
                                text = "$ping ms",
                                color = when {
                                    ping < 120 -> palette.glow
                                    ping < 280 -> palette.gold
                                    else -> palette.danger
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Calm Floating Telemetry & Subscription Glass Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricGlassCard(
                        backdrop = backdrop,
                        title = if (isPersian) "دانلود" else "Download",
                        value = LoyenDataHelpers.formatSpeed(downloadBytesPerSec),
                        icon = LoyenIcons.ArrowDown,
                        iconTint = palette.accent,
                        modifier = Modifier.weight(1f),
                    )
                    MetricGlassCard(
                        backdrop = backdrop,
                        title = if (isPersian) "آپلود" else "Upload",
                        value = LoyenDataHelpers.formatSpeed(uploadBytesPerSec),
                        icon = LoyenIcons.ArrowUp,
                        iconTint = palette.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    InfoSmallGlassCard(
                        backdrop = backdrop,
                        title = if (isPersian) "IP عمومی" else "Public IP",
                        value = publicIpText,
                        modifier = Modifier.weight(1f),
                    )
                    val pingText = selectedServer?.pingMs?.takeIf { it > 0L }?.let { "$it ms" } ?: "—"
                    InfoSmallGlassCard(
                        backdrop = backdrop,
                        title = if (isPersian) "پینگ واقعی" else "Real Ping",
                        value = pingText,
                        valueColor = if (pingText == "—") palette.textMuted else palette.glow,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Subscription quota summary
                val usage = activeSubscription?.subscription?.usageInfo
                if (activeSubscription != null) {
                    val total = usage?.total ?: 0L
                    val used = usage?.used ?: 0L
                    val remaining = (total - used).coerceAtLeast(0L)
                    val progress = if (total > 0L) (used.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                    val daysLeft = LoyenDataHelpers.remainingDays(usage?.expire ?: 0L)
                    LoyenGlassCard(
                        backdrop = backdrop,
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                Brush.linearGradient(listOf(Color(0xFFF6DF8C), palette.gold)),
                                                RoundedCornerShape(99.dp),
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text("VIP", color = Color(0xFF1D1604), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = usage?.title ?: activeSubscription.subscription.remarks.ifBlank { "Subscription" },
                                        color = palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = daysLeft?.let { if (isPersian) "$it روز باقی" else "$it days left" }
                                        ?: if (isPersian) "نامحدود" else "No expiry",
                                    color = palette.textMuted,
                                    fontSize = 11.sp,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(palette.textPrimary.copy(alpha = 0.10f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = if (total > 0L) (1f - progress).coerceIn(0.04f, 1f) else 1f)
                                        .height(6.dp)
                                        .background(
                                            Brush.horizontalGradient(listOf(palette.accent, palette.glow)),
                                            CircleShape,
                                        ),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (total > 0L) {
                                        if (isPersian) "باقی‌مانده: ${LoyenDataHelpers.formatBytes(remaining)}" else "Left: ${LoyenDataHelpers.formatBytes(remaining)}"
                                    } else {
                                        if (isPersian) "مصرف: ${LoyenDataHelpers.formatBytes(used)}" else "Used: ${LoyenDataHelpers.formatBytes(used)}"
                                    },
                                    color = palette.textMuted,
                                    fontSize = 11.sp,
                                )
                                Text(
                                    text = if (isPersian) "انقضا: ${LoyenDataHelpers.formatExpiryDate(usage?.expire ?: 0L)}" else "Exp: ${LoyenDataHelpers.formatExpiryDate(usage?.expire ?: 0L)}",
                                    color = palette.textMuted,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dismiss scrim + Floating Glass '+' Action Menu
        AnimatedVisibility(
            visible = showImportMenu,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(interactionSource = null, indication = null) { showImportMenu = false },
            )
        }
        AnimatedVisibility(
            visible = showImportMenu,
            enter = fadeIn() + scaleIn(
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(if (isPersian) 0.08f else 0.92f, 0f),
            ),
            exit = fadeOut() + scaleOut(
                targetScale = 0.90f,
                transformOrigin = TransformOrigin(if (isPersian) 0.08f else 0.92f, 0f),
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 64.dp, end = 18.dp),
        ) {
            LoyenGlassCard(
                backdrop = backdrop,
                cornerRadius = 26.dp,
                useBackdropShader = true,
                tintOverride = palette.dockBase.copy(alpha = if (palette.isLight) 0.88f else 0.82f),
                modifier = Modifier.width(268.dp),
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ImportMenuRow(
                        icon = LoyenIcons.Link,
                        title = if (isPersian) "افزودن لینک اشتراک" else "Import Subscription URL",
                        subtitle = "3x-ui • Marzban • Remnawave",
                        accentTint = palette.accent,
                        onClick = { showImportMenu = false; onImportSubUrl() },
                    )
                    ImportMenuRow(
                        icon = LoyenIcons.QrScan,
                        title = if (isPersian) "اسکن QR با دوربین" else "Scan QR Code",
                        subtitle = "CameraX + ZXing",
                        accentTint = palette.textPrimary,
                        onClick = { showImportMenu = false; onScanQrCamera() },
                    )
                    ImportMenuRow(
                        icon = LoyenIcons.Gallery,
                        title = if (isPersian) "دریافت QR از گالری" else "Import QR from Gallery",
                        subtitle = "PNG / JPG / Screenshot",
                        accentTint = palette.textPrimary,
                        onClick = { showImportMenu = false; onImportQrGallery() },
                    )
                    ImportMenuRow(
                        icon = LoyenIcons.Code,
                        title = if (isPersian) "افزودن کانفیگ تکی" else "Import Config Link",
                        subtitle = "VLESS • VMess • Trojan • SS",
                        accentTint = palette.textPrimary,
                        onClick = { showImportMenu = false; onImportSingleConfig() },
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentTint: Color,
    onClick: () -> Unit,
) {
    val palette = LocalLoyenPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(accentTint.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accentTint, modifier = Modifier.size(17.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = palette.textMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MetricGlassCard(
    backdrop: Backdrop,
    title: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    LoyenGlassCard(backdrop = backdrop, cornerRadius = 22.dp, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = palette.textMuted, fontSize = 11.sp)
                Text(value, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(iconTint.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun InfoSmallGlassCard(
    backdrop: Backdrop,
    title: String,
    value: String,
    valueColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    LoyenGlassCard(backdrop = backdrop, cornerRadius = 20.dp, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(title, color = palette.textMuted, fontSize = 11.sp)
            Text(
                text = value,
                color = valueColor ?: palette.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
