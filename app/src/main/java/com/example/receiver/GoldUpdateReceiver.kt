package com.example.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.api.GoldApiService
import com.example.data.PreferenceManager
import com.example.notification.NotificationHelper
import com.example.util.GoldFormatter
import com.example.widget.GoldWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

class GoldUpdateReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_UPDATE_GOLD = "com.example.receiver.ACTION_UPDATE_GOLD"
        private const val TAG = "GoldUpdateReceiver"

        fun scheduleUpdates(context: Context, intervalMinutes: Int) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, GoldUpdateReceiver::class.java).apply {
                action = ACTION_UPDATE_GOLD
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val intervalMillis = intervalMinutes * 60 * 1000L
            val triggerAt = System.currentTimeMillis() + intervalMillis
            
            // Re-schedule cleanly
            alarmManager.cancel(pendingIntent)
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                intervalMillis,
                pendingIntent
            )
            Log.d(TAG, "Scheduled repeating updates every $intervalMinutes minutes")
        }

        fun cancelUpdates(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, GoldUpdateReceiver::class.java).apply {
                action = ACTION_UPDATE_GOLD
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
            Log.d(TAG, "Cancelled slated periodic update schedule")
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_UPDATE_GOLD || intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    Log.d(TAG, "Background update triggered by broadcast action: ${intent.action}")
                    val prefs = PreferenceManager(context)
                    val api = GoldApiService.create()
                    
                    val response = api.getGoldPrice(history = false)
                    val priceDetails = response.price
                    
                    if (priceDetails != null) {
                        val newPrice = priceDetails.priceInRials
                        val oldPrice = prefs.lastPrice
                        
                        Log.d(TAG, "Fetched success. Old: $oldPrice, New: $newPrice")
                        
                        // Check alerts if we have a valid previous price
                        if (oldPrice > 0L && prefs.alertsEnabled) {
                            checkPriceAlertRules(context, prefs, oldPrice, newPrice)
                        }
                        
                        // Update cache
                        prefs.lastPrice = newPrice
                        prefs.lastTimestamp = priceDetails.timestamp
                        
                        // Update launcher widgets
                        updateWidgets(context, newPrice, priceDetails.timestamp)
                    } else {
                        Log.e(TAG, "Received null price from service")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed updating gold parameters in background channel", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private fun checkPriceAlertRules(
        context: Context,
        prefs: PreferenceManager,
        oldPrice: Long,
        newPrice: Long
    ) {
        val helper = NotificationHelper(context)
        val oldToman = GoldFormatter.rialToTomanValue(oldPrice)
        val newToman = GoldFormatter.rialToTomanValue(newPrice)
        
        // 1. Check Sudden change threshold (percentage)
        val percentChange = (abs(newPrice - oldPrice).toDouble() / oldPrice) * 100.0
        if (percentChange >= prefs.alertPercentThreshold) {
            val direction = if (newPrice > oldPrice) "صعود" else "سقوط"
            val changeSign = if (newPrice > oldPrice) "📈 +" else "📉 -"
            val title = "تغییر ناگهانی قیمت طلا ($direction)"
            val formattedPercentage = "%.2f".format(Locale.US, percentChange)
            val rawMsg = "قیمت طلا با %s%s٪ تغییر، به %s رسید.".format(
                changeSign,
                formattedPercentage,
                GoldFormatter.formatTomans(newPrice)
            )
            helper.showPriceAlert(title, GoldFormatter.toPersianDigits(rawMsg))
        }

        // 2. Check Price Limit Above
        val limitAbove = prefs.alertPriceAbove
        if (limitAbove > 0L) {
            val limitAboveToman = GoldFormatter.rialToTomanValue(limitAbove)
            if (oldToman < limitAboveToman && newToman >= limitAboveToman) {
                val title = "🔔 هشدار افزایش قیمت طلا"
                val rawMsg = "قیمت طلا از مرز تفکیک شده %s عبور کرد و به %s رسید.".format(
                    GoldFormatter.formatTomans(limitAbove),
                    GoldFormatter.formatTomans(newPrice)
                )
                helper.showPriceAlert(title, GoldFormatter.toPersianDigits(rawMsg))
            }
        }

        // 3. Check Price Limit Below
        val limitBelow = prefs.alertPriceBelow
        if (limitBelow > 0L) {
            val limitBelowToman = GoldFormatter.rialToTomanValue(limitBelow)
            if (oldToman > limitBelowToman && newToman <= limitBelowToman) {
                val title = "🔔 هشدار کاهش قیمت طلا"
                val rawMsg = "قیمت طلا از سد تعیین شده %s پایین‌تر آمد و به %s رسید.".format(
                    GoldFormatter.formatTomans(limitBelow),
                    GoldFormatter.formatTomans(newPrice)
                )
                helper.showPriceAlert(title, GoldFormatter.toPersianDigits(rawMsg))
            }
        }
    }

    private fun updateWidgets(context: Context, price: Long, timestamp: String) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val widgetProvider = ComponentName(context, GoldWidgetProvider::class.java)
        val widgetIds = appWidgetManager.getAppWidgetIds(widgetProvider)

        val romanTime = GoldFormatter.parseAndFormatTimestamp(timestamp)
        val tomanFormatted = GoldFormatter.formatTomans(price)

        for (id in widgetIds) {
            val views = RemoteViews(context.packageName, R.layout.gold_widget).apply {
                setTextViewText(R.id.widget_toman_price, tomanFormatted)
                setTextViewText(R.id.widget_update_time, "بروزرسانی: $romanTime")
                
                // Add click behavior on refresh button
                val refreshIntent = Intent(context, GoldUpdateReceiver::class.java).apply {
                    action = ACTION_UPDATE_GOLD
                }
                val pendingRefresh = PendingIntent.getBroadcast(
                    context,
                    id,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_refresh_btn, pendingRefresh)

                // Add click behavior on widget background to open app
                val appIntent = Intent(context, MainActivity::class.java)
                val pendingApp = PendingIntent.getActivity(
                    context,
                    id,
                    appIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_container, pendingApp)
            }
            appWidgetManager.updateAppWidget(id, views)
        }
        Log.d(TAG, "Sent update remote layout structure to ${widgetIds.size} widgets")
    }
}
