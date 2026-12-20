package com.v2ray.ang.ui.loyen.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.v2ray.ang.ui.loyen.components.LoyenGlassCard
import com.v2ray.ang.ui.loyen.components.LoyenIcons
import com.v2ray.ang.ui.loyen.components.LoyenLiquidButton
import com.v2ray.ang.ui.loyen.theme.LocalLoyenPalette
import com.v2ray.ang.ui.loyen.theme.LoyenServerLayout

@Composable
fun LoyenServersScreen(
    backdrop: Backdrop,
    isPersian: Boolean,
    servers: List<LoyenServerRow>,
    selectedGuid: String?,
    favoriteGuids: Set<String>,
    recentGuids: List<String>,
    isTesting: Boolean,
    layoutMode: LoyenServerLayout,
    filterSubId: String?,
    onClearFilterSub: () -> Unit,
    onSelectServer: (LoyenServerRow) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTestAllPings: () -> Unit,
    onAutoConnectBest: () -> Unit,
    onChangeLayout: (LoyenServerLayout) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    var query by remember { mutableStateOf("") }
    var sortByLatency by remember { mutableStateOf(false) }

    val filtered = remember(servers, query, sortByLatency, filterSubId) {
        val base = servers.filter { row ->
            val subMatch = filterSubId.isNullOrBlank() || row.subscriptionId == filterSubId
            val qMatch = query.isBlank() ||
                row.name.contains(query, ignoreCase = true) ||
                row.countryCode.contains(query, ignoreCase = true) ||
                row.protocol.contains(query, ignoreCase = true)
            subMatch && qMatch
        }
        if (sortByLatency) {
            base.sortedWith(compareBy<LoyenServerRow> { if (it.pingMs > 0L) 0 else 1 }.thenBy { if (it.pingMs > 0L) it.pingMs else Long.MAX_VALUE })
        } else base
    }

    val favorites = remember(filtered, favoriteGuids) { filtered.filter { it.guid in favoriteGuids } }
    val recents = remember(filtered, recentGuids) {
        recentGuids.mapNotNull { id -> filtered.firstOrNull { it.guid == id } }.take(6)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isPersian) "سرورها" else "Servers",
                color = palette.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LoyenLiquidButton(
                    onClick = { sortByLatency = !sortByLatency },
                    backdrop = backdrop,
                    height = 36.dp,
                ) {
                    Text(
                        text = if (isPersian) (if (sortByLatency) "مرتب: پینگ" else "پینگ") else (if (sortByLatency) "Sorted" else "Sort"),
                        color = if (sortByLatency) palette.accent else palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                LoyenLiquidButton(
                    onClick = onTestAllPings,
                    backdrop = backdrop,
                    height = 36.dp,
                ) {
                    Text(
                        text = if (isTesting) {
                            if (isPersian) "در حال تست..." else "Testing..."
                        } else {
                            if (isPersian) "تست همه" else "Test All"
                        },
                        color = palette.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Optional subscription filter pill
        if (!filterSubId.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(palette.accent.copy(alpha = 0.14f))
                    .clickable(onClick = onClearFilterSub)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (isPersian) "فیلتر اشتراک فعال • حذف" else "Subscription filter active • Clear",
                    color = palette.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Search glass pill + quick layout toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LoyenGlassCard(
                backdrop = backdrop,
                cornerRadius = 18.dp,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(LoyenIcons.Search, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = if (isPersian) "جستجوی سرور یا کشور..." else "Search server or country...",
                                color = palette.textMuted,
                                fontSize = 12.sp,
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            cursorBrush = SolidColor(palette.accent),
                            textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            LoyenLiquidButton(
                onClick = {
                    val next = when (layoutMode) {
                        LoyenServerLayout.HYBRID -> LoyenServerLayout.COMPACT
                        LoyenServerLayout.COMPACT -> LoyenServerLayout.CARDS
                        LoyenServerLayout.CARDS -> LoyenServerLayout.HYBRID
                    }
                    onChangeLayout(next)
                },
                backdrop = backdrop,
                height = 42.dp,
            ) {
                Text(
                    text = when (layoutMode) {
                        LoyenServerLayout.HYBRID -> "H"
                        LoyenServerLayout.COMPACT -> "L"
                        LoyenServerLayout.CARDS -> "G"
                    },
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // Scrollable Server List / Grid
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Signature Liquid Glass Auto-Connect Best Server CTA
            item(key = "auto_best") {
                LoyenGlassCard(
                    backdrop = backdrop,
                    cornerRadius = 22.dp,
                    tintOverride = palette.accent.copy(alpha = if (palette.isLight) 0.16f else 0.12f),
                    onClick = onAutoConnectBest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.accent.copy(alpha = 0.12f), palette.glow.copy(alpha = 0.08f))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(palette.accent.copy(alpha = 0.20f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(LoyenIcons.Bolt, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(
                                    text = if (isPersian) "اتصال خودکار (بهترین سرور)" else "Auto-Connect (Best Server)",
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (isPersian) "تست پینگ واقعی و انتخاب سریع‌ترین مسیر" else "Tests real latency and connects fastest",
                                    color = palette.textMuted,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                        Icon(LoyenIcons.ChevronEnd, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (layoutMode == LoyenServerLayout.HYBRID && favorites.isNotEmpty()) {
                item(key = "fav_header") {
                    Text(
                        text = if (isPersian) "علاقه‌مندی‌ها" else "FAVORITES",
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                    )
                }
                item(key = "fav_strip") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        favorites.forEach { fav ->
                            LoyenGlassCard(
                                backdrop = backdrop,
                                cornerRadius = 18.dp,
                                onClick = { onSelectServer(fav) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(fav.countryCode, color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(fav.name, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    if (fav.pingMs > 0L) {
                                        Text("${fav.pingMs}ms", color = pingColor(fav.pingMs), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (layoutMode == LoyenServerLayout.HYBRID && recents.isNotEmpty()) {
                item(key = "recent_header") {
                    Text(
                        text = if (isPersian) "اخیراً استفاده‌شده" else "RECENTLY USED",
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp, start = 4.dp),
                    )
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty_servers") {
                    LoyenGlassCard(backdrop = backdrop, cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (isPersian) "هنوز سروری اضافه نشده است" else "No servers yet",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (isPersian) "از دکمه + در صفحه خانه لینک اشتراک یا کانفیگ اضافه کنید." else "Use the + button on Home to import a subscription or config.",
                                color = palette.textMuted,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            } else if (layoutMode == LoyenServerLayout.CARDS) {
                val pairs = filtered.chunked(2)
                items(pairs, key = { it.first().guid }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { row ->
                            ServerGridTile(
                                backdrop = backdrop,
                                row = row,
                                selected = row.guid == selectedGuid,
                                favorite = row.guid in favoriteGuids,
                                onSelect = { onSelectServer(row) },
                                onToggleFav = { onToggleFavorite(row.guid) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(filtered, key = { it.guid }) { row ->
                    ServerRowCard(
                        backdrop = backdrop,
                        row = row,
                        selected = row.guid == selectedGuid,
                        favorite = row.guid in favoriteGuids,
                        onSelect = { onSelectServer(row) },
                        onToggleFav = { onToggleFavorite(row.guid) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ServerRowCard(
    backdrop: Backdrop,
    row: LoyenServerRow,
    selected: Boolean,
    favorite: Boolean,
    onSelect: () -> Unit,
    onToggleFav: () -> Unit,
) {
    val palette = LocalLoyenPalette.current
    LoyenGlassCard(
        backdrop = backdrop,
        cornerRadius = 20.dp,
        tintOverride = if (selected) palette.accent.copy(alpha = if (palette.isLight) 0.16f else 0.11f) else androidx.compose.ui.graphics.Color.Unspecified,
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(palette.accent.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(row.countryCode, color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.name,
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(row.protocol, color = palette.textMuted, fontSize = 11.sp)
                        if (selected) {
                            Text("●", color = palette.glow, fontSize = 10.sp)
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val pingLabel = when {
                    row.pingMs > 0L -> "${row.pingMs} ms"
                    row.pingMs < 0L -> "ERR"
                    else -> "—"
                }
                Text(
                    text = pingLabel,
                    color = pingColor(row.pingMs),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleFav),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (favorite) LoyenIcons.StarFilled else LoyenIcons.StarOutline,
                        contentDescription = null,
                        tint = if (favorite) palette.gold else palette.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ServerGridTile(
    backdrop: Backdrop,
    row: LoyenServerRow,
    selected: Boolean,
    favorite: Boolean,
    onSelect: () -> Unit,
    onToggleFav: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    LoyenGlassCard(
        backdrop = backdrop,
        cornerRadius = 22.dp,
        tintOverride = if (selected) palette.accent.copy(alpha = 0.14f) else androidx.compose.ui.graphics.Color.Unspecified,
        onClick = onSelect,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(palette.accent.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(row.countryCode, color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Icon(
                    imageVector = if (favorite) LoyenIcons.StarFilled else LoyenIcons.StarOutline,
                    contentDescription = null,
                    tint = if (favorite) palette.gold else palette.textMuted,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(onClick = onToggleFav),
                )
            }
            Column {
                Text(row.name, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(row.protocol, color = palette.textMuted, fontSize = 11.sp)
            }
            Text(
                text = if (row.pingMs > 0L) "${row.pingMs} ms" else "—",
                color = pingColor(row.pingMs),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun pingColor(pingMs: Long) = when {
    pingMs <= 0L -> if (pingMs < 0L) LocalLoyenPalette.current.danger else LocalLoyenPalette.current.textMuted
    pingMs < 120L -> LocalLoyenPalette.current.glow
    pingMs < 280L -> LocalLoyenPalette.current.gold
    else -> LocalLoyenPalette.current.danger
}
