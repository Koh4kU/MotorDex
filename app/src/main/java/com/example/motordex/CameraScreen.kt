package com.example.motordex

import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    onFotoCapturada: (String) -> Unit, // Devolverá la ruta absoluta del archivo guardado
    onVolverClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Casos de uso de CameraX
    val preview = remember { Preview.Builder().build() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraSelector = remember { CameraSelector.DEFAULT_BACK_CAMERA }

    // Hilo secundario para procesar el JPG sin congelar la interfaz
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    // Función interna encargada de congelar el sensor y escribir el archivo en disco
    fun capturarFoto(context: Context, imageCapture: ImageCapture, executor: ExecutorService) {
        // 1. Creamos un nombre de archivo único usando la fecha actual (ej: MotorDex_20260531_221500.jpg)
        val formatoNombre = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(System.currentTimeMillis())
        val nombreArchivo = "MotorDex_$formatoNombre.jpg"

        // 2. Definimos la ruta de guardado en el almacenamiento interno privado de la app
        val archivoDestino = File(context.filesDir, nombreArchivo)

        // 3. Configuramos las opciones de salida de CameraX apuntando a nuestro archivo vacío
        val opcionesSalida = ImageCapture.OutputFileOptions.Builder(archivoDestino).build()

        // 4. Ordenamos a la cámara que dispare
        imageCapture.takePicture(
            opcionesSalida,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    // ¡Éxito total! Volvemos al hilo principal de Android para actualizar la UI
                    val rutaAbsoluta = archivoDestino.absolutePath
                    Log.d("MotorDexCamara", "Foto guardada con éxito en: $rutaAbsoluta")

                    ContextCompat.getMainExecutor(context).execute {
                        Toast.makeText(context, "¡Coche capturado!", Toast.LENGTH_SHORT).show()
                        onFotoCapturada(rutaAbsoluta) // Mandamos la ruta hacia el MainActivity
                    }

                }

                override fun onError(exception: ImageCaptureException) {
                    // Algo falló (falta de espacio, hardware ocupado, etc.)
                    Log.e("MotorDexCamara", "Error al guardar la imagen: ${exception.message}", exception)
                    ContextCompat.getMainExecutor(context).execute {
                        Toast.makeText(context, "Error al capturar la foto", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Visor en vivo de CameraX
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }.also { view ->
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageCapture
                            )
                            preview.setSurfaceProvider(view.surfaceProvider)
                        } catch (e: Exception) {
                            Log.e("MotorDexCamera", "Error al vincular CameraX: ${e.message}")
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Botón Volver
        Button(
            onClick = onVolverClick,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
                .align(Alignment.TopStart)
        ) {
            Text("Volver")
        }

        // Botón Disparador
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp)
                .align(Alignment.BottomCenter),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    // 📸 ¡Llamamos a nuestra nueva función de guardado físico!
                    capturarFoto(context, imageCapture, cameraExecutor)
                },
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                // Estética del obturador
            }
        }
    }
}