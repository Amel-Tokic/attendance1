package ba.untz.attendance1

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// PREDVIDI a) Izaberem Index, potpuno zatvorim aplikaciju i opet je otvorim: Index je i dalje
//   izabran i lista je sortirana po indeksu, jer se izbor upisao u DataStore (fajl na disku).
// PREDVIDI b) Storage -> Clear storage briše i bazu i DataStore. Bez interneta: sortiranje se vrati
//   na Name, piše "Never synced", lista je prazna sa porukom "No saved students yet. Connect to
//   the internet and tap Refresh." i crvenom porukom "Offline...".
// Device Explorer /data/data/ba.untz.attendance1/: baza je u databases/attendance.db,
//   a DataStore u files/datastore/settings.preferences_pb.

// Jedan DataStore za cijelu aplikaciju: OBAVEZNO na vrhu fajla, van klase
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class SortOrder { NAME, INDEX }

data class Settings(
    val sort: SortOrder = SortOrder.NAME,
    val lastSync: Long? = null
)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private val sortKey = stringPreferencesKey("sort")
    private val lastSyncKey = longPreferencesKey("last_sync")

    // Nepoznata ili prazna vrijednost -> SortOrder.NAME
    val settings: Flow<Settings> = dataStore.data.map { prefs ->
        Settings(
            sort = SortOrder.entries.firstOrNull { it.name == prefs[sortKey] } ?: SortOrder.NAME,
            lastSync = prefs[lastSyncKey]
        )
    }

    suspend fun setSort(sort: SortOrder) {
        dataStore.edit { it[sortKey] = sort.name }
    }

    suspend fun setLastSync(time: Long) {
        dataStore.edit { it[lastSyncKey] = time }
    }
}