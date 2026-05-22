package upch.bpaolo.airport_movil_pc4.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import upch.bpaolo.airport_movil_pc4.data.PreferencesManager
import upch.bpaolo.airport_movil_pc4.data.Repository
import upch.bpaolo.airport_movil_pc4.model.Airport
import upch.bpaolo.airport_movil_pc4.model.FavoriteRouteInfo
import upch.bpaolo.airport_movil_pc4.model.Flight

class FlightSearchViewModel(
    private val repositorio: Repository,
    private val gestorPreferencias: PreferencesManager
) : ViewModel() {
    private val _consulta = MutableStateFlow("")
    val consulta: StateFlow<String> = _consulta

    private val _codigoSalidaSeleccionado = MutableStateFlow<String?>(null)
    val codigoSalidaSeleccionado: StateFlow<String?> = _codigoSalidaSeleccionado

    val sugerencias: StateFlow<List<Airport>> = _consulta
        .flatMapLatest { repositorio.buscarAeropuertos(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    val vuelos: StateFlow<List<Flight>> = _codigoSalidaSeleccionado
        .flatMapLatest { codigoSalida ->
            if (codigoSalida == null) kotlinx.coroutines.flow.flowOf(emptyList())
            else repositorio.obtenerVuelosDesde(codigoSalida)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    val rutasFavoritas: StateFlow<List<FavoriteRouteInfo>> = repositorio.obtenerRutasFavoritas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    init {
        viewModelScope.launch {
            gestorPreferencias.textoBusquedaGuardado.collect { textoGuardado ->
                if (_consulta.value.isEmpty()) {
                    _consulta.value = textoGuardado
                }
            }
        }
    }


    fun cambiarConsulta(texto: String) {
        _consulta.value = texto
        _codigoSalidaSeleccionado.value = null
        viewModelScope.launch {
            gestorPreferencias.guardarTextoBusqueda(texto)
        }
    }


    fun seleccionarAeropuerto(aeropuerto: Airport) {
        _consulta.value = aeropuerto.codigoIata
        _codigoSalidaSeleccionado.value = aeropuerto.codigoIata
        viewModelScope.launch {
            gestorPreferencias.guardarTextoBusqueda(aeropuerto.codigoIata)
        }
    }


    fun alternarFavorita(codigoSalida: String, codigoDestino: String) {
        viewModelScope.launch {
            repositorio.alternarFavorita(codigoSalida, codigoDestino)
        }
    }
}

class FlightSearchViewModelFactory(
    private val repositorio: Repository,
    private val gestorPreferencias: PreferencesManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FlightSearchViewModel(repositorio, gestorPreferencias) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
