package app.wandice

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import app.wandice.places.LocationNotice
import kotlinx.coroutines.flow.first

private val Context.store by preferencesDataStore("settings")
private val locationAnswered = booleanPreferencesKey("location_answered")

/** What the app remembers between starts, on this phone only. */
class Settings(
    private val context: Context,
) : LocationNotice {
    override suspend fun wasAnswered(): Boolean = context.store.data.first()[locationAnswered] ?: false

    override suspend fun markAnswered() {
        context.store.edit { it[locationAnswered] = true }
    }
}
