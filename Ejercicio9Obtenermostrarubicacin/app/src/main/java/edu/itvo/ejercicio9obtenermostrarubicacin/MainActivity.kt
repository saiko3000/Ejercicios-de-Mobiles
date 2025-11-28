package edu.itvo.ejercicio9obtenermostrarubicacin

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import edu.itvo.ejercicio9obtenermostrarubicacin.ui.theme.Ejercicio9ObtenermostrarubicaciónTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ejercicio9ObtenermostrarubicaciónTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Llamamos a nuestra pantalla de ubicación
                    LocationScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// --- 1. EL VIEWMODEL (Lógica de negocio y Flow) ---
class LocationViewModel : ViewModel() {

    // Usamos StateFlow para almacenar las coordenadas (Reactivo)
    private val _locationState = MutableStateFlow("Lat: --, Lon: --")
    val locationState: StateFlow<String> = _locationState.asStateFlow()

    @SuppressLint("MissingPermission") // Se asume que el permiso ya fue verificado en la UI
    fun obtenerUbicacion(context: Context) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        // Token para poder cancelar la petición si es necesario
        val cancellationTokenSource = CancellationTokenSource()

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                _locationState.value = "Lat: ${location.latitude}\nLon: ${location.longitude}"
            } else {
                _locationState.value = "No se pudo obtener ubicación (¿GPS apagado?)"
            }
        }.addOnFailureListener {
            _locationState.value = "Error al obtener ubicación"
        }
    }
}

// --- 2. LA UI (Interfaz de Usuario en Compose) ---
@Composable
fun LocationScreen(modifier: Modifier = Modifier, viewModel: LocationViewModel = viewModel()) {

    val context = LocalContext.current
    // Observamos el Flow del ViewModel como un State de Compose
    val textoUbicacion by viewModel.locationState.collectAsState()

    // Lanzador de permisos (La forma "Compose" de pedir permisos)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            viewModel.obtenerUbicacion(context)
        } else {
            Toast.makeText(context, "Permiso denegado", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Ubicación Actual",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = textoUbicacion,
            style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = {
            // Al hacer click, lanzamos la petición de permisos
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }) {
            Text("Actualizar Ubicación")
        }
    }
}