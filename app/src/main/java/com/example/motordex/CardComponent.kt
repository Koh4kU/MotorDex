package com.example.motordex

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File


@Composable
fun CartaComponent(carta: Card, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.7f), // Mantiene la proporción clásica de una carta coleccionable
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            // 1. FOTO DEL COCHE (Fondo completo)
            if (carta.rutaFoto.isNotEmpty() && File(carta.rutaFoto).exists()) {
                AsyncImage(
                    model = File(carta.rutaFoto),
                    contentDescription = "${carta.marca} ${carta.modelo}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Fondo deportivo oscuro por defecto si no hay foto guardada aún
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2D2D2D)))
            }

            // 2. CABECERA (Nombre, Marca y Estrellas)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .background(Color.Black.copy(alpha = 0.4f)) // Sombreado superior para legibilidad
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = carta.marca.uppercase(),
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = carta.modelo,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    // Puntuación en Estrellas
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Estrellas",
                            tint = Color(0xFFFFD700), // Color Dorado
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "%.1f".format(carta.estrellas),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. PANEL INFERIOR (Especificaciones técnicas)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .background(Color.Black.copy(alpha = 0.75f)) // Fondo oscuro sólido para leer bien
                    .padding(12.dp)
            ) {
                Text(
                    text = "• MOTOR: ${carta.tipoMotor}",
                    color = Color(0xFFE0E0E0),
                    fontSize = 11.sp
                )
                Text(
                    text = "• CV: ${carta.potenciaCv} CV",
                    color = Color(0xFFE0E0E0),
                    fontSize = 11.sp
                )
                Text(
                    text = "• PAR MOTOR: ${carta.parMotor} NM",
                    color = Color(0xFFE0E0E0),
                    fontSize = 11.sp
                )
                Text(
                    text = "• Año: ${carta.anio}",
                    color = Color(0xFFE0E0E0),
                    fontSize = 11.sp
                )
            }
        }
    }
}