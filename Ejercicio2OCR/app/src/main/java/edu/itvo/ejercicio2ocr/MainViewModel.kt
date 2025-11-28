package edu.itvo.ejercicio2ocr

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MainViewModel : ViewModel() {

    // El "Text Compose" leerá de esta variable de estado
    val recognizedText = mutableStateOf("Toma una foto para ver el texto aquí.")

    /**
     * Esta es la función clave que usa ML Kit.
     * Recibe un Bitmap de la cámara y actualiza el estado 'recognizedText'.
     */
    fun processImage(bitmap: Bitmap) {
        recognizedText.value = "Procesando..." // Estado intermedio

        // 1. Preparar la imagen para ML Kit
        val image = InputImage.fromBitmap(bitmap, 0)

        // 2. Obtener el cliente de reconocimiento de texto
        // Aquí usas el .getClient() que mencionaste
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        // 3. Procesar la imagen
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                // 4. Éxito: Actualizar el estado con el texto completo
                recognizedText.value = visionText.text
            }
            .addOnFailureListener { e ->
                // 5. Error: Informar al usuario
                recognizedText.value = "Error al procesar: ${e.message}"
            }
    }
}