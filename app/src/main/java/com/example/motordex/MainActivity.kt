package com.example.motordex

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.motordex.ui.theme.MotorDexTheme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.material3.Scaffold
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json


class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        /*
        val coche1 = Card(
            id = "fer-1",
            _fecha = 1716834000000L, // La L indica que es un Long de Kotlin, no irá al JSON
            _anio = 1994,
            _marca = "Ferrari",
            _modelo = "F512 M",
            _potenciaCv = 440,
            _rutaFoto = "",
            _parMotor = 500,
            _rareza = 5,
            _estrellas = 5.0f // El formato en código lleva f, pero en el JSON se grabará como 5.0
        )

        val coche2 = Card(
            id = "nis-1",
            _fecha = 1716834000000L,
            _anio = 2002,
            _marca = "Nissan",
            _modelo = "Skyline R34",
            _potenciaCv = 280,
            _rutaFoto = "",
            _parMotor = 392,
            _rareza = 5,
            _estrellas = 4.8f
        )

        // 2. Metemos los coches en la lista del álbum
        val albumDePrueba = Album("Colección Inicial", mutableListOf(coche1, coche2))

        // 3. Encapsulamos la escritura en un 'try-catch' para que, si falla, sepamos por qué en la consola SIN que la app se cierre
        try {
            LocalStorage.save(this, albumDePrueba)

        } catch (e: Exception) {
            android.util.Log.e("MotorDexError", "Error al escribir el JSON: ${e.message}")
        }
        */

        val miAlbum = LocalStorage.load(this)



        setContent {
            MotorDexTheme {
                // 2. Control de estado de la navegación principal
                var pantallaActual by remember { mutableStateOf("home") }

                // 3. Estructura 'when' bien cerrada
                when (pantallaActual) {
                    "home" -> {
                        HomeScreen(
                            onCamaraClick = {
                                pantallaActual = "camera"
                            },
                            onAlbumClick = {
                                pantallaActual = "album"
                            }
                        )
                    }
                    "camera" -> {
                        CameraScreen(
                            onFotoCapturada = { ruta -> lifecycleScope.launch {
                                val jsonRespuestaIA = GeminiScanner.escanearCocheConFoto(ruta)

                                if (!jsonRespuestaIA.isNullOrBlank()) {
                                    try {
                                        // 🌟 Parseamos el JSON estricto que viene de Gemini
                                        val datosIA = Json.decodeFromString<GeminiScanner.GeminiCocheResponse>(jsonRespuestaIA)

                                        // 📸 Creamos el objeto Card con tu estructura exacta
                                        val nuevoCoche = Card(
                                            id = "coche-${System.currentTimeMillis()}", // Genera un ID único (ej: coche-1716834000000)
                                            _fecha = System.currentTimeMillis(),         // Sello de tiempo real de la captura
                                            _anio = datosIA.anio,
                                            _marca = datosIA.marca,
                                            _modelo = datosIA.modelo,
                                            _potenciaCv = datosIA.potenciaCv,
                                            _rutaFoto = ruta,                            // La ruta local de la carpeta 'files'
                                            _parMotor = datosIA.parMotor,
                                            _rareza = datosIA.rareza,
                                            _estrellas = datosIA.estrellas
                                        )

                                        // Insertamos la carta en el álbum (se ordenará sola por estrellas gracias a tu Comparator)
                                        miAlbum.add(nuevoCoche)

                                        // Guardamos el JSON de tu álbum en el almacenamiento
                                        LocalStorage.save(context = this@MainActivity, album = miAlbum)

                                    } catch (e: Exception) {
                                        Log.e("MotorDex", "Error al procesar el JSON de Gemini. Respuesta cruda: $jsonRespuestaIA", e)
                                    }
                                }

                                // Redirigimos al álbum para ver el nuevo cromo con todos sus datos técnicos
                                pantallaActual = "album"
                            }},
                            onVolverClick = {
                                pantallaActual = "home"
                            }
                        )
                    }
                    "album" -> {
                        AlbumScreen(
                            album = miAlbum,
                            onVolverClick = {
                                pantallaActual = "home"
                            }
                        )
                    }
                }
            }
        }
    }
}

// --- COMPOSABLE DE LA PANTALLA PRINCIPAL ---
@Composable
fun HomeScreen(
    onCamaraClick: () -> Unit,
    onAlbumClick: () -> Unit
) {
    val context = LocalContext.current

    // 1. Launcher inteligente para solicitar el permiso de cámara al sistema de archivos de Android/GrapheneOS
    val gestionadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            // Permiso aceptado, ejecutamos la navegación hacia la cámara
            onCamaraClick()
        } else {
            // Permiso denegado por el usuario
            Toast.makeText(context, "MotorDex necesita acceso a la cámara para escanear coches", Toast.LENGTH_LONG).show()
        }
    }

    // Función auxiliar interna para no repetir código al verificar el estado del hardware
    fun verificarYEjecutarCamara() {
        val estadoPermiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (estadoPermiso == PackageManager.PERMISSION_GRANTED) {
            // Luz verde: ya teníamos el permiso concedido
            onCamaraClick()
        } else {
            // Luz roja/amarilla: pedimos el permiso de forma nativa
            gestionadorPermiso.launch(Manifest.permission.CAMERA)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🏎️ MotorDex",
                fontSize = 36.sp,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 48.dp)
            )

            // 2. Botón principal: Ahora ejecuta la verificación de permisos en lugar de saltar directo
            Button(
                onClick = { verificarYEjecutarCamara() }, // 👈 Cambiado aquí
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(text = "📸 Escanear Coche", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            FilledTonalButton(
                onClick = onAlbumClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "🎴 Mi Álbum", fontSize = 18.sp)
            }
        }
    }
}




