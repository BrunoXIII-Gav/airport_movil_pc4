package upch.bpaolo.airport_movil_pc4.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import upch.bpaolo.airport_movil_pc4.model.FavoriteRoute
import upch.bpaolo.airport_movil_pc4.model.FavoriteRouteInfo

@Dao
interface FavoriteRouteDao {
    @Query(
        """
        SELECT favorite.id,
               favorite.departure_code,
               favorite.destination_code,
               dep.name AS departure_name,
               dest.name AS destination_name
        FROM favorite
        INNER JOIN airport AS dep ON dep.iata_code = favorite.departure_code
        INNER JOIN airport AS dest ON dest.iata_code = favorite.destination_code
        ORDER BY favorite.id DESC
        """
    )
    fun obtenerRutasFavoritas(): Flow<List<FavoriteRouteInfo>>


    @Insert
    suspend fun insertarFavorita(rutaFavorita: FavoriteRoute)


    @Query(
        """
        DELETE FROM favorite
        WHERE departure_code = :codigoSalida
          AND destination_code = :codigoDestino
        """
    )
    suspend fun eliminarFavorita(codigoSalida: String, codigoDestino: String)


    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM favorite
            WHERE departure_code = :codigoSalida
              AND destination_code = :codigoDestino
        )
        """
    )
    suspend fun esFavorita(codigoSalida: String, codigoDestino: String): Boolean
}
