package com.example.motordex

import android.content.Context
import android.util.Log
import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray

object LocalStorage {
    private const val NOMBRE_ARCHIVO = "motordex_album.json"


    fun save(context: Context, album: Album) {
        val jsonTexto = Json { prettyPrint = true }.encodeToString(album)
        val file = File(context.filesDir, NOMBRE_ARCHIVO)
        file.writeText(jsonTexto)
    }

    // Lee el archivo físico y devuelve el álbum listo para Compose
    fun load(context: Context): Album {
        val file = File(context.filesDir, NOMBRE_ARCHIVO)

        // Si no existe el archivo, devolvemos un álbum limpio sin romper nada
        if (!file.exists()) {
            return Album("Mi MotorDex", mutableListOf())
        }

        return try {
            val jsonTexto = file.readText()

            // 🛠️ CONFIGURACIÓN CRUCIAL: Indicamos que ignore campos viejos o desconocidos
            val jsonConfigurado = Json {
                ignoreUnknownKeys = true
                coerceInputValues = true // Si un número viene mal, intenta adaptarlo
            }

            jsonConfigurado.decodeFromString<Album>(jsonTexto)

        } catch (e: Exception) {
            // 🚨 SI EL JSON ESTÁ CORRUPTO: Captura el error, lo imprime en consola y NO crashea la app
            Log.e("MotorDexError", "El JSON estaba corrupto o desactualizado: ${e.message}")

            // Devolvemos un álbum de emergencia vacío para que el usuario pueda seguir usando la app
            Album("Mi MotorDex (Restaurado)", mutableListOf())
        }
    }
}