package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.receiver.GoldUpdateReceiver

class GoldWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        Log.d("GoldWidgetProvider", "Widget onUpdate called for ${appWidgetIds.size} widgets")
        
        // Broadcast the update event to fetch the network price and populate the widget remote views immediately
        val updateIntent = Intent(context, GoldUpdateReceiver::class.java).apply {
            action = GoldUpdateReceiver.ACTION_UPDATE_GOLD
        }
        context.sendBroadcast(updateIntent)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Log.d("GoldWidgetProvider", "First widget created. Initiating background schedules.")
        // Schedule background updates (every 30 minutes)
        GoldUpdateReceiver.scheduleUpdates(context, 30)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        Log.d("GoldWidgetProvider", "Last widget deleted. Disabling background updates.")
        // Save battery by turning off updates if the user doesn't have widgets active anymore
        GoldUpdateReceiver.cancelUpdates(context)
    }
}
