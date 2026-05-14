package com.ksheerasagara.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class FarmSettings(
    val farmName: String = "",
    val ownerName: String = "",
    val phoneNumber: String = "",
    val milkPrice: Double = 42.0
)

@Singleton
class PreferencesRepository @Inject constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("farm_settings", Context.MODE_PRIVATE)

    private val _settingsFlow = MutableStateFlow(loadSettings())
    val settingsFlow: Flow<FarmSettings> = _settingsFlow

    fun getSettings(): FarmSettings = FarmSettings(
        farmName = prefs.getString("farm_name", "") ?: "",
        ownerName = prefs.getString("owner_name", "") ?: "",
        phoneNumber = prefs.getString("phone_number", "") ?: "",
        milkPrice = prefs.getFloat("milk_price", 42f).toDouble()
    )

    fun saveFarmName(name: String) {
        prefs.edit().putString("farm_name", name).apply()
        updateSettings()
    }

    fun saveOwnerName(name: String) {
        prefs.edit().putString("owner_name", name).apply()
        updateSettings()
    }

    fun savePhoneNumber(phone: String) {
        prefs.edit().putString("phone_number", phone).apply()
        updateSettings()
    }

    fun saveMilkPrice(price: Double) {
        prefs.edit().putFloat("milk_price", price.toFloat()).apply()
        updateSettings()
    }

    fun getMilkPrice(): Double = prefs.getFloat("milk_price", 42f).toDouble()

    private fun loadSettings(): FarmSettings = FarmSettings(
        farmName = prefs.getString("farm_name", "") ?: "",
        ownerName = prefs.getString("owner_name", "") ?: "",
        phoneNumber = prefs.getString("phone_number", "") ?: "",
        milkPrice = prefs.getFloat("milk_price", 42f).toDouble()
    )

    private fun updateSettings() {
        _settingsFlow.value = loadSettings()
    }
}

