package com.textwidget.maker.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.textwidget.maker.data.WidgetRepository

class PinnedWidgetReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != WidgetRenderer.ACTION_WIDGET_PINNED) return
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val configId = intent.getStringExtra(WidgetRenderer.EXTRA_CONFIG_ID)
        val repo = WidgetRepository(context)
        repo.clearPendingPin()

        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && !configId.isNullOrBlank()) {
            repo.bindAppWidget(appWidgetId, configId)
            WidgetRenderer.updateSingleAppWidget(context, appWidgetId)
            Toast.makeText(context, "已发送到桌面", Toast.LENGTH_SHORT).show()
        }
    }
}
