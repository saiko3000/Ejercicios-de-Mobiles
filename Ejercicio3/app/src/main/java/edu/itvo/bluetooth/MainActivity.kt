package edu.itvo.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.itvo.bluetooth.ui.theme.BluetoothTheme // Asegúrate de que esto coincida con tu tema

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BluetoothTheme {
                BluetoothScreen()
            }
        }
    }
}

@SuppressLint("MissingPermission") // Suprimimos advertencias de permisos para simplificar el código escolar
@Composable
fun BluetoothScreen() {
    val context = LocalContext.current

    // 1. Inicializar el Adaptador Bluetooth
    val bluetoothManager = remember {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    }
    val bluetoothAdapter: BluetoothAdapter? = remember { bluetoothManager.adapter }

    // 2. Estados para la UI
    // Usamos un Set (conjunto) primero para evitar duplicados si el dispositivo aparece dos veces
    val foundDevices = remember { mutableStateListOf<BluetoothDevice>() }
    var isScanning by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Presiona Escanear para comenzar") }

    // 3. Configurar el BroadcastReceiver (La "Antena" que escucha)
    val receiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        // Se encontró un dispositivo
                        val device: BluetoothDevice? =
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        device?.let {
                            // Solo agregamos si no está ya en la lista
                            if (!foundDevices.contains(it)) {
                                foundDevices.add(it)
                            }
                        }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                        isScanning = true
                        statusMessage = "Escaneando dispositivos cercanos..."
                        foundDevices.clear() // Limpiamos la lista anterior
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        isScanning = false
                        statusMessage = "Escaneo finalizado. ${foundDevices.size} dispositivos encontrados."
                    }
                }
            }
        }
    }

    // 4. Registrar y Limpiar el Receiver (Ciclo de vida)
    DisposableEffect(Unit) {
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        context.registerReceiver(receiver, filter)
        onDispose {
            // Es muy importante "apagar" la antena cuando salimos de la pantalla
            context.unregisterReceiver(receiver)
        }
    }

    // 5. Launcher de Permisos (Pide todos los permisos necesarios según la versión de Android)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            // Si nos dieron permiso, empezamos a escanear
            bluetoothAdapter?.startDiscovery()
        } else {
            statusMessage = "Se necesitan permisos para escanear."
        }
    }

    // --- INTERFAZ DE USUARIO (UI) ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Detector Bluetooth",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Estado actual
        Text(
            text = statusMessage,
            color = if (isScanning) Color.Blue else Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Botón de Escaneo
        Button(
            onClick = {
                if (bluetoothAdapter?.isEnabled == true) {
                    // Definimos qué permisos pedir según la versión de Android
                    val permissionsToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        arrayOf(
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH_CONNECT,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    } else {
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    }
                    permissionLauncher.launch(permissionsToRequest)
                } else {
                    statusMessage = "Por favor, activa el Bluetooth primero."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isScanning // Deshabilitar botón mientras escanea
        ) {
            Text(if (isScanning) "Escaneando..." else "Buscar Dispositivos")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lista de Dispositivos (LazyColumn)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0F0F0)) // Fondo gris clarito
        ) {
            items(foundDevices) { device ->
                DeviceItem(device)
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun DeviceItem(device: BluetoothDevice) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Nombre del dispositivo (o "Desconocido" si es nulo)
            Text(
                text = device.name ?: "Dispositivo Desconocido",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            // Dirección MAC
            Text(
                text = device.address,
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    }
}