package upch.bpaolo.airport_movil_pc4.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import upch.bpaolo.airport_movil_pc4.model.Airport
import upch.bpaolo.airport_movil_pc4.model.FavoriteRoute

@Database(
    entities = [Airport::class, FavoriteRoute::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun aeropuertoDao(): AirportDao
    abstract fun vueloDao(): FlightDao
    abstract fun rutaFavoritaDao(): FavoriteRouteDao

    companion object {
        @Volatile
        private var INSTANCIA: AppDatabase? = null

        fun obtenerInstancia(context: Context): AppDatabase {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flight_search.db"
                )
                    .createFromAsset("flight_search.db")
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}
