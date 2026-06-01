package com.example.motordex

import kotlinx.serialization.Serializable
import java.util.Date
@Serializable
    class Card(

        val id: String,

        private var _fecha: Long,
        private var _anio: Int,
        private var _marca: String,
        private var _modelo: String,
        private var _potenciaCv: Int,
        private var _rutaFoto: String,
        private var _parMotor: Int,
        private var _rareza: Int,
        private var _estrellas: Float,
        private var _tipoMotor: String,
        private var _descripcion: String
    ) {

        // --- FECHA ---
        var fecha: Long
            get() = _fecha
            set(value) { _fecha = value }

        var tipoMotor: String
            get() = _tipoMotor
            set(value) { _tipoMotor = value }

        var descripcion: String
            get() = _descripcion
            set(value) { _descripcion = value }

        // --- ANIO ---
        var anio: Int
            get() = _anio
            set(value) { _anio = value }

        // --- MARCA ---
        var marca: String
            get() = _marca
            set(value) { _marca = value }

        // --- MODELO ---
        var modelo: String
            get() = _modelo
            set(value) { _modelo = value }

        // --- POTENCIA CV ---
        var potenciaCv: Int
            get() = _potenciaCv
            set(value) {
                // Ejemplo de validación: la potencia no puede ser negativa
                _potenciaCv = if (value >= 0) value else 0
            }

        // --- RUTA FOTO ---
        var rutaFoto: String
            get() = _rutaFoto
            set(value) { _rutaFoto = value }

        // --- PAR MOTOR ---
        var parMotor: Int
            get() = _parMotor
            set(value) { _parMotor = if (value >= 0) value else 0 }

        // --- RAREZA ---
        var rareza: Int
            get() = _rareza
            set(value) { _rareza = value }

        // --- ESTRELLAS ---
        var estrellas: Float
            get() = _estrellas
            set(value) {
                // Validación: asegura que las estrellas estén siempre entre 0.0 y 5.0
                _estrellas = value.coerceIn(0.0f, 5.0f)
            }
    }

