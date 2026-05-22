package upch.bpaolo.airport_movil_pc4.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import upch.bpaolo.airport_movil_pc4.db.AirportDao
import upch.bpaolo.airport_movil_pc4.db.FavoriteRouteDao
import upch.bpaolo.airport_movil_pc4.db.FlightDao
import upch.bpaolo.airport_movil_pc4.model.Airport
import upch.bpaolo.airport_movil_pc4.model.FavoriteRoute
import upch.bpaolo.airport_movil_pc4.model.FavoriteRouteInfo
import upch.bpaolo.airport_movil_pc4.model.Flight

class Repository(
    private val aeropuertoDao: AirportDao,
    private val vueloDao: FlightDao,
    private val rutaFavoritaDao: FavoriteRouteDao
) {
    fun buscarAeropuertos(consulta: String): Flow<List<Airport>> {
        if (consulta.isBlank()) return flowOf(emptyList())
        return aeropuertoDao.buscarAeropuertos(consulta.trim())
    }

    fun obtenerVuelosDesde(codigoSalida: String): Flow<List<Flight>> {
        return vueloDao.obtenerVuelosDesde(codigoSalida)
    }

    fun obtenerRutasFavoritas(): Flow<List<FavoriteRouteInfo>> {
        return rutaFavoritaDao.obtenerRutasFavoritas()
    }

    suspend fun alternarFavorita(codigoSalida: String, codigoDestino: String) {
        val esFavorita = rutaFavoritaDao.esFavorita(codigoSalida, codigoDestino)
        if (esFavorita) {
            rutaFavoritaDao.eliminarFavorita(codigoSalida, codigoDestino)
        } else {
            rutaFavoritaDao.insertarFavorita(
                FavoriteRoute(
                    codigoSalida = codigoSalida,
                    codigoDestino = codigoDestino
                )
            )
        }
    }
}
