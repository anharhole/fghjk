package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CustomerLocation
import com.example.model.KeralaLocations
import com.example.model.LocationSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kera_local_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LOC_LABEL = stringPreferencesKey("loc_label")
        val LOC_LOCALITY = stringPreferencesKey("loc_locality")
        val LOC_DISTRICT = stringPreferencesKey("loc_district")
        val LOC_PIN = stringPreferencesKey("loc_pin")
        val LOC_LAT = doublePreferencesKey("loc_lat")
        val LOC_LNG = doublePreferencesKey("loc_lng")
        val LOC_SOURCE = stringPreferencesKey("loc_source")
        val RADIUS_KM = intPreferencesKey("radius_km")
        val ACCESSIBILITY_MODE = booleanPreferencesKey("accessibility_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val customerLocation: Flow<CustomerLocation> = context.dataStore.data.map { prefs ->
        val defaultLoc = KeralaLocations.defaultCustomerLocation
        val lat = prefs[Keys.LOC_LAT]
        val lng = prefs[Keys.LOC_LNG]
        if (lat == null || lng == null) {
            defaultLoc
        } else {
            val sourceName = prefs[Keys.LOC_SOURCE] ?: LocationSource.MANUAL.name
            CustomerLocation(
                label = prefs[Keys.LOC_LABEL] ?: defaultLoc.label,
                locality = prefs[Keys.LOC_LOCALITY] ?: defaultLoc.locality,
                district = prefs[Keys.LOC_DISTRICT] ?: defaultLoc.district,
                pinCode = prefs[Keys.LOC_PIN] ?: defaultLoc.pinCode,
                latitude = lat,
                longitude = lng,
                source = LocationSource.entries.firstOrNull { it.name == sourceName } ?: LocationSource.MANUAL
            )
        }
    }

    val radiusKm: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.RADIUS_KM] ?: 15
    }

    val accessibilityMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACCESSIBILITY_MODE] ?: false
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    suspend fun setCustomerLocation(location: CustomerLocation) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOC_LABEL] = location.label
            prefs[Keys.LOC_LOCALITY] = location.locality
            prefs[Keys.LOC_DISTRICT] = location.district
            prefs[Keys.LOC_PIN] = location.pinCode
            prefs[Keys.LOC_LAT] = location.latitude
            prefs[Keys.LOC_LNG] = location.longitude
            prefs[Keys.LOC_SOURCE] = location.source.name
        }
    }

    suspend fun setRadiusKm(km: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RADIUS_KM] = km
        }
    }

    suspend fun setAccessibilityMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESSIBILITY_MODE] = enabled
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }
}
