package edu.itvo.ejercicio7sensorproximidad

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import edu.itvo.ejercicio7sensorproximidad.ui.theme.Ejercicio7SensorproximidadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ejercicio7SensorproximidadTheme {
                // En lugar de llamar directo a Greeting, llamamos a nuestra pantalla con sensor
                SensorProximityScreen()
            }
        }
    }
}

@Composable
fun SensorProximityScreen() {
    // 1. Configuración del Sensor
    val ctx = LocalContext.current
    val sensorManager = remember {
        ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val proximitySensor = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    }

    // Estado para guardar si hay algo cerca (true) o no (false)
    var isNear by remember { mutableStateOf(false) }

    // 2. DisposableEffect para escuchar el sensor de forma segura
    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    val distance = it.values[0]
                    // Si la distancia es menor que el rango máximo, está cerca
                    val maxRange = proximitySensor?.maximumRange ?: 5f
                    isNear = distance < maxRange
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // No necesario para este ejercicio
            }
        }

        // Registramos el listener
        if (proximitySensor != null) {
            sensorManager.registerListener(listener, proximitySensor, SensorManager.SENSOR_DELAY_UI)
        }

        // Limpiamos el listener al salir
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    // 3. Composición Condicional (La lógica visual)
    if (isNear) {
        // CASO A: Cerca -> Pantalla Negra
        PantallaNegra()
    } else {
        // CASO B: Lejos -> Tu contenido normal (Scaffold + Greeting)
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Greeting(
                name = "Usuario (Aleja el sensor)",
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

// Pantalla negra simple (Modo Ahorro)
@Composable
fun PantallaNegra() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Texto opcional para debug
        Text("Modo Proximidad Activado", color = Color.DarkGray)
    }
}

// Tu componente Greeting original (ligeramente estilizado)
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Hello $name!", fontSize = 24.sp)
            Text(text = "Sensor detectado: LEJOS", color = Color.Green)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Ejercicio7SensorproximidadTheme {
        Greeting("Android")
    }
}