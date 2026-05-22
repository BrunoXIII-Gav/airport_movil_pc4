package upch.bpaolo.airport_movil_pc4.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite")
data class FavoriteRoute(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,
    @ColumnInfo(name = "departure_code")
    val codigoSalida: String,
    @ColumnInfo(name = "destination_code")
    val codigoDestino: String
)

data class FavoriteRouteInfo(
    @ColumnInfo(name = "id")
    val id: Int,
    @ColumnInfo(name = "departure_code")
    val codigoSalida: String,
    @ColumnInfo(name = "destination_code")
    val codigoDestino: String,
    @ColumnInfo(name = "departure_name")
    val nombreSalida: String,
    @ColumnInfo(name = "destination_name")
    val nombreDestino: String
)
