package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("moneyflow_settings", Context.MODE_PRIVATE)

    // Flows for quick, reactive UI observation
    private val _theme = MutableStateFlow(getThemePreference())
    val theme: StateFlow<String> = _theme

    private val _defaultCurrency = MutableStateFlow(getDefaultCurrencyPreference())
    val defaultCurrency: StateFlow<String> = _defaultCurrency

    private val _exchangeRate = MutableStateFlow(getExchangeRatePreference())
    val exchangeRate: StateFlow<Double> = _exchangeRate

    private val _isAdMobEnabled = MutableStateFlow(getAdMobEnabledPreference())
    val isAdMobEnabled: StateFlow<Boolean> = _isAdMobEnabled

    // Theme values: "SYSTEM", "LIGHT", "DARK"
    fun getThemePreference(): String {
        return prefs.getString("theme", "SYSTEM") ?: "SYSTEM"
    }

    fun setThemePreference(theme: String) {
        prefs.edit().putString("theme", theme).apply()
        _theme.value = theme
    }

    // Default currency: "USD" or "CDF"
    fun getDefaultCurrencyPreference(): String {
        return prefs.getString("default_currency", "USD") ?: "USD"
    }

    fun setDefaultCurrencyPreference(currency: String) {
        prefs.edit().putString("default_currency", currency).apply()
        _defaultCurrency.value = currency
    }

    // Exchange rate conversion: 1 USD = X CDF (DRC default is around 2800.0)
    fun getExchangeRatePreference(): Double {
        return prefs.getFloat("exchange_rate", 2800.0f).toDouble()
    }

    fun setExchangeRatePreference(rate: Double) {
        prefs.edit().putFloat("exchange_rate", rate.toFloat()).apply()
        _exchangeRate.value = rate
    }

    // AdMob simulated status
    fun getAdMobEnabledPreference(): Boolean {
        return prefs.getBoolean("admob_enabled", true)
    }

    fun setAdMobEnabledPreference(enabled: Boolean) {
        prefs.edit().putBoolean("admob_enabled", enabled).apply()
        _isAdMobEnabled.value = enabled
    }
}
