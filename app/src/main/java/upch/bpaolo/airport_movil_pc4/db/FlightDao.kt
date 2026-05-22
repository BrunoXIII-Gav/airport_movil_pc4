package upch.bpaolo.airport_movil_pc4.db

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import upch.bpaolo.airport_movil_pc4.model.Flight

@Dao
interface FlightDao {
    @Query(
        """
        SELECT :codigoSalida AS departure_code,
               airport.iata_code AS destination_code,
               airport.name AS destination_name
        FROM airport
        WHERE airport.iata_code != :codigoSalida
        ORDER BY airport.passengers DESC
        """
    )
    fun obtenerVuelosDesde(codigoSalida: String): Flow<List<Flight>>
}
