package edu.itvo.ejercicio1capturadeimagen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
// import androidx.compose.foundation.layout.padding // Ya no se usa
import androidx.compose.material3.Scaffold
// import androidx.compose.material3.Text // Ya no se usa
import androidx.compose.runtime.Composable // Lo puedes borrar si quitas Greeting
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview // Lo puedes borrar si quitas Greeting
import edu.itvo.ejercicio1capturadeimagen.ui.theme.Ejercicio1CapturadeimagenTheme

// ¡¡ASEGÚRATE DE AÑADIR ESTA IMPORTACIÓN!!
// (Debe coincidir con el 'package' de tu archivo CameraScreen.kt)
import edu.itvo.ejercicio1capturadeimagen.CameraScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ejercicio1CapturadeimagenTheme {
                // Cambia 'innerPadding ->' por '_'
                Scaffold( modifier = Modifier.fillMaxSize() ) { _ ->

                    CameraScreen()

                }
            }
        }
    }
}

// --- PASO OPCIONAL (RECOMENDADO) ---
// Puedes borrar las funciones 'Greeting' y 'GreetingPreview'
// de este archivo, ya que no las vamos a usar.

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    /* ... (BORRAR) ... */
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    /* ... (BORSAR) ... */
}