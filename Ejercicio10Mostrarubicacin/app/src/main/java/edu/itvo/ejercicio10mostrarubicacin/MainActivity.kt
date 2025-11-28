package edu.itvo.ejercicio10mostrarubicacin

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import edu.itvo.ejercicio10mostrarubicacin.ui.theme.Ejercicio10MostrarubicaciónTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ejercicio10MostrarubicaciónTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    // Lógica para pedir permisos de ubicación al iniciar
                    val permissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestMultiplePermissions()
                    ) { permissions ->
                        // Aquí podrías manejar si el usuario denegó el permiso
                        // Por ahora, el mapa intentará mostrarse de todas formas
                    }

                    // Efecto que se ejecuta una sola vez al iniciar
                    LaunchedEffect(Unit) {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }

                    // Llamamos a la pantalla del mapa (que crearemos en el siguiente paso)
                    // Pasamos el modifier con el padding para respetar los bordes del sistema
                    MapScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}