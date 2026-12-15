package com.example.reservasespacios.data.repository

import com.example.reservasespacios.data.local.UsuarioDao
import com.example.reservasespacios.data.local.UsuarioEntity

class UsuarioRepository(private val dao: UsuarioDao) {

    suspend fun iniciarSesion(usuario: String, clave: String): UsuarioEntity? =
        dao.iniciarSesion(usuario, clave)

    suspend fun buscarPorUsuario(usuario: String): UsuarioEntity? =
        dao.buscarPorUsuario(usuario)

    suspend fun buscarPorId(id: Int): UsuarioEntity? =
        dao.buscarPorId(id)

    suspend fun registrar(nombre: String, usuario: String, clave: String, perfil: String): Long =
        dao.insertar(
            UsuarioEntity(
                nombre = nombre.trim(),
                usuario = usuario.trim(),
                clave = clave,
                perfil = perfil
            )
        )

    suspend fun recuperarClave(usuario: String, nuevaClave: String): Boolean =
        dao.actualizarClave(usuario.trim(), nuevaClave) > 0

    suspend fun actualizarPerfil(id: Int, nombre: String, clave: String): Boolean =
        dao.actualizarPerfil(id, nombre.trim(), clave) > 0
}