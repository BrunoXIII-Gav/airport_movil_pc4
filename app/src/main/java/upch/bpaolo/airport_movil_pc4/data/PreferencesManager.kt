package upch.bpaolo.airport_movil_pc4.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "flight_search_preferences")

class PreferencesManager(private val context: Context) {
    private val claveTextoBusqueda = stringPreferencesKey("search_text")

    val textoBusquedaGuardado: Flow<String> = context.dataStore.data.map { preferencias ->
        preferencias[claveTextoBusqueda] ?: ""
    }

    suspend fun guardarTextoBusqueda(texto: String) {
        context.dataStore.edit { preferencias ->
            preferencias[claveTextoBusqueda] = texto
        }
    }
}
