package edu.itvo.ejercicio6detectarinclinacin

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import edu.itvo.ejercicio6detectarinclinacin.ui.theme.Ejercicio6DetectarinclinaciónTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ejercicio6DetectarinclinaciónTheme {
                // Scaffold gestiona el espacio seguro (batería, hora, etc.)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Llamamos a nuestro nuevo Composable pasándole el padding
                    DetectarInclinacionScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun DetectarInclinacionScreen(modifier: Modifier = Modifier) {
    // 1. Variables de Estado (State)
    // Color de fondo inicial (Blanco)
    var backgroundColor by remember { mutableStateOf(Color.White) }
    // Texto para mostrar información en pantalla
    var statusText by remember { mutableStateOf("Pon el teléfono plano") }

    // 2. Contexto para acceder a los sensores
    val context = LocalContext.current

    // 3. Lógica del Sensor (Efecto Desechable)
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    val x = it.values[0] // Eje X: Izquierda (-) / Derecha (+)
                    val y = it.values[1] // Eje Y: Abajo (-) / Arriba (+)

                    // Umbral para detectar inclinación intencional (evita parpadeos)
                    val umbral = 3.0f

                    // Lógica para cambiar estados según la inclinación
                    when {
                        x > umbral -> {
                            backgroundColor = Color(0xFFFFCDD2) // Rojo claro (Izquierda)
                            statusText = "Inclinado a IZQUIERDA"
                        }
                        x < -umbral -> {
                            backgroundColor = Color(0xFFBBDEFB) // Azul claro (Derecha)
                            statusText = "Inclinado a DERECHA"
                        }
                        y > umbral -> {
                            backgroundColor = Color(0xFFC8E6C9) // Verde claro (Abajo)
                            statusText = "Inclinado ABAJO"
                        }
                        y < -umbral -> {
                            backgroundColor = Color(0xFFFFF9C4) // Amarillo claro (Arriba)
                            statusText = "Inclinado ARRIBA"
                        }
                        else -> {
                            backgroundColor = Color.White
                            statusText = "Teléfono ESTABLE"
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // No se requiere acción
            }
        }

        // Registrar el sensor
        sensorManager.registerListener(sensorListener, accelerometer, SensorManager.SENSOR_DELAY_UI)

        // IMPORTANTE: Desregistrar el sensor cuando salimos de la pantalla para ahorrar batería
        onDispose {
            sensorManager.unregisterListener(sensorListener)
        }
    }

    // 4. Interfaz Visual (UI)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor), // El modificador clave del ejercicio
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = statusText,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}