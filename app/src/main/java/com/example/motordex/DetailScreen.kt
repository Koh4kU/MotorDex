package com.example.motordex

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

@Composable
fun CocheDetailScreen(
    coche: Card,
    onVolverClick: () -> Unit
) {
    // Decodificamos la foto guardada en disco para transformarla en algo imprimible por Compose
    val imageBitmap = remember(coche.rutaFoto) {
        val archivo = File(coche.rutaFoto)
        if (archivo.exists()) {
            BitmapFactory.decodeFile(archivo.absolutePath)?.asImageBitmap()
        } else {
            null
        }
    }

    Scaffold(
        bottomBar = {
            Button(
                onClick = onVolverClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Volver al Álbum")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()) // Por si hay mucha info y necesitas scroll
        ) {
            // 📸 Imagen del coche a pantalla completa arriba
            Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = coche.modelo,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Fondo gris elegante por si la foto fallara
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text("Sin imagen disponible", modifier = Modifier.padding(32.dp))
                    }
                }
            }

            // 📝 Datos Técnicos (La Ficha del Coche)
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = coche.marca.uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = coche.modelo,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(text = "Año: ${coche.anio}", fontSize = 18.sp)
                Text(text = "Valoración: ⭐ ${coche.estrellas}", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Text(text = "Rareza en calle: 📦 ${coche.rareza}/5", fontSize = 18.sp)
                Text(text = "Fecha: ${coche.fecha}", fontSize = 18.sp)

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                // Bloque de rendimiento mecánico sacado por Gemini
                Text(text = "RENDIMIENTO", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Potencia:", fontSize = 16.sp)
                    Text(text = "${coche.potenciaCv} CV", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Par Motor:", fontSize = 16.sp)
                    Text(text = "${coche.parMotor} Nm", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                Text(text = "Descripcion", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {

                    Text(text = coche.descripcion, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}