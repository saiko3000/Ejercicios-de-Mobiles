package edu.itvo.ejercicio2ocr

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    // Cargar el ViewModel
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Un theme simple de Material 3
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Pasamos el estado del ViewModel a nuestra UI
                    MainScreen(
                        recognizedText = viewModel.recognizedText.value,
                        onTakePhoto = { bitmap ->
                            // Cuando la cámara devuelve el bitmap,
                            // se lo pasamos al ViewModel para procesar
                            viewModel.processImage(bitmap)
                        }
                    )
                }
            }
        }
    }
}

// ---- Esta es la UI de Compose (puedes ponerla en otro archivo si quieres) ----

@Composable
fun MainScreen(recognizedText: String, onTakePhoto: (Bitmap) -> Unit) {
    val context = LocalContext.current

    // --- Lanzadores (Launchers) ---
    // 1. Launcher para la CÁMARA. Devuelve un Bitmap (thumbnail)
    // Nota: Para fotos de alta calidad, se usa un URI, pero para este ejercicio,
    // TakePicturePreview() es mucho más simple.
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            if (bitmap != null) {
                // Foto tomada con éxito, llamamos al callback
                onTakePhoto(bitmap)
            }
        }
    )

    // 2. Launcher para el PERMISO de cámara
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                // Permiso concedido, lanzar la cámara
                cameraLauncher.launch(null)
            } else {
                // Permiso denegado (puedes mostrar un mensaje)
            }
        }
    )

    // --- UI (Interfaz de Usuario) ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Este es el "Text Compose" que mencionaste
        Text(
            text = recognizedText,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        Button(onClick = {
            // Verificar permiso antes de lanzar la cámara
            when (PackageManager.PERMISSION_GRANTED) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) -> {
                    // Permiso ya concedido, lanzar cámara
                    cameraLauncher.launch(null)
                }
                else -> {
                    // Pedir permiso
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        }) {
            Text("Tomar Foto")
        }
    }
}