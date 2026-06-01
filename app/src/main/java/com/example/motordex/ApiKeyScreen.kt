package com.example.motordex


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun ApiKeyScreen(onVolverClick: () -> Unit) {
    val context = LocalContext.current

    // Leemos si ya había una guardada para mostrarla en el cuadro de texto
    var textoKey by remember {
        mutableStateOf(ApiKeyManager.obtenerApiKey(context.applicationContext) ?: "")
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Configuración de MotorDex",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "Introduce tu API Key de Gemini (Google AI Studio) para activar los escaneos de la cámara.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = textoKey,
                onValueChange = { textoKey = it },
                label = { Text("Gemini API Key") },
                modifier = Modifier.fillMaxWidth(),
                // Al usar PasswordVisualTransformation ocultamos los caracteres con puntitos por privacidad
                visualTransformation = PasswordVisualTransformation()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val appContext = context.applicationContext
                    ApiKeyManager.guardarApiKey(appContext, textoKey.trim())
                    onVolverClick() // Regresamos al menú principal
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Configuración")
            }
        }
    }
}