package com.omniremote.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.omniremote.app.R
import com.omniremote.app.data.RemoteSender
import com.omniremote.app.data.Target

/** Home-screen widget with a Power button for the TV and for the d2h box. */
class RemoteWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_remote)
            views.setOnClickPendingIntent(R.id.widget_tv_power, powerIntent(context, 1, Target.TV))
            views.setOnClickPendingIntent(R.id.widget_stb_power, powerIntent(context, 2, Target.STB))
            appWidgetManager.updateAppWidget(id, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_POWER) {
            val target = Target.fromKey(intent.getStringExtra(EXTRA_TARGET)) ?: return
            RemoteSender.sendPower(context, target)
        }
    }

    private fun powerIntent(context: Context, requestCode: Int, target: Target): PendingIntent {
        val intent = Intent(context, RemoteWidgetProvider::class.java)
            .setAction(ACTION_POWER)
            .putExtra(EXTRA_TARGET, target.key)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        private const val ACTION_POWER = "com.omniremote.app.WIDGET_POWER"
        private const val EXTRA_TARGET = "target"
    }
}
