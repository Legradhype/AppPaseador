package com.example.apppaseador.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.apppaseador.ui.viewmodel.AuthState
import com.example.apppaseador.ui.viewmodel.AuthViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var priceHour by remember { mutableStateOf("50 Bs/hora") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Success -> {
                errorMessage = null
                showSuccessDialog = true
            }
            is AuthState.Error -> {
                errorMessage = state.message
            }
            else -> {}
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Registro Exitoso") },
            text = { Text("Tu cuenta ha sido creada. Por favor inicia sesión.") },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    authViewModel.resetAuthState()
                    onNavigateToLogin()
                }) {
                    Text("Aceptar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro") },
                navigationIcon = {
                    IconButton(onClick = onNavigateToLogin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F0F0F),
                    titleContentColor = Color(0xFFEFEFF1),
                    navigationIconContentColor = Color(0xFFEFEFF1)
                )
            )
        }
    ) { paddingValues ->
        // Nuevo diseño dark con iconos grandes y reposicionados
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = Color(0xFF0F0F0F)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                // Logo / ícono grande para diferenciar visualmente + badge superpuesto
                Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2A2A2A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Logo",
                            tint = Color(0xFFBB86FC),
                            modifier = Modifier.size(64.dp)
                        )
                    }

                    // Badge pequeño superpuesto en la esquina inferior derecha del logo
                    Surface(
                        color = Color(0xFFBB86FC),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset { IntOffset(8, 8) }
                    ) {
                        Text(
                            text = priceHour,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = Color(0xFF0F0F0F),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        // Nueva disposición: precio editable arriba para destacar y cambiar orden
                        OutlinedTextField(
                            value = priceHour,
                            onValueChange = { priceHour = it },
                            label = { Text("Precio por Hora", color = Color(0xFFBDBDBD)) },
                            placeholder = { Text("Ej: 50 Bs/hora", color = Color(0xFF9E9E9E)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = {
                                // Usa texto pequeño como 'icono' para evitar dependencia de iconos no disponibles
                                Text(text = "Bs", color = Color(0xFFBB86FC), fontSize = 16.sp)
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Email con icono al final (cambia posición)
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email", color = Color(0xFFBDBDBD)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Color(0xFFBB86FC),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Nombre completo con icono grande inicial
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Nombre Completo", color = Color(0xFFBDBDBD)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color(0xFFBB86FC),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Contraseñas en fila, iconos reforzados
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Contraseña", color = Color(0xFFBDBDBD)) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFFBB86FC),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            )

                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Confirmar", color = Color(0xFFBDBDBD)) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFFBB86FC),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            )
                        }

                        errorMessage?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        val registerButtonLabel = "Crear Cuenta" // Cambiar nombre de variable para diferenciación

                        Button(
                            onClick = {
                                when {
                                    email.isBlank() || fullName.isBlank() || password.isBlank() || priceHour.isBlank() -> {
                                        errorMessage = "Por favor completa todos los campos"
                                    }
                                    password != confirmPassword -> {
                                        errorMessage = "Las contraseñas no coinciden"
                                    }
                                    password.length < 6 -> {
                                        errorMessage = "La contraseña debe tener al menos 6 caracteres"
                                    }
                                    else -> {
                                        errorMessage = null
                                        authViewModel.register(email, fullName, password, priceHour)
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            enabled = authState !is AuthState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC), contentColor = Color(0xFF0F0F0F))
                        ) {
                            if (authState is AuthState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color(0xFF0F0F0F), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = registerButtonLabel, color = Color(0xFF0F0F0F))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(onClick = { onNavigateToLogin() }) {
                            Text("¿Ya tienes cuenta? Inicia sesión", color = Color(0xFFBDBDBD))
                        }
                    }
                }
            }
        }
    }
}
