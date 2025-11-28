package edu.itvo.ejercicio1capturadeimagen

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine


// Formato de nombre de archivo para las fotos
private const val FILENAME_FORMAT = "yyyy-MM-dd-HH-mm-ss-SSS"

/**
 * Esta es la pantalla principal que maneja los permisos
 * y decide si mostrar la cámara o un mensaje de error.
 */
@Composable
fun CameraScreen() {
    val context = LocalContext.current

    // Estado para guardar la URI de la imagen capturada y mostrar la miniatura
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    // Estado para rastrear si tenemos el permiso
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    // Launcher para solicitar el permiso
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasCameraPermission = isGranted
        }
    )

    // Solicitar permiso al entrar en la pantalla si no lo tenemos
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    // Contenido de la pantalla
    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            // Mostrar la vista previa de la cámara si tenemos permiso
            CameraView(
                onImageCaptured = { uri ->
                    imageUri = uri
                },
                onError = { error ->
                    Log.e("CameraView", "Error al capturar imagen:", error)
                }
            )
        } else {
            // Mostrar un mensaje si el permiso fue denegado
            PermissionDeniedScreen {
                permissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }

        // Mostrar la miniatura en una esquina si ya se tomó una foto
        if (imageUri != null) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Miniatura capturada",
                modifier = Modifier
                    .size(100.dp)
                    .padding(16.dp)
                    .align(Alignment.TopStart)
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}

/**
 * Este Composable muestra la vista previa de la cámara y el botón de captura.
 */
@Composable
private fun CameraView(
    onImageCaptured: (Uri) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor = remember { ContextCompat.getMainExecutor(context) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    // Obtenemos el ProcessCameraProvider (el controlador de la cámara)
    LaunchedEffect(Unit) {
        cameraProvider = context.getCameraProvider()
    }

    if (cameraProvider == null) {
        // Mostrar un loader mientras se inicializa la cámara
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            // Vista previa de la cámara
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider?.unbindAll()
                        cameraProvider?.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                    } catch (e: Exception) {
                        Log.e("CameraView", "Fallo al vincular casos de uso", e)
                    }
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Botón para tomar la foto
            IconButton(
                onClick = {
                    takePhoto(
                        imageCapture = imageCapture,
                        context = context,
                        executor = cameraExecutor,
                        onImageCaptured = onImageCaptured,
                        onError = onError
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(32.dp)
                    .size(80.dp)
                    .border(4.dp, Color.White, CircleShape)
            ) {
                // Icono simple (un círculo dentro de otro)
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.8f)
                        .border(4.dp, Color.White, CircleShape)
                )
            }
        }
    }
}

/**
 * Pantalla que se muestra si el usuario deniega el permiso.
 */
@Composable
private fun PermissionDeniedScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Permiso de cámara denegado.")
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onRequestPermission) {
                Text("Conceder Permiso")
            }
        }
    }
}

/**
 * Función que toma la foto y la guarda en el almacenamiento interno.
 */
private fun takePhoto(
    imageCapture: ImageCapture,
    context: Context,
    executor: Executor,
    onImageCaptured: (Uri) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    // Crear un archivo único para la imagen
    val photoFile = File(
        context.filesDir, // Almacenamiento interno privado
        "IMG_${SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(System.currentTimeMillis())}.jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val savedUri = outputFileResults.savedUri ?: Uri.fromFile(photoFile)
                Log.d("takePhoto", "Foto guardada en: $savedUri")
                onImageCaptured(savedUri) // Devuelve la URI a la miniatura
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e("takePhoto", "Error al guardar foto:", exception)
                onError(exception)
            }
        }
    )
}

/**
 * Función de extensión para obtener el CameraProvider de forma asíncrona.
 */
private suspend fun Context.getCameraProvider(): ProcessCameraProvider = suspendCoroutine { continuation ->
    val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
    cameraProviderFuture.addListener(
        {
            continuation.resume(cameraProviderFuture.get())
        },
        ContextCompat.getMainExecutor(this)
    )
}