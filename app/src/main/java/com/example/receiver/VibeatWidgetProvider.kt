package com.example.receiver

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.R

class VibeatWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.vibeat_widget)
            views.setTextViewText(R.id.widget_title, "Vibeat Music")
            views.setTextViewText(R.id.widget_artist, "Touch to launch")
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
