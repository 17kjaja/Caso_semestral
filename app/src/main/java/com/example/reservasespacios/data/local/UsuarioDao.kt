package com.example.reservasespacios.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UsuarioDao {

    @Query("SELECT * FROM usuarios WHERE usuario = :usuario AND clave = :clave LIMIT 1")
    suspend fun iniciarSesion(usuario: String, clave: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE usuario = :usuario LIMIT 1")
    suspend fun buscarPorUsuario(usuario: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): UsuarioEntity?

    @Insert
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Query("UPDATE usuarios SET clave = :nuevaClave WHERE usuario = :usuario")
    suspend fun actualizarClave(usuario: String, nuevaClave: String): Int

    @Query("UPDATE usuarios SET nombre = :nombre, clave = :clave WHERE id = :id")
    suspend fun actualizarPerfil(id: Int, nombre: String, clave: String): Int
}