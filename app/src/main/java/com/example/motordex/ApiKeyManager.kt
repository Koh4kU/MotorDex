package com.example.motordex


import android.content.Context
import androidx.core.content.edit

object ApiKeyManager {
    private const val PREFS_NAME = "motordex_secure_prefs"
    private const val KEY_GEMINI = "gemini_api_key"

    // Guarda la clave en el almacenamiento privado de la app
    fun guardarApiKey(context: Context, key: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_GEMINI, key) }
    }

    // Recupera la clave. Devuelve null si el usuario no ha puesto ninguna todavía
    fun obtenerApiKey(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_GEMINI, null)
    }
}