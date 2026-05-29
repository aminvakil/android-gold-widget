package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GoldApiService
import com.example.data.PreferenceManager
import com.example.receiver.GoldUpdateReceiver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState {
    object Loading : UiState
    data class Success(
        val priceInRials: Long,
        val timestamp: String,
        val alertsEnabled: Boolean,
        val alertPercent: Float,
        val priceAbove: Long,
        val priceBelow: Long
    ) : UiState
    data class Error(val message: String) : UiState
}

class GoldViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val prefs = PreferenceManager(context)
    private val api = GoldApiService.create()

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadData()
        // Ensure standard periodic background schedule is running if widgets are active
        GoldUpdateReceiver.scheduleUpdates(context, 30)
    }

    fun loadData() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val response = api.getGoldPrice(history = false)
                val priceDetails = response.price
                if (priceDetails != null) {
                    val newPrice = priceDetails.priceInRials
                    // Cache the new price immediately
                    prefs.lastPrice = newPrice
                    prefs.lastTimestamp = priceDetails.timestamp

                    // Emit success state
                    _uiState.value = UiState.Success(
                        priceInRials = newPrice,
                        timestamp = priceDetails.timestamp,
                        alertsEnabled = prefs.alertsEnabled,
                        alertPercent = prefs.alertPercentThreshold,
                        priceAbove = prefs.alertPriceAbove,
                        priceBelow = prefs.alertPriceBelow
                    )

                    // Inform any home widget immediately
                    notifyWidgetsOfUpdate()
                } else {
                    // Fall back to cached if API returned empty
                    if (prefs.lastPrice > 0) {
                        loadFromCache()
                    } else {
                        _uiState.value = UiState.Error("اطلاعاتی از سرور دریافت نشد.")
                    }
                }
            } catch (e: Exception) {
                // Fall back to cached on failure
                if (prefs.lastPrice > 0) {
                    loadFromCache()
                } else {
                    _uiState.value = UiState.Error("خطا در اتصال به شبکه یا دریافت داده: " + (e.message ?: "نامشخص"))
                }
            }
        }
    }

    private fun loadFromCache() {
        _uiState.value = UiState.Success(
            priceInRials = prefs.lastPrice,
            timestamp = prefs.lastTimestamp ?: "",
            alertsEnabled = prefs.alertsEnabled,
            alertPercent = prefs.alertPercentThreshold,
            priceAbove = prefs.alertPriceAbove,
            priceBelow = prefs.alertPriceBelow
        )
    }

    fun setAlertsEnabled(enabled: Boolean) {
        prefs.alertsEnabled = enabled
        refreshSuccessState()
        if (enabled) {
            GoldUpdateReceiver.scheduleUpdates(context, 30)
        } else {
            // We can optionally keep scheduling, but disable alerts internally
        }
    }

    fun setAlertPercent(percent: Float) {
        prefs.alertPercentThreshold = percent
        refreshSuccessState()
    }

    fun setPriceAboveLimit(limit: Long) {
        prefs.alertPriceAbove = limit
        refreshSuccessState()
    }

    fun setPriceBelowLimit(limit: Long) {
        prefs.alertPriceBelow = limit
        refreshSuccessState()
    }

    private fun refreshSuccessState() {
        val currentState = _uiState.value
        if (currentState is UiState.Success) {
            _uiState.value = currentState.copy(
                alertsEnabled = prefs.alertsEnabled,
                alertPercent = prefs.alertPercentThreshold,
                priceAbove = prefs.alertPriceAbove,
                priceBelow = prefs.alertPriceBelow
            )
        }
    }

    private fun notifyWidgetsOfUpdate() {
        val intent = Intent(context, GoldUpdateReceiver::class.java).apply {
            action = GoldUpdateReceiver.ACTION_UPDATE_GOLD
        }
        context.sendBroadcast(intent)
    }
}
