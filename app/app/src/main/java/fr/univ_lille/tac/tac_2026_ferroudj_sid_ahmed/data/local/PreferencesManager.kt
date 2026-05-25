package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Création d'un datastore singleton
private val Context.dataStore by preferencesDataStore(name = "user_settings")

class PreferencesManager(private val context: Context) {

    // Clé
    private val SORT_ORDER_KEY = stringPreferencesKey("sort_order")

    // Read
    val sortOrderFlow: Flow<SortOrder> = context.dataStore.data
        .map { preferences ->
            val sortString = preferences[SORT_ORDER_KEY] ?: SortOrder.DEFAULT.name
            try {
                SortOrder.valueOf(sortString)
            } catch (e: Exception) {
                SortOrder.DEFAULT
            }
        }

    // Write
    suspend fun saveSortOrder(order: SortOrder) {
        context.dataStore.edit { preferences ->
            preferences[SORT_ORDER_KEY] = order.name
        }
    }
}