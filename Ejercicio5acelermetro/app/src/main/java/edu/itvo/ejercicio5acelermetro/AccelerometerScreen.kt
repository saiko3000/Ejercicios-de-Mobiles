package edu.itvo.ejercicio5acelermetro

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AccelerometerScreen() {
    // 1. Obtener el contexto para acceder a los servicios del sistema
    val context = LocalContext.current

    // 2. Estados para guardar los valores X, Y, Z y recomponer la UI
    var xValue by remember { mutableStateOf(0f) }
    var yValue by remember { mutableStateOf(0f) }
    var zValue by remember { mutableStateOf(0f) }

    // 3. Gestión del Ciclo de Vida del Sensor
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val sensorEventListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    // Actualizamos los valores del estado
                    xValue = it.values[0]
                    yValue = it.values[1]
                    zValue = it.values[2]
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // No es necesario implementar esto para este ejercicio
            }
        }

        // Registrar el listener (escuchar al sensor)
        sensorManager.registerListener(
            sensorEventListener,
            accelerometer,
            SensorManager.SENSOR_DELAY_UI // Velocidad de actualización adecuada para UI
        )

        // onDispose: Se ejecuta cuando el Composable se destruye o sales de la pantalla
        onDispose {
            sensorManager.unregisterListener(sensorEventListener)
        }
    }

    // 4. La Interfaz de Usuario (UI)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Datos del Acelerómetro",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Mostramos los valores formateados
        SensorValueText(axis = "X", value = xValue)
        SensorValueText(axis = "Y", value = yValue)
        SensorValueText(axis = "Z", value = zValue)
    }
}

// Componente auxiliar para mostrar texto repetitivo
@Composable
fun SensorValueText(axis: String, value: Float) {
    Text(
        text = "$axis: ${String.format("%.2f", value)}", // Formateamos a 2 decimales
        fontSize = 24.sp,
        modifier = Modifier.padding(8.dp)
    )
}