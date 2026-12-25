package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.quickoggDataStore: DataStore<Preferences> by preferencesDataStore(name = "quickogg_prefs")

class QuickoggPreferences(private val context: Context) {
    private object Keys {
        val CART = stringPreferencesKey("qg_cart")
        val TRIP = stringPreferencesKey("qg_trip")
        val PROFILE = stringPreferencesKey("qg_profile")
    }

    val cartFlow: Flow<CartState> = context.quickoggDataStore.data.map { prefs ->
        decodeCart(prefs[Keys.CART])
    }

    val tripFlow: Flow<TripInfo> = context.quickoggDataStore.data.map { prefs ->
        decodeTrip(prefs[Keys.TRIP])
    }

    val profileFlow: Flow<CustomerProfile> = context.quickoggDataStore.data.map { prefs ->
        decodeProfile(prefs[Keys.PROFILE])
    }

    suspend fun saveCart(cart: CartState) {
        val obj = JSONObject().apply {
            put("rid", cart.restaurantId ?: "")
            val linesObj = JSONObject()
            cart.lines.forEach { (id, qty) -> if (qty > 0) linesObj.put(id, qty) }
            put("lines", linesObj)
        }
        context.quickoggDataStore.edit { it[Keys.CART] = obj.toString() }
    }

    suspend fun saveTrip(trip: TripInfo) {
        val obj = JSONObject().apply {
            put("routeId", trip.routeId)
            put("busName", trip.busName)
            put("stop", trip.stop)
            put("arriveAtMillis", trip.arriveAtMillis)
        }
        context.quickoggDataStore.edit { it[Keys.TRIP] = obj.toString() }
    }

    suspend fun saveProfile(profile: CustomerProfile) {
        val obj = JSONObject().apply {
            put("name", profile.name)
            put("phone", profile.phone)
            put("busName", profile.busName)
        }
        context.quickoggDataStore.edit { it[Keys.PROFILE] = obj.toString() }
    }

    private fun decodeCart(raw: String?): CartState {
        if (raw.isNullOrBlank()) return CartState()
        return runCatching {
            val obj = JSONObject(raw)
            val rid = obj.optString("rid").takeIf { it.isNotBlank() }
            val linesObj = obj.optJSONObject("lines") ?: JSONObject()
            val lines = mutableMapOf<String, Int>()
            val keys = linesObj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val qty = linesObj.optInt(id, 0)
                if (qty > 0 && QuickoggCatalog.foodById(id) != null) {
                    lines[id] = qty
                }
            }
            if (lines.isEmpty()) CartState() else CartState(rid, lines)
        }.getOrDefault(CartState())
    }

    private fun decodeTrip(raw: String?): TripInfo {
        if (raw.isNullOrBlank()) return TripInfo()
        return runCatching {
            val obj = JSONObject(raw)
            TripInfo(
                routeId = obj.optString("routeId", "raxaul-patna").ifBlank { "raxaul-patna" },
                busName = obj.optString("busName", ""),
                stop = obj.optString("stop", ""),
                arriveAtMillis = obj.optLong("arriveAtMillis", 0L),
            )
        }.getOrDefault(TripInfo())
    }

    private fun decodeProfile(raw: String?): CustomerProfile {
        if (raw.isNullOrBlank()) return CustomerProfile()
        return runCatching {
            val obj = JSONObject(raw)
            CustomerProfile(
                name = obj.optString("name", ""),
                phone = obj.optString("phone", ""),
                busName = obj.optString("busName", ""),
            )
        }.getOrDefault(CustomerProfile())
    }
}
