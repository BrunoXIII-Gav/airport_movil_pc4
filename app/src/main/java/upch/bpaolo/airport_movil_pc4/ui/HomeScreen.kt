package upch.bpaolo.airport_movil_pc4.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import upch.bpaolo.airport_movil_pc4.data.PreferencesManager
import upch.bpaolo.airport_movil_pc4.data.Repository
import upch.bpaolo.airport_movil_pc4.db.AppDatabase
import upch.bpaolo.airport_movil_pc4.model.Airport
import upch.bpaolo.airport_movil_pc4.model.FavoriteRouteInfo
import upch.bpaolo.airport_movil_pc4.model.Flight
import upch.bpaolo.airport_movil_pc4.ui.viewmodel.FlightSearchViewModel
import upch.bpaolo.airport_movil_pc4.ui.viewmodel.FlightSearchViewModelFactory

@Composable
fun AplicacionBusquedaVuelos() {
    val contexto = LocalContext.current
    val baseDatos = remember { AppDatabase.obtenerInstancia(contexto) }
    val repositorio = remember {
        Repository(
            aeropuertoDao = baseDatos.aeropuertoDao(),
            vueloDao = baseDatos.vueloDao(),
            rutaFavoritaDao = baseDatos.rutaFavoritaDao()
        )
    }
    val gestorPreferencias = remember { PreferencesManager(contexto) }

    val modeloVista: FlightSearchViewModel = viewModel(
        factory = FlightSearchViewModelFactory(repositorio, gestorPreferencias)
    )

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        PantallaBusquedaVuelos(
            modeloVista = modeloVista,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun PantallaBusquedaVuelos(
    modeloVista: FlightSearchViewModel,
    modifier: Modifier = Modifier
) {
    val consulta by modeloVista.consulta.collectAsState()
    val codigoSalidaSeleccionado by modeloVista.codigoSalidaSeleccionado.collectAsState()
    val sugerencias by modeloVista.sugerencias.collectAsState()
    val vuelos by modeloVista.vuelos.collectAsState()
    val rutasFavoritas by modeloVista.rutasFavoritas.collectAsState()

    val paresFavoritos = rutasFavoritas.map { "${it.codigoSalida}-${it.codigoDestino}" }.toSet()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = consulta,
            onValueChange = modeloVista::cambiarConsulta,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ingresar Aeropuerto (nombre o IATA)") },
            singleLine = true
        )

        if (consulta.isBlank()) {
            Text(
                text = "Rutas favoritas",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            ListaRutasFavoritas(rutasFavoritas = rutasFavoritas)
        } else if (codigoSalidaSeleccionado == null) {
            Text(
                text = "Sugerencias",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            ListaSugerencias(
                sugerencias = sugerencias,
                alSeleccionar = modeloVista::seleccionarAeropuerto
            )
        } else {
            Text(
                text = "Vuelos desde $codigoSalidaSeleccionado",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            ListaVuelos(
                vuelos = vuelos,
                paresFavoritos = paresFavoritos,
                alAlternarFavorita = modeloVista::alternarFavorita
            )
        }
    }
}

@Composable
fun ListaSugerencias(
    sugerencias: List<Airport>,
    alSeleccionar: (Airport) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(sugerencias, key = { it.id }) { aeropuerto ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { alSeleccionar(aeropuerto) }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "${aeropuerto.codigoIata} - ${aeropuerto.name}")
                }
            }
        }
    }
}

@Composable
fun ListaVuelos(
    vuelos: List<Flight>,
    paresFavoritos: Set<String>,
    alAlternarFavorita: (String, String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(vuelos, key = { "${it.codigoSalida}-${it.codigoDestino}" }) { vuelo ->
            val clavePar = "${vuelo.codigoSalida}-${vuelo.codigoDestino}"
            val esFavorita = paresFavoritos.contains(clavePar)
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "${vuelo.codigoSalida} -> ${vuelo.codigoDestino}")
                        Text(text = vuelo.nombreDestino)
                    }
                    Button(onClick = { alAlternarFavorita(vuelo.codigoSalida, vuelo.codigoDestino) }) {
                        Text(if (esFavorita) "Quitar" else "Guardar")
                    }
                }
            }
        }
    }
}

@Composable
fun ListaRutasFavoritas(rutasFavoritas: List<FavoriteRouteInfo>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(rutasFavoritas, key = { it.id }) { ruta ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "${ruta.codigoSalida} -> ${ruta.codigoDestino}")
                    Text(text = "${ruta.nombreSalida} -> ${ruta.nombreDestino}")
                }
            }
        }
    }
}
