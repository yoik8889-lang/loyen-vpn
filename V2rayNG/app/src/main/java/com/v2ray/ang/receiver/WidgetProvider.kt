package com.v2ray.ang.receiver

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.core.CoreServiceManager
import com.v2ray.ang.core.LauncherManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.ui.mobile.main.MainActivity

class WidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        updateWidgetBackground(context, appWidgetManager, appWidgetIds, CoreServiceManager.isRunning())
    }

    private fun updateWidgetBackground(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        isRunning: Boolean,
    ) {
        val remoteViews = RemoteViews(context.packageName, R.layout.widget_switch)

        // Toggle connect / disconnect button
        val toggleIntent = Intent(context, WidgetProvider::class.java).apply {
            action = AppConfig.BROADCAST_ACTION_WIDGET_CLICK
        }
        val togglePending = PendingIntent.getBroadcast(
            context,
            R.id.layout_switch,
            toggleIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        remoteViews.setOnClickPendingIntent(R.id.layout_switch, togglePending)

        // Tap card body / logo to open LOYEN VPN
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            R.id.layout_open_app,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        remoteViews.setOnClickPendingIntent(R.id.layout_open_app, openPending)

        val selectedName = runCatching {
            val guid = MmkvManager.getSelectServer().orEmpty()
            MmkvManager.decodeServerConfig(guid)?.remarks?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: "LOYEN VPN"

        val isPersian = context.resources.configuration.locales.let {
            !it.isEmpty && (it[0].language == "fa" || it[0].language == "ar" || it[0].language == "ps")
        }

        if (isRunning) {
            remoteViews.setTextViewText(R.id.text_status, if (isPersian) "LOYEN • متصل" else "LOYEN • Connected")
            remoteViews.setTextViewText(R.id.text_server, selectedName)
            remoteViews.setInt(R.id.image_switch, "setImageResource", R.drawable.ic_stop_24dp)
            remoteViews.setInt(R.id.layout_background, "setBackgroundResource", R.drawable.ic_rounded_corner_active)
            remoteViews.setInt(R.id.layout_switch, "setBackgroundResource", R.drawable.ic_rounded_corner_active)
        } else {
            remoteViews.setTextViewText(R.id.text_status, if (isPersian) "LOYEN • قطع" else "LOYEN • Ready")
            remoteViews.setTextViewText(R.id.text_server, selectedName)
            remoteViews.setInt(R.id.image_switch, "setImageResource", R.drawable.ic_play_24dp)
            remoteViews.setInt(R.id.layout_background, "setBackgroundResource", R.drawable.ic_rounded_corner_inactive)
            remoteViews.setInt(R.id.layout_switch, "setBackgroundResource", R.drawable.ic_rounded_corner_inactive)
        }

        for (appWidgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(appWidgetId, remoteViews)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (AppConfig.BROADCAST_ACTION_WIDGET_CLICK == intent.action) {
            if (CoreServiceManager.isRunning()) {
                LauncherManager.stopService(context)
            } else {
                LauncherManager.startServiceFromToggle(context)
            }
        } else if (AppConfig.BROADCAST_ACTION_ACTIVITY == intent.action) {
            AppWidgetManager.getInstance(context)?.let { manager ->
                val ids = manager.getAppWidgetIds(ComponentName(context, WidgetProvider::class.java))
                when (intent.getIntExtra("key", 0)) {
                    AppConfig.MSG_STATE_RUNNING, AppConfig.MSG_STATE_START_SUCCESS ->
                        updateWidgetBackground(context, manager, ids, true)

                    AppConfig.MSG_STATE_NOT_RUNNING, AppConfig.MSG_STATE_START_FAILURE, AppConfig.MSG_STATE_STOP_SUCCESS ->
                        updateWidgetBackground(context, manager, ids, false)
                }
            }
        }
    }
}
