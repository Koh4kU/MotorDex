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
            _estrellas = 5.0f, // El formato en código lleva f, pero en el JSON se grabará como 5.0,
            _tipoMotor = "Duratec 2.9",
            _descripcion = """El Ferrari F512 M fue la última evolución de la saga Testarossa, presentada por Ferrari en 1994 y producida hasta 1996. Incorporaba un motor bóxer de 12 cilindros y 4,9 litros que desarrollaba 440 CV, asociado a una caja manual de 5 velocidades.
Alcanzaba unos 315 km/h y aceleraba de 0 a 100 km/h en alrededor de 4,7 segundos.
Su diseño recibió mejoras aerodinámicas, de iluminación y de suspensión respecto al 512 TR.
Con solo unas 500 unidades fabricadas, es uno de los Ferrari de motor delantero-central más exclusivos de los años 90."""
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
            _estrellas = 4.8f,
            _tipoMotor = "Duratec 2.9",
            _descripcion = "Muy bonito el coche"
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
                var pantallaActual by remember { mutableStateOf("apiKey") }
                var cocheSeleccionado by remember { mutableStateOf<Card?>(null) }
                // 3. Estructura 'when' bien cerrada
                when (pantallaActual) {
                    "apiKey" -> {
                        ApiKeyScreen(onVolverClick = {pantallaActual = "home"})
                    }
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
                            onFotoCapturada = { ruta ->
                                val apiKeyGuardada: String = ApiKeyManager.obtenerApiKey(applicationContext) ?: ""
                                lifecycleScope.launch {
                                    try {
                                        val jsonRespuestaIA = GeminiScanner.escanearCocheConFoto(ruta, apiKeyGuardada)

                                        if (!jsonRespuestaIA.isNullOrBlank()) {
                                            try {
                                                val datosIA = Json.decodeFromString<GeminiScanner.GeminiCocheResponse>(jsonRespuestaIA)

                                                val nuevoCoche = Card(
                                                    id = "coche-${System.currentTimeMillis()}",
                                                    _fecha = System.currentTimeMillis(),
                                                    _anio = datosIA.anio,
                                                    _marca = datosIA.marca,
                                                    _modelo = datosIA.modelo,
                                                    _potenciaCv = datosIA.potenciaCv,
                                                    _rutaFoto = ruta,
                                                    _parMotor = datosIA.parMotor,
                                                    _rareza = datosIA.rareza,
                                                    _estrellas = datosIA.estrellas,
                                                    _tipoMotor = datosIA.tipoMotor,
                                                    _descripcion = datosIA.descripcion
                                                )

                                                miAlbum.add(nuevoCoche)
                                                LocalStorage.save(context = this@MainActivity, album = miAlbum)

                                                // 🚀 SOLO si todo este proceso ha sido un éxito, saltamos al álbum
                                                pantallaActual = "album"

                                            } catch (e: Exception) {
                                                Log.e("MotorDex", "Error al procesar el JSON: $jsonRespuestaIA", e)
                                                android.widget.Toast.makeText(this@MainActivity, "Error al interpretar los datos del coche", android.widget.Toast.LENGTH_SHORT).show()
                                                pantallaActual = "home" // Volvemos a home si el JSON estaba corrupto
                                            }
                                        } else {
                                            android.widget.Toast.makeText(this@MainActivity, "La IA devolvió una respuesta vacía", android.widget.Toast.LENGTH_SHORT).show()
                                            pantallaActual = "home"
                                        }

                                    } catch (e: Exception) {
                                        e.printStackTrace()

                                        // Analizamos si es el error de saturación de servidores de tu Logcat
                                        val msg = e.message ?: ""
                                        val textoAlerta = if (msg.contains("503") || msg.contains("demand") || msg.contains("UNAVAILABLE")) {
                                            "Servidores de Gemini saturados. Reintenta en unos segundos."
                                        } else {
                                            "Error de conexión o API Key inválida"
                                        }

                                        android.widget.Toast.makeText(this@MainActivity, textoAlerta, android.widget.Toast.LENGTH_LONG).show()
                                        pantallaActual = "home" // Nos vamos a Home para que el usuario pueda reintentar con calma
                                    }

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
                            },
                            onCocheClick = { coche ->
                                cocheSeleccionado = coche
                                pantallaActual = "detail"
                            }
                        )
                    }
                    "detail" -> {
                        // Aseguramos que haya un coche seleccionado antes de pintar la pantalla
                        cocheSeleccionado?.let { coche ->
                            CocheDetailScreen(
                                coche = coche,
                                onVolverClick = {
                                    pantallaActual = "album" // Al volver, regresamos a la lista
                                }
                            )
                        }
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




