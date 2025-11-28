package edu.itvo.ejercicio10mostrarubicacin

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun MapScreen(modifier: Modifier = Modifier) {
    // 1. Configuración inicial: Posición por defecto (Ej: Zócalo CDMX)
    // Si el GPS está activo, el botón "Mi Ubicación" te llevará a tu posición real.
    val defaultLocation = LatLng(19.4326, -99.1332)

    // Estado de la cámara (zoom y posición inicial)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 10f)
    }

    // 2. Lista mutable para guardar los marcadores que el usuario añade
    var markers by remember { mutableStateOf(listOf<LatLng>()) }

    // 3. Propiedades para habilitar el punto azul de ubicación y el botón de centrar
    val mapProperties = MapProperties(
        isMyLocationEnabled = true
    )
    val mapUiSettings = MapUiSettings(
        myLocationButtonEnabled = true
    )

    // 4. Componente del Mapa
    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = mapProperties,
        uiSettings = mapUiSettings,
        // EVENTO: Al hacer clic en el mapa, agregamos la coordenada a la lista
        onMapClick = { latLng ->
            markers = markers + latLng
        }
    ) {
        // Marcador fijo inicial (opcional)
        Marker(
            state = MarkerState(position = defaultLocation),
            title = "Inicio",
            snippet = "Marcador por defecto"
        )

        // 5. Dibujar dinámicamente los marcadores añadidos por el usuario
        markers.forEach { position ->
            Marker(
                state = MarkerState(position = position),
                title = "Nuevo punto",
                snippet = "Lat: ${position.latitude.toString().take(7)}, Lng: ${position.longitude.toString().take(7)}"
            )
        }
    }
}