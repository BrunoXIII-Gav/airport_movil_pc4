package upch.bpaolo.airport_movil_pc4.db

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import upch.bpaolo.airport_movil_pc4.model.Airport

@Dao
interface AirportDao {
    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE :consulta || '%'
           OR name LIKE '%' || :consulta || '%'
        ORDER BY passengers DESC
        LIMIT 10
        """
    )
    fun buscarAeropuertos(consulta: String): Flow<List<Airport>>

    @Query("SELECT * FROM airport WHERE iata_code = :codigoIata LIMIT 1")
    suspend fun obtenerAeropuertoPorCodigo(codigoIata: String): Airport?
}
