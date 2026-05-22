package upch.bpaolo.airport_movil_pc4.model

import androidx.room.ColumnInfo

data class Flight(
    @ColumnInfo(name = "departure_code")
    val codigoSalida: String,
    @ColumnInfo(name = "destination_code")
    val codigoDestino: String,
    @ColumnInfo(name = "destination_name")
    val nombreDestino: String
)
