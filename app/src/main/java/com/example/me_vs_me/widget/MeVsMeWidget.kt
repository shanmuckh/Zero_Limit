package com.example.me_vs_me.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews
import com.example.me_vs_me.MainActivity
import com.example.me_vs_me.R
import com.example.me_vs_me.data.database.AppDatabase
import com.example.me_vs_me.data.repository.TaskRepository
import kotlinx.coroutines.runBlocking

class MeVsMeWidget : AppWidgetProvider() {

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, MeVsMeWidget::class.java))
            ids.forEach { updateAppWidget(context, manager, it) }
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val db = AppDatabase.getInstance(context)
            val repo = TaskRepository(db.taskDao(), db.taskLogDao())
            val stats = runBlocking { repo.getTodayStats() }

            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)

            // Determine which layout to use based on size
            // 4x2 is typically > 250dp width and > 110dp height
            val isLarge = minWidth >= 200 && minHeight >= 100

            val layoutId = if (isLarge) R.layout.widget_large else R.layout.widget_small
            val views = RemoteViews(context.packageName, layoutId)

            if (isLarge) {
                views.setTextViewText(R.id.widget_tasks_remaining, "${stats.incomplete} tasks left")
                views.setTextViewText(R.id.widget_streak, "Streak: ${stats.streak}")
                // In a real app, we'd render a mini-graph to a Bitmap here.
                // For now, it shows the background placeholder.
            } else {
                views.setTextViewText(R.id.widget_streak, stats.streak.toString())
            }

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        updateAppWidget(context, appWidgetManager, appWidgetId)
    }
}
