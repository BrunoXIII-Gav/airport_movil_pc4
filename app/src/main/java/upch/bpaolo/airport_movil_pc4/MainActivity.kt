package upch.bpaolo.airport_movil_pc4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import upch.bpaolo.airport_movil_pc4.ui.AplicacionBusquedaVuelos
import upch.bpaolo.airport_movil_pc4.ui.theme.Airport_movil_pc4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Airport_movil_pc4Theme {
                AplicacionBusquedaVuelos()
            }
        }
    }
}
