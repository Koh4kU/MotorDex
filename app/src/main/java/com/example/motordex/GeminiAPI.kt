package com.example.motordex

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.RequestOptions
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.serialization.Serializable

object GeminiScanner {

    private const val API_KEY = "TU_GEMINI_API_KEY_AQUÍ"

    private val model = GenerativeModel(
        modelName = "gemini-flash-latest",
        apiKey = "AIzaSyDzf-6XQkRKcxM5it7b3eLbaFZFuohhtKw"
    )

    @Serializable
    data class GeminiCocheResponse(
        val anio: Int,
        val marca: String,
        val modelo: String,
        val potenciaCv: Int,
        val parMotor: Int,
        val rareza: Int,
        val estrellas: Float
    )

    // Esto le permite a 'withContext' ejecutarse de forma segura en el hilo IO.
    suspend fun escanearCocheConFoto(rutaFoto: String): String? = withContext(Dispatchers.IO) {
        try {
            val archivo = File(rutaFoto)
            if (!archivo.exists()) return@withContext null

            val bitmap = BitmapFactory.decodeFile(archivo.absolutePath)

            val promptEstructural = """
                Eres el motor de escaneo y reconocimiento visual de MotorDex. Tu objetivo es analizar la foto adjunta, identificar el coche y devolver sus especificaciones técnicas exactas en un formato JSON estricto.

    DEBES responder ÚNICAMENTE con el objeto JSON crudo. No uses bloques de código markdown (```json), ni introducciones ni notas. 

    Estructura exacta del JSON requerida:
    {
      "anio": Número entero con el año de fabricación específico de la generación del coche de la foto (Ej: 2002),
      "marca": "Nombre de la marca fabricante (Ej: "Nissan")",
      "modelo": "Nombre del modelo o versión específica (Ej: "Skyline R34")",
      "potenciaCv": Número entero con los caballos de fuerza de fábrica (Ej: 280),
      "parMotor": Número entero con el par motor en Nm (Newton-metro) de fábrica para ese motor (Ej: 392),
      "rareza": Número entero del 1 al 5 según lo difícil que sea ver el coche en la calle (1 = muy común, 5 = hiperescaso/leyenda),
      "estrellas": Número decimal (Float) del 1.0 al 5.0 que evalúe el valor y espectacularidad del coche (Ej: 4.8)
    }

    Reglas antidelirio:
    1. Si no estás seguro de la generación exacta, usa el año medio de producción del modelo.
    2. Si el par motor o la potencia varían según la versión, asigna los valores de la variante más icónica o prestacional (ej: la versión GT-R en el caso del Skyline).
    3. Asegúrate de que todos los valores numéricos NO lleven comillas en el JSON, solo los textos.
""".trimIndent()

            val respuesta = model.generateContent(
                content {
                    image(bitmap)
                    text(promptEstructural)
                }
            )

            return@withContext respuesta.text?.trim()
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        }
    }
}