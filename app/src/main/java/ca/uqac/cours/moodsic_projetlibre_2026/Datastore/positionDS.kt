package ca.uqac.cours.moodsic_projetlibre_2026.Datastore

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map


val Context.dataStore by preferencesDataStore(name = "position")

class positionDS {

    val LONGITUDE_KEY  = doublePreferencesKey("longitude")
    val LATITUDE_KEY  = doublePreferencesKey("latitude")


    suspend fun savePosition(context: Context, longitude: Double, latitude: Double) {
        context.dataStore.edit { prefs ->
            prefs[LONGITUDE_KEY] = longitude
            prefs[LATITUDE_KEY] = latitude
        }
    }

    suspend fun getPosition(context: Context): Pair<Double, Double>? {
        val prefs = context.dataStore.data.first()
        val lon = prefs[LONGITUDE_KEY]
        val lat = prefs[LATITUDE_KEY]
        return if (lon != null && lat != null) Pair(lon, lat) else null
    }

}
