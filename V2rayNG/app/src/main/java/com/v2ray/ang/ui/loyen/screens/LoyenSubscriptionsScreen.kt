package com.v2ray.ang.ui.loyen.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.v2ray.ang.dto.entities.SubscriptionCache
import com.v2ray.ang.ui.loyen.components.LoyenGlassCard
import com.v2ray.ang.ui.loyen.components.LoyenIcons
import com.v2ray.ang.ui.loyen.components.LoyenLiquidButton
import com.v2ray.ang.ui.loyen.components.LoyenLiquidToggle
import com.v2ray.ang.ui.loyen.security.LoyenSecurityManager
import com.v2ray.ang.ui.loyen.theme.LocalLoyenPalette
import com.v2ray.ang.ui.loyen.theme.LoyenImportConfirmMode

@Composable
fun LoyenSubscriptionsScreen(
    backdrop: Backdrop,
    isPersian: Boolean,
    subscriptions: List<SubscriptionCache>,
    hideUrls: Boolean,
    isUpdating: Boolean,
    onAddSubscription: () -> Unit,
    onRefreshAll: () -> Unit,
    onRefreshOne: (String) -> Unit,
    onDeleteOne: (String) -> Unit,
    onRenameOne: (String, String) -> Unit,
    onToggleAutoUpdate: (String, Boolean) -> Unit,
    onViewServers: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    var renameTarget by remember { mutableStateOf<SubscriptionCache?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<SubscriptionCache?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isPersian) "اشتراک‌ها" else "Subscriptions",
                color = palette.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LoyenLiquidButton(onClick = onRefreshAll, backdrop = backdrop, height = 38.dp) {
                    Icon(LoyenIcons.Refresh, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                    Text(
                        text = if (isUpdating) (if (isPersian) "..." else "...") else (if (isPersian) "بروز" else "Sync"),
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                LoyenLiquidButton(onClick = onAddSubscription, backdrop = backdrop, height = 38.dp) {
                    Icon(LoyenIcons.Plus, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isPersian) "افزودن" else "Add",
                        color = palette.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (subscriptions.isEmpty()) {
                item(key = "empty_subs") {
                    LoyenGlassCard(backdrop = backdrop, cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (isPersian) "اشتراکی ثبت نشده است" else "No subscriptions yet",
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (isPersian) "لینک اشتراک پنل‌های 3x-ui، Marzban، Remnawave یا Hiddify را اضافه کنید." else "Add a subscription URL from 3x-ui, Marzban, Remnawave, or Hiddify.",
                                color = palette.textMuted,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            } else {
                items(subscriptions, key = { it.guid }) { cache ->
                    val sub = cache.subscription
                    val usage = sub.usageInfo
                    val total = usage?.total ?: 0L
                    val used = usage?.used ?: 0L
                    val remaining = (total - used).coerceAtLeast(0L)
                    val daysLeft = LoyenDataHelpers.remainingDays(usage?.expire ?: 0L)
                    val isExpired = (daysLeft != null && daysLeft == 0L) || (total > 0L && remaining == 0L)
                    val isLow = !isExpired && ((daysLeft != null && daysLeft <= 3L) || (total > 0L && remaining.toFloat() / total.toFloat() < 0.15f))
                    val serverCount = remember(cache.guid, sub.lastUpdated) {
                        LoyenDataHelpers.serverCountForSubscription(cache.guid)
                    }

                    LoyenGlassCard(
                        backdrop = backdrop,
                        cornerRadius = 26.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                    val badgeColor = when {
                                        isExpired -> palette.danger
                                        isLow -> palette.warning
                                        else -> palette.gold
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(badgeColor.copy(alpha = 0.22f), RoundedCornerShape(99.dp))
                                            .padding(horizontal = 9.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = when {
                                                isExpired -> if (isPersian) "منقضی" else "Expired"
                                                isLow -> if (isPersian) "رو به اتمام" else "Low"
                                                else -> if (isPersian) "فعال" else "Active"
                                            },
                                            color = badgeColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(
                                        text = sub.remarks.ifBlank { usage?.title ?: "Subscription" },
                                        color = palette.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = if (isPersian) "$serverCount سرور" else "$serverCount nodes",
                                    color = palette.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            if (sub.url.isNotBlank()) {
                                Text(
                                    text = if (hideUrls) LoyenSecurityManager.maskUrl(sub.url) else sub.url,
                                    color = palette.textMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            // Traffic usage bar
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = if (total > 0L) {
                                            "${LoyenDataHelpers.formatBytes(used)} / ${LoyenDataHelpers.formatBytes(total)}"
                                        } else {
                                            if (isPersian) "مصرف: ${LoyenDataHelpers.formatBytes(used)}" else "Used: ${LoyenDataHelpers.formatBytes(used)}"
                                        },
                                        color = palette.textMuted,
                                        fontSize = 12.sp,
                                    )
                                    Text(
                                        text = if (total > 0L) {
                                            if (isPersian) "${LoyenDataHelpers.formatBytes(remaining)} باقی" else "${LoyenDataHelpers.formatBytes(remaining)} left"
                                        } else if (isPersian) "نامحدود" else "Unlimited",
                                        color = if (isExpired) palette.danger else if (isLow) palette.warning else palette.glow,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(CircleShape)
                                        .background(palette.textPrimary.copy(alpha = 0.10f)),
                                ) {
                                    val ratio = if (total > 0L) (used.toFloat() / total.toFloat()).coerceIn(0.03f, 1f) else 0.15f
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction = ratio)
                                            .height(7.dp)
                                            .background(
                                                Brush.horizontalGradient(
                                                    if (isExpired) listOf(palette.danger, palette.danger.copy(0.6f))
                                                    else if (isLow) listOf(palette.warning, palette.danger)
                                                    else listOf(palette.accent, palette.glow)
                                                ),
                                                CircleShape,
                                            ),
                                    )
                                }
                            }

                            // Expiry + Auto-update toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val expLabel = if (usage?.expire ?: 0L > 0L) {
                                    val daysText = daysLeft?.let { if (isPersian) " ($it روز)" else " (${it}d)" }.orEmpty()
                                    (if (isPersian) "انقضا: " else "Exp: ") + LoyenDataHelpers.formatExpiryDate(usage!!.expire) + daysText
                                } else {
                                    if (isPersian) "بدون تاریخ انقضا" else "No expiry date"
                                }
                                Text(expLabel, color = palette.textMuted, fontSize = 11.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (isPersian) "خودکار" else "Auto", color = palette.textMuted, fontSize = 11.sp)
                                    LoyenLiquidToggle(
                                        checked = sub.autoUpdate,
                                        onCheckedChange = { onToggleAutoUpdate(cache.guid, it) },
                                        backdrop = backdrop,
                                    )
                                }
                            }

                            // Actions row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                LoyenSubActionChip(
                                    label = if (isPersian) "بروزرسانی" else "Refresh",
                                    icon = LoyenIcons.Refresh,
                                    tint = palette.accent,
                                    onClick = { onRefreshOne(cache.guid) },
                                    modifier = Modifier.weight(1f),
                                )
                                LoyenSubActionChip(
                                    label = if (isPersian) "سرورها" else "Servers",
                                    icon = LoyenIcons.Globe,
                                    tint = palette.textPrimary,
                                    onClick = { onViewServers(cache.guid) },
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.textPrimary.copy(alpha = 0.08f))
                                        .clickable {
                                            renameText = sub.remarks
                                            renameTarget = cache
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(LoyenIcons.Edit, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.danger.copy(alpha = 0.14f))
                                        .clickable { deleteTarget = cache },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(LoyenIcons.Trash, contentDescription = null, tint = palette.danger, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text(if (isPersian) "تغییر نام اشتراک" else "Rename Subscription") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = renameText.trim()
                    if (trimmed.isNotEmpty()) onRenameOne(target.guid, trimmed)
                    renameTarget = null
                }) { Text(if (isPersian) "ذخیره" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text(if (isPersian) "انصراف" else "Cancel") }
            },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(if (isPersian) "حذف اشتراک؟" else "Remove subscription?") },
            text = { Text(target.subscription.remarks.ifBlank { target.guid }) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteOne(target.guid)
                    deleteTarget = null
                }) { Text(if (isPersian) "حذف" else "Remove", color = Color(0xFFFF6B81)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(if (isPersian) "انصراف" else "Cancel") }
            },
        )
    }
}

@Composable
private fun LoyenSubActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.textPrimary.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun LoyenImportConfirmationDialog(
    isPersian: Boolean,
    previewTitle: String,
    previewUrl: String,
    onConfirm: (LoyenImportConfirmMode?) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedMode by remember { mutableStateOf<LoyenImportConfirmMode?>(LoyenImportConfirmMode.ASK) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isPersian) "تأیید افزودن اشتراک" else "Confirm Subscription Import") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(previewTitle.ifBlank { if (isPersian) "اشتراک جدید" else "New Subscription" }, fontWeight = FontWeight.Bold)
                Text(LoyenSecurityManager.maskUrl(previewUrl), fontSize = 12.sp)
                Text(
                    if (isPersian) "آیا این پنجره تأیید در آینده نیز نمایش داده شود؟" else "Show this confirmation preview next time?",
                    fontSize = 12.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        LoyenImportConfirmMode.ALWAYS to (if (isPersian) "همیشه" else "Always"),
                        LoyenImportConfirmMode.ASK to (if (isPersian) "دفعه بعد" else "Ask next"),
                        LoyenImportConfirmMode.NEVER to (if (isPersian) "هرگز" else "Never"),
                    ).forEach { (mode, label) ->
                        val active = selectedMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0x337CC4FF) else Color(0x14FFFFFF))
                                .clickable { selectedMode = mode }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedMode) }) {
                Text(if (isPersian) "افزودن" else "Import")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPersian) "انصراف" else "Cancel")
            }
        },
    )
}
