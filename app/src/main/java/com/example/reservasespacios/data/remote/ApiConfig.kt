package com.example.reservasespacios.data.remote

/**
 * URLs base de los microservicios desplegados en Render y de la API externa.
 */
object ApiConfig {
    const val URL_USUARIOS = "https://usuarios-service-80wu.onrender.com/"
    const val URL_ESPACIOS = "https://espacios-service.onrender.com/"
    const val URL_RESERVAS = "https://reservas-service-yaku.onrender.com/"

    // API externa pública (sin API key): feriados de Chile
    const val URL_FERIADOS = "https://date.nager.at/"
}