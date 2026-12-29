package app.wandice

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import app.wandice.places.Memory
import kotlinx.coroutines.flow.first

private val Context.store by preferencesDataStore("settings")
private val answered = booleanPreferencesKey("location_answered")
private val range = doublePreferencesKey("range_metres")

/** What the app remembers between starts, on this phone only. */
class Settings(
    private val context: Context,
) : Memory {
    override suspend fun locationAnswered(): Boolean = context.store.data.first()[answered] ?: false

    override suspend fun rememberLocationAnswered() {
        context.store.edit { it[answered] = true }
    }

    override suspend fun range(): Double? = context.store.data.first()[range]

    override suspend fun rememberRange(metres: Double) {
        context.store.edit { it[range] = metres }
    }
}
