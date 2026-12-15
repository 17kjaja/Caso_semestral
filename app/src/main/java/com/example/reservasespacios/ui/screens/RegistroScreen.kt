package com.example.reservasespacios.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservasespacios.viewmodel.CuentaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    vm: CuentaViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val roles = listOf("DOCENTE", "UTP", "PIE", "ADMIN")

    LaunchedEffect(state.operacionExitosa) {
        if (state.operacionExitosa) onVolver()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Cuenta") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.nombre,
                onValueChange = vm::onNombreChange,
                label = { Text("Nombre completo") },
                isError = state.nombreError != null,
                trailingIcon = { if (state.nombreError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.nombreError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.usuario,
                onValueChange = vm::onUsuarioChange,
                label = { Text("Usuario") },
                isError = state.usuarioError != null,
                trailingIcon = { if (state.usuarioError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.usuarioError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Selecciona tu rol en el establecimiento:", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roles.forEach { rol ->
                    FilterChip(
                        selected = state.perfil == rol,
                        onClick = { vm.onPerfilChange(rol) },
                        label = { Text(rol) }
                    )
                }
            }

            OutlinedTextField(
                value = state.clave,
                onValueChange = vm::onClaveChange,
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = state.claveError != null,
                trailingIcon = { if (state.claveError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.claveError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.confirmarClave,
                onValueChange = vm::onConfirmarClaveChange,
                label = { Text("Confirmar contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = state.confirmarClaveError != null,
                trailingIcon = { if (state.confirmarClaveError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.confirmarClaveError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = vm::registrarUsuario,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar usuario")
            }
        }
    }
}