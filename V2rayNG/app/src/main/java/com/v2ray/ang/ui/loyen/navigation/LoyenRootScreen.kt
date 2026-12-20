package com.v2ray.ang.ui.loyen.navigation

import android.net.TrafficStats
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.v2ray.ang.core.CoreNativeManager
import com.v2ray.ang.dto.RealPingEvent
import com.v2ray.ang.dto.entities.SubscriptionCache
import com.v2ray.ang.dto.entities.SubscriptionItem
import com.v2ray.ang.handler.AngConfigManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.SpeedtestManager
import com.v2ray.ang.handler.SubscriptionUpdater
import com.v2ray.ang.service.RealPingWorkerService
import com.v2ray.ang.ui.loyen.components.LoyenAmbientBackground
import com.v2ray.ang.ui.loyen.components.LoyenConnectionState
import com.v2ray.ang.ui.loyen.components.LoyenIcons
import com.v2ray.ang.ui.loyen.components.LoyenLiquidBottomBar
import com.v2ray.ang.ui.loyen.components.LoyenLiquidButton
import com.v2ray.ang.ui.loyen.components.LoyenTabSpec
import com.v2ray.ang.ui.loyen.notifications.LoyenAlertsManager
import com.v2ray.ang.ui.loyen.screens.LoyenDataHelpers
import com.v2ray.ang.ui.loyen.screens.LoyenHomeScreen
import com.v2ray.ang.ui.loyen.screens.LoyenImportConfirmationDialog
import com.v2ray.ang.ui.loyen.screens.LoyenServerRow
import com.v2ray.ang.ui.loyen.screens.LoyenServersScreen
import com.v2ray.ang.ui.loyen.screens.LoyenSettingsScreen
import com.v2ray.ang.ui.loyen.screens.LoyenSubscriptionsScreen
import com.v2ray.ang.ui.loyen.security.LoyenSecurityManager
import com.v2ray.ang.ui.loyen.splash.LoyenSplashOverlay
import com.v2ray.ang.ui.loyen.theme.LocalLoyenPalette
import com.v2ray.ang.ui.loyen.theme.LoyenImportConfirmMode
import com.v2ray.ang.ui.loyen.theme.LoyenPrefsStore
import com.v2ray.ang.ui.loyen.theme.LoyenTheme
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.ui.mobile.main.component.MainDestination
import com.v2ray.ang.util.QRCodeDecoder
import com.v2ray.ang.util.Utils
import com.v2ray.ang.vm.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

@Composable
fun LoyenRootScreen(
    mainViewModel: MainViewModel,
    onAction: (MainAction) -> Unit,
    onNavigateLegacy: (MainDestination) -> Unit,
    activity: FragmentActivity,
) {
    LoyenTheme {
        val context = LocalContext.current
        val palette = LocalLoyenPalette.current
        val prefs by LoyenPrefsStore.state.collectAsState()
        val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
        val isLoading by mainViewModel.isLoading.collectAsStateWithLifecycle()
        val scope = rememberCoroutineScope()

        val isPersian = LocalConfiguration.current.locales.let {
            !it.isEmpty && (it[0].language == "fa" || it[0].language == "ar" || it[0].language == "ps")
        }

        // Apply FLAG_SECURE reactively
        LaunchedEffect(prefs.screenshotProtection) {
            LoyenSecurityManager.applyScreenshotProtection(activity, prefs.screenshotProtection)
        }

        // Splash isolation: Home mounts invisible until video completely fades to obsidian!
        var showSplash by remember { mutableStateOf(true) }
        var homeReveal by remember { mutableStateOf(false) }
        var isUnlocked by remember { mutableStateOf(!prefs.biometricLockEnabled) }

        LaunchedEffect(homeReveal, prefs.biometricLockEnabled) {
            if (homeReveal && prefs.biometricLockEnabled && !isUnlocked) {
                LoyenSecurityManager.authenticate(
                    activity = activity,
                    title = if (isPersian) "ورود به LOYEN VPN" else "Unlock LOYEN VPN",
                    subtitle = if (isPersian) "برای دسترسی احراز هویت کنید" else "Authenticate to continue",
                    onSuccess = { isUnlocked = true },
                    onError = {},
                )
            }
        }

        // Navigation & data state
        var activeTab by remember { mutableIntStateOf(0) }
        var filterSubId by remember { mutableStateOf<String?>(null) }
        var serverRows by remember { mutableStateOf<List<LoyenServerRow>>(emptyList()) }
        var subscriptions by remember { mutableStateOf<List<SubscriptionCache>>(emptyList()) }
        var dataTick by remember { mutableIntStateOf(0) }

        // Reload real MMKV data whenever groups/tests/selection change
        LaunchedEffect(uiState.groups, uiState.selectedGuid, uiState.isTesting, dataTick) {
            withContext(Dispatchers.IO) {
                val rows = LoyenDataHelpers.loadAllServerRows()
                val subs = MmkvManager.decodeSubscriptions()
                withContext(Dispatchers.Main) {
                    serverRows = rows
                    subscriptions = subs
                }
            }
        }

        // Stream live ping updates from MMKV while Xray real-ping test is running
        var isLocalPinging by remember { mutableStateOf(false) }
        LaunchedEffect(uiState.isTesting) {
            if (!uiState.isTesting) return@LaunchedEffect
            while (true) {
                delay(450L)
                val rows = withContext(Dispatchers.IO) { LoyenDataHelpers.loadAllServerRows() }
                serverRows = rows
            }
        }

        // Real Xray outbound delay test (TLS/Reality + HTTP/204 inside core, matching V2Box accuracy)
        var activePingWorker by remember { mutableStateOf<RealPingWorkerService?>(null) }
        fun runFastRealPingSweep(connectBestAfter: Boolean, onBestFound: ((LoyenServerRow) -> Unit)? = null) {
            activePingWorker?.cancel()
            isLocalPinging = true
            scope.launch(Dispatchers.IO) {
                CoreNativeManager.initCoreEnv(context)
                val baseRows = LoyenDataHelpers.loadAllServerRows().filter {
                    filterSubId.isNullOrBlank() || it.subscriptionId == filterSubId
                }
                if (baseRows.isEmpty()) {
                    withContext(Dispatchers.Main) { isLocalPinging = false }
                    return@launch
                }
                val guids = baseRows.map { it.guid }
                val worker = RealPingWorkerService(
                    context = context,
                    guids = guids,
                    onlyTcp = false,
                ) { event ->
                    when (event) {
                        is RealPingEvent.Result -> {
                            runCatching { MmkvManager.encodeServerTestDelayMillis(event.guid, event.delayMillis) }
                            scope.launch(Dispatchers.Main) {
                                serverRows = serverRows.map { r ->
                                    if (r.guid == event.guid) r.copy(pingMs = event.delayMillis) else r
                                }
                            }
                        }

                        is RealPingEvent.Finish -> {
                            scope.launch(Dispatchers.Main) {
                                isLocalPinging = false
                                activePingWorker = null
                                if (connectBestAfter) {
                                    val best = serverRows
                                        .filter { (filterSubId.isNullOrBlank() || it.subscriptionId == filterSubId) && it.pingMs > 0L }
                                        .minByOrNull { it.pingMs }
                                    if (best != null) {
                                        onBestFound?.invoke(best)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            if (isPersian) "سرور فعالی یافت نشد" else "No working server found",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                }
                            }
                        }

                        else -> Unit
                    }
                }
                withContext(Dispatchers.Main) { activePingWorker = worker }
                worker.start()
            }
        }

        // Non-blocking subscription alert check & stale auto-refresh on launch
        var launchAlertsChecked by remember { mutableStateOf(false) }
        LaunchedEffect(subscriptions) {
            if (!launchAlertsChecked && subscriptions.isNotEmpty()) {
                launchAlertsChecked = true
                withContext(Dispatchers.IO) {
                    LoyenAlertsManager.evaluateSubscriptions(context, subscriptions, isPersian)
                    val staleCutoff = System.currentTimeMillis() - (2L * 60L * 60L * 1000L)
                    val hasStale = subscriptions.any { it.subscription.autoUpdate && it.subscription.lastUpdated < staleCutoff }
                    if (hasStale) {
                        withContext(Dispatchers.Main) {
                            onAction(MainAction.UpdateSubscriptions)
                        }
                    }
                }
            }
        }

        // Live connection state machine (maps real VpnService state + smooth transition phase)
        var visualState by remember { mutableStateOf(LoyenConnectionState.DISCONNECTED) }
        var lastReportedConnected by remember { mutableStateOf<Boolean?>(null) }
        var pendingConnect by remember { mutableStateOf(false) }
        var pendingDisconnect by remember { mutableStateOf(false) }

        LaunchedEffect(uiState.isRunning) {
            val prev = lastReportedConnected
            lastReportedConnected = uiState.isRunning
            if (uiState.isRunning) {
                pendingConnect = false
                visualState = LoyenConnectionState.CONNECTED
            } else {
                pendingDisconnect = false
                visualState = LoyenConnectionState.DISCONNECTED
                if (prev == true) {
                    val srvName = serverRows.firstOrNull { it.guid == uiState.selectedGuid }?.name.orEmpty()
                    LoyenAlertsManager.notifyConnectionChanged(context, false, srvName, isPersian)
                }
            }
        }

        LaunchedEffect(pendingConnect) {
            if (pendingConnect) {
                delay(4000L)
                if (!uiState.isRunning) {
                    pendingConnect = false
                    visualState = LoyenConnectionState.DISCONNECTED
                }
            }
        }

        // Live session timer + real TrafficStats speeds (only when connected!)
        var durationSeconds by remember { mutableLongStateOf(0L) }
        var dlSpeed by remember { mutableLongStateOf(0L) }
        var ulSpeed by remember { mutableLongStateOf(0L) }
        var publicIpText by remember { mutableStateOf("— • —") }

        LaunchedEffect(uiState.isRunning) {
            if (!uiState.isRunning) {
                durationSeconds = 0L
                dlSpeed = 0L
                ulSpeed = 0L
                publicIpText = "— • —"
                return@LaunchedEffect
            }
            var lastRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            var lastTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            var lastMs = System.currentTimeMillis()
            // Fetch real public IP through the active VPN proxy
            launch(Dispatchers.IO) {
                delay(1600L)
                val info = runCatching { SpeedtestManager.getRemoteIPInfo() }.getOrNull()
                if (info != null && !info.ipAddress.isNullOrBlank()) {
                    val label = listOfNotNull(info.country, info.ipAddress).joinToString(" • ")
                    withContext(Dispatchers.Main) { publicIpText = label }
                }
            }
            while (true) {
                delay(1000L)
                durationSeconds += 1L
                val nowMs = System.currentTimeMillis()
                val dtSec = ((nowMs - lastMs) / 1000.0).coerceAtLeast(0.5)
                val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
                val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
                dlSpeed = ((rx - lastRx).coerceAtLeast(0L) / dtSec).toLong()
                ulSpeed = ((tx - lastTx).coerceAtLeast(0L) / dtSec).toLong()
                lastRx = rx
                lastTx = tx
                lastMs = nowMs
            }
        }

        // Real auto-select best server when user taps Best/Auto-Connect
        var awaitingAutoPick by remember { mutableStateOf(false) }
        LaunchedEffect(uiState.isTesting, awaitingAutoPick) {
            if (awaitingAutoPick && !uiState.isTesting) {
                awaitingAutoPick = false
                val fresh = withContext(Dispatchers.IO) { LoyenDataHelpers.loadAllServerRows() }
                serverRows = fresh
                val best = fresh.filter { it.pingMs > 0L }.minByOrNull { it.pingMs }
                if (best != null) {
                    LoyenPrefsStore.recordRecent(best.guid)
                    onAction(MainAction.SelectServer(best.guid))
                    if (!uiState.isRunning) {
                        pendingConnect = true
                        visualState = LoyenConnectionState.CONNECTING
                        onAction(MainAction.ToggleService)
                    }
                    activeTab = 0
                } else {
                    Toast.makeText(
                        context,
                        if (isPersian) "سرور فعالی یافت نشد" else "No working server found",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }

        // Import dialogs state
        var showAddSubDialog by remember { mutableStateOf(false) }
        var showAddConfigDialog by remember { mutableStateOf(false) }
        var subNameInput by remember { mutableStateOf("") }
        var subUrlInput by remember { mutableStateOf("") }
        var configLinkInput by remember { mutableStateOf("") }
        var pendingSubConfirm by remember { mutableStateOf<Pair<String, String>?>(null) }

        fun commitSubscription(name: String, url: String) {
            scope.launch(Dispatchers.IO) {
                val id = Utils.getUuid()
                val item = SubscriptionItem(
                    remarks = name.ifBlank { "LOYEN Plan" },
                    url = url.trim(),
                    enabled = true,
                    autoUpdate = true,
                )
                MmkvManager.encodeSubscription(id, item)
                SubscriptionUpdater.syncOne(context, id)
                val result = runCatching {
                    val cache = MmkvManager.decodeSubscriptions().firstOrNull { it.guid == id }
                    if (cache != null) AngConfigManager.updateConfigViaSub(cache) else null
                }.getOrNull()
                withContext(Dispatchers.Main) {
                    onAction(MainAction.RefreshGroups)
                    dataTick += 1
                    val okMsg = if (result != null && result.configCount > 0) {
                        if (isPersian) "${result.configCount} سرور اضافه شد" else "Imported ${result.configCount} servers"
                    } else {
                        if (isPersian) "اشتراک ذخیره شد" else "Subscription saved"
                    }
                    Toast.makeText(context, okMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Gallery QR image picker (uses v2rayNG's existing QRCodeDecoder!)
        val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch(Dispatchers.IO) {
                val text = runCatching { QRCodeDecoder.syncDecodeQRCode(context.contentResolver, uri) }.getOrNull()
                withContext(Dispatchers.Main) {
                    if (!text.isNullOrBlank()) {
                        onAction(MainAction.ImportBatchConfig(text))
                        dataTick += 1
                    } else {
                        Toast.makeText(
                            context,
                            if (isPersian) "کد QR معتبری در تصویر پیدا نشد" else "No valid QR code found in image",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
        }

        val rootBackdrop = rememberLayerBackdrop()
        val homeAlpha by animateFloatAsState(
            targetValue = if (homeReveal) 1f else 0f,
            animationSpec = tween(durationMillis = 360),
            label = "homeRevealAlpha",
        )

        val tabs = remember(isPersian) {
            listOf(
                LoyenTabSpec("home", if (isPersian) "خانه" else "Home", LoyenIcons.Home),
                LoyenTabSpec("servers", if (isPersian) "سرورها" else "Servers", LoyenIcons.Globe),
                LoyenTabSpec("subs", if (isPersian) "اشتراک‌ها" else "Plans", LoyenIcons.Plans),
                LoyenTabSpec("settings", if (isPersian) "تنظیمات" else "Settings", LoyenIcons.Settings),
            )
        }

        val selectedRow = serverRows.firstOrNull { it.guid == uiState.selectedGuid } ?: serverRows.firstOrNull()
        val activeSub = selectedRow?.let { LoyenDataHelpers.activeSubscriptionForServer(it.subscriptionId) }
            ?: subscriptions.firstOrNull()

        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF080A0D))) {
            // Main LOYEN Liquid Glass shell (completely hidden while Splash plays!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = homeAlpha },
            ) {
                // Backdrop layer containing ambient optical gradients & active screen content
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(rootBackdrop),
                ) {
                    LoyenAmbientBackground()
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                ) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                        label = "tabContent",
                    ) { tabIdx ->
                        when (tabIdx) {
                            0 -> LoyenHomeScreen(
                                backdrop = rootBackdrop,
                                isPersian = isPersian,
                                connectionState = visualState,
                                durationSeconds = durationSeconds,
                                downloadBytesPerSec = dlSpeed,
                                uploadBytesPerSec = ulSpeed,
                                publicIpText = publicIpText,
                                selectedServer = selectedRow,
                                activeSubscription = activeSub,
                                onToggleConnection = {
                                    if (uiState.isRunning) {
                                        pendingDisconnect = true
                                        visualState = LoyenConnectionState.DISCONNECTING
                                        onAction(MainAction.ToggleService)
                                    } else {
                                        if (selectedRow != null) LoyenPrefsStore.recordRecent(selectedRow.guid)
                                        pendingConnect = true
                                        visualState = LoyenConnectionState.CONNECTING
                                        onAction(MainAction.ToggleService)
                                    }
                                },
                                onQuickBestServer = {
                                    if (serverRows.isEmpty()) {
                                        activeTab = 1
                                    } else {
                                        val bestExisting = serverRows.filter { it.pingMs > 0L }.minByOrNull { it.pingMs }
                                        if (bestExisting != null) {
                                            LoyenPrefsStore.recordRecent(bestExisting.guid)
                                            onAction(MainAction.SelectServer(bestExisting.guid))
                                            if (!uiState.isRunning) {
                                                pendingConnect = true
                                                visualState = LoyenConnectionState.CONNECTING
                                                onAction(MainAction.ToggleService)
                                            }
                                        } else {
                                            awaitingAutoPick = true
                                            mainViewModel.testAllRealPing(onlyTcp = true)
                                        }
                                    }
                                },
                                onOpenServers = { activeTab = 1 },
                                onImportSubUrl = { subNameInput = ""; subUrlInput = ""; showAddSubDialog = true },
                                onScanQrCamera = { onAction(MainAction.ImportQRcode) },
                                onImportQrGallery = { galleryLauncher.launch("image/*") },
                                onImportSingleConfig = { configLinkInput = ""; showAddConfigDialog = true },
                            )

                            1 -> LoyenServersScreen(
                                backdrop = rootBackdrop,
                                isPersian = isPersian,
                                servers = serverRows,
                                selectedGuid = uiState.selectedGuid,
                                favoriteGuids = prefs.favoriteServerGuids,
                                recentGuids = prefs.recentServerGuids,
                                isTesting = uiState.isTesting || isLocalPinging,
                                layoutMode = prefs.serverLayout,
                                filterSubId = filterSubId,
                                onClearFilterSub = { filterSubId = null },
                                onSelectServer = { row ->
                                    LoyenPrefsStore.recordRecent(row.guid)
                                    onAction(MainAction.SelectServer(row.guid))
                                    activeTab = 0
                                },
                                onToggleFavorite = LoyenPrefsStore::toggleFavorite,
                                onTestAllPings = {
                                    runFastRealPingSweep(connectBestAfter = false)
                                },
                                onAutoConnectBest = {
                                    runFastRealPingSweep(connectBestAfter = true) { best ->
                                        LoyenPrefsStore.recordRecent(best.guid)
                                        onAction(MainAction.SelectServer(best.guid))
                                        if (!uiState.isRunning) {
                                            pendingConnect = true
                                            visualState = LoyenConnectionState.CONNECTING
                                            onAction(MainAction.ToggleService)
                                        }
                                        activeTab = 0
                                    }
                                },
                                onChangeLayout = LoyenPrefsStore::setServerLayout,
                            )

                            2 -> LoyenSubscriptionsScreen(
                                backdrop = rootBackdrop,
                                isPersian = isPersian,
                                subscriptions = subscriptions,
                                hideUrls = prefs.hideSubscriptionUrls,
                                isUpdating = isLoading,
                                onAddSubscription = { subNameInput = ""; subUrlInput = ""; showAddSubDialog = true },
                                onRefreshAll = {
                                    onAction(MainAction.UpdateSubscriptions)
                                    dataTick += 1
                                },
                                onRefreshOne = { subId ->
                                    mainViewModel.updateSubscriptionsOnly(subId)
                                    dataTick += 1
                                },
                                onDeleteOne = { subId ->
                                    scope.launch(Dispatchers.IO) {
                                        SubscriptionUpdater.cancelOne(context, subId)
                                        MmkvManager.removeSubscription(subId)
                                        withContext(Dispatchers.Main) {
                                            onAction(MainAction.RefreshGroups)
                                            dataTick += 1
                                        }
                                    }
                                },
                                onRenameOne = { subId, newName ->
                                    scope.launch(Dispatchers.IO) {
                                        val item = MmkvManager.decodeSubscription(subId) ?: return@launch
                                        item.remarks = newName
                                        MmkvManager.encodeSubscription(subId, item)
                                        withContext(Dispatchers.Main) { dataTick += 1 }
                                    }
                                },
                                onToggleAutoUpdate = { subId, enabled ->
                                    scope.launch(Dispatchers.IO) {
                                        val item = MmkvManager.decodeSubscription(subId) ?: return@launch
                                        item.autoUpdate = enabled
                                        MmkvManager.encodeSubscription(subId, item)
                                        SubscriptionUpdater.syncOne(context, subId)
                                        withContext(Dispatchers.Main) { dataTick += 1 }
                                    }
                                },
                                onViewServers = { subId ->
                                    filterSubId = subId
                                    activeTab = 1
                                },
                            )

                            3 -> LoyenSettingsScreen(
                                backdrop = rootBackdrop,
                                isPersian = isPersian,
                                onNavigateLegacy = onNavigateLegacy,
                                onClearAllLocalData = {
                                    scope.launch(Dispatchers.IO) {
                                        LoyenSecurityManager.clearAllLocalSubscriptionsAndServers()
                                        withContext(Dispatchers.Main) {
                                            onAction(MainAction.RefreshGroups)
                                            dataTick += 1
                                        }
                                    }
                                },
                                onToggleScreenshotProtection = { enabled ->
                                    LoyenSecurityManager.applyScreenshotProtection(activity, enabled)
                                },
                            )
                        }
                    }
                }

                // Floating iOS 27 Draggable & Press-Zooming Liquid Glass Bottom Navigation Bar
                LoyenLiquidBottomBar(
                    tabs = tabs,
                    selectedIndex = activeTab,
                    onTabSelected = { activeTab = it },
                    backdrop = rootBackdrop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )

                // Biometric lock glass gate when enabled
                if (prefs.biometricLockEnabled && !isUnlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(palette.bgMid.copy(alpha = 0.96f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Text(
                                text = if (isPersian) "LOYEN VPN قفل است" else "LOYEN VPN is Locked",
                                color = palette.textPrimary,
                            )
                            LoyenLiquidButton(
                                onClick = {
                                    LoyenSecurityManager.authenticate(
                                        activity = activity,
                                        title = if (isPersian) "ورود به LOYEN VPN" else "Unlock LOYEN VPN",
                                        subtitle = if (isPersian) "برای دسترسی احراز هویت کنید" else "Authenticate to continue",
                                        onSuccess = { isUnlocked = true },
                                        onError = {},
                                    )
                                },
                                backdrop = rootBackdrop,
                            ) {
                                Text(if (isPersian) "باز کردن قفل" else "Unlock", color = palette.accent)
                            }
                        }
                    }
                }
            }

            // Strictly isolated minimal laser-etched L logo Splash with subtle glow
            if (showSplash) {
                LoyenSplashOverlay(
                    onReadyToRevealHome = { homeReveal = true },
                    onSplashCompletelyHidden = { showSplash = false },
                )
            }
        }

        // Add Subscription Dialog
        if (showAddSubDialog) {
            AlertDialog(
                onDismissRequest = { showAddSubDialog = false },
                title = { Text(if (isPersian) "افزودن لینک اشتراک" else "Import Subscription URL") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = subNameInput,
                            onValueChange = { subNameInput = it },
                            label = { Text(if (isPersian) "نام اشتراک" else "Name") },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = subUrlInput,
                            onValueChange = { subUrlInput = it },
                            label = { Text("https://...") },
                            singleLine = true,
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val url = subUrlInput.trim()
                        val name = subNameInput.trim()
                        showAddSubDialog = false
                        if (url.startsWith("http://") || url.startsWith("https://")) {
                            if (prefs.importConfirmMode == LoyenImportConfirmMode.NEVER) {
                                commitSubscription(name, url)
                            } else {
                                pendingSubConfirm = name to url
                            }
                        }
                    }) { Text(if (isPersian) "ادامه" else "Continue") }
                },
                dismissButton = {
                    TextButton(onClick = { showAddSubDialog = false }) { Text(if (isPersian) "انصراف" else "Cancel") }
                },
            )
        }

        // Post-import confirmation preview dialog
        pendingSubConfirm?.let { (name, url) ->
            LoyenImportConfirmationDialog(
                isPersian = isPersian,
                previewTitle = name,
                previewUrl = url,
                onConfirm = { chosenMode ->
                    if (chosenMode != null) LoyenPrefsStore.setImportConfirmMode(chosenMode)
                    pendingSubConfirm = null
                    commitSubscription(name, url)
                },
                onDismiss = { pendingSubConfirm = null },
            )
        }

        // Import single config link dialog (VLESS / VMess / Trojan / SS)
        if (showAddConfigDialog) {
            AlertDialog(
                onDismissRequest = { showAddConfigDialog = false },
                title = { Text(if (isPersian) "افزودن کانفیگ تکی" else "Import Config Link") },
                text = {
                    OutlinedTextField(
                        value = configLinkInput,
                        onValueChange = { configLinkInput = it },
                        label = { Text("vless://  vmess://  trojan://  ss://") },
                        maxLines = 4,
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val raw = configLinkInput.trim()
                        showAddConfigDialog = false
                        if (raw.isNotEmpty()) {
                            onAction(MainAction.ImportBatchConfig(raw))
                            dataTick += 1
                        }
                    }) { Text(if (isPersian) "افزودن" else "Import") }
                },
                dismissButton = {
                    TextButton(onClick = { showAddConfigDialog = false }) { Text(if (isPersian) "انصراف" else "Cancel") }
                },
            )
        }
    }
}
