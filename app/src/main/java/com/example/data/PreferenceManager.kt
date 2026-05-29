package com.example.data

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("gold_tracker_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LAST_PRICE = "last_price"
        private const val KEY_LAST_TIMESTAMP = "last_timestamp"
        private const val KEY_ALERTS_ENABLED = "alerts_enabled"
        private const val KEY_ALERT_PERCENT_THRESHOLD = "alert_percent_threshold"
        private const val KEY_ALERT_PRICE_ABOVE = "alert_price_above"
        private const val KEY_ALERT_PRICE_BELOW = "alert_price_below"
        private const val KEY_BASELINE_PRICE = "baseline_price"
        private const val KEY_UPDATE_INTERVAL_MINUTES = "update_interval_minutes"
    }

    var lastPrice: Long
        get() = prefs.getLong(KEY_LAST_PRICE, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_PRICE, value).apply()

    var lastTimestamp: String?
        get() = prefs.getString(KEY_LAST_TIMESTAMP, null)
        set(value) = prefs.edit().putString(KEY_LAST_TIMESTAMP, value).apply()

    var alertsEnabled: Boolean
        get() = prefs.getBoolean(KEY_ALERTS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_ALERTS_ENABLED, value).apply()

    var alertPercentThreshold: Float
        get() = prefs.getFloat(KEY_ALERT_PERCENT_THRESHOLD, 1.0f) // default to 1.0% change
        set(value) = prefs.edit().putFloat(KEY_ALERT_PERCENT_THRESHOLD, value).apply()

    var alertPriceAbove: Long
        get() = prefs.getLong(KEY_ALERT_PRICE_ABOVE, 0L)
        set(value) = prefs.edit().putLong(KEY_ALERT_PRICE_ABOVE, value).apply()

    var alertPriceBelow: Long
        get() = prefs.getLong(KEY_ALERT_PRICE_BELOW, 0L)
        set(value) = prefs.edit().putLong(KEY_ALERT_PRICE_BELOW, value).apply()

    var baselinePrice: Long
        get() = prefs.getLong(KEY_BASELINE_PRICE, 0L)
        set(value) = prefs.edit().putLong(KEY_BASELINE_PRICE, value).apply()

    var updateIntervalMinutes: Int
        get() = prefs.getInt(KEY_UPDATE_INTERVAL_MINUTES, 30) // default 30 minutes background refresh
        set(value) = prefs.edit().putInt(KEY_UPDATE_INTERVAL_MINUTES, value).apply()

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
