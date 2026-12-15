package com.example.reservasespacios.util

object SesionActual {
    var usuarioId: Int = 0
    var nombre: String = ""
    var usuario: String = ""
    var perfil: String = ""

    fun esAdmin(): Boolean = perfil == "ADMIN"
    fun puedeGestionarBloqueos(): Boolean = perfil == "ADMIN" || perfil == "UTP"
    fun esPrioritarioPie(): Boolean = perfil == "PIE"

    fun limpiar() {
        usuarioId = 0
        nombre = ""
        usuario = ""
        perfil = ""
    }
}