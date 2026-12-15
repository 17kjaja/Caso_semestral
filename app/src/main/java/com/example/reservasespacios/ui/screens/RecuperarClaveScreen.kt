package com.example.reservasespacios.ui.screens

import androidx.compose.foundation.layout.*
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
fun RecuperarClaveScreen(
    onVolver: () -> Unit,
    vm: CuentaViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(state.operacionExitosa) {
        if (state.operacionExitosa) onVolver()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar Contraseña") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.usuario,
                onValueChange = vm::onUsuarioChange,
                label = { Text("Usuario registrado") },
                isError = state.usuarioError != null,
                trailingIcon = { if (state.usuarioError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.usuarioError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.clave,
                onValueChange = vm::onClaveChange,
                label = { Text("Nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = state.claveError != null,
                trailingIcon = { if (state.claveError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.claveError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.confirmarClave,
                onValueChange = vm::onConfirmarClaveChange,
                label = { Text("Confirmar nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = state.confirmarClaveError != null,
                trailingIcon = { if (state.confirmarClaveError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.confirmarClaveError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            state.errorGeneral?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = vm::recuperarClave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restablecer contraseña")
            }
        }
    }
}