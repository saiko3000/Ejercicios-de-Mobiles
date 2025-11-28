package edu.itvo.ejercicio8sensorluz

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.itvo.ejercicio8sensorluz.ui.theme.Ejercicio8SensorluzTheme

// 1. Implementamos SensorEventListener para escuchar el hardware
class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null

    // 2. Creamos ESTADOS para que Compose reaccione a los cambios
    // 'isDarkTheme' controlará si la app se ve oscura o clara
    private var isDarkTheme by mutableStateOf(false)
    // 'luxValue' servirá para mostrar el número en pantalla
    private var luxValue by mutableFloatStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inicializamos el sensor
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        setContent {
            // 3. Pasamos nuestro estado 'isDarkTheme' al Tema
            // Esto fuerza a la app a repintarse cuando cambia la variable
            Ejercicio8SensorluzTheme(darkTheme = isDarkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SensorScreen(
                        lux = luxValue,
                        isDark = isDarkTheme,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    // --- Métodos del Ciclo de Vida del Sensor ---

    override fun onResume() {
        super.onResume()
        // Registramos el listener cuando la app se abre
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        // Desregistramos para ahorrar batería
        sensorManager.unregisterListener(this)
    }

    // --- Lógica del Sensor ---

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
            val currentLux = event.values[0]
            luxValue = currentLux // Actualizamos el valor para la UI

            // 4. Lógica: Si hay menos de 50 lux, activamos modo oscuro
            // Compose detectará el cambio de valor de 'isDarkTheme' automáticamente
            isDarkTheme = currentLux < 50
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No es necesario para este ejercicio
    }
}

// 5. Creamos una UI sencilla para ver los datos
@Composable
fun SensorScreen(lux: Float, isDark: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isDark) "Modo: NOCHE 🌙" else "Modo: DÍA ☀️",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Luminosidad: $lux lx",
            fontSize = 20.sp,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = "Cubre el sensor para probar",
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
