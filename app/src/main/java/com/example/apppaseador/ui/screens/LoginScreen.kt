package com.example.apppaseador.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.apppaseador.ui.viewmodel.AuthState
import com.example.apppaseador.ui.viewmodel.AuthViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Success -> {
                errorMessage = null
                onNavigateToHome()
                authViewModel.resetAuthState()
            }
            is AuthState.Error -> {
                errorMessage = state.message
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Iniciar Sesión") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F0F0F),
                    titleContentColor = Color(0xFFEFEFF1)
                )
            )
        }
    ) { paddingValues ->
        // Diseño reorganizado y centrado con mejor jerarquía
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF0F0F0F)),
            color = Color(0xFF0F0F0F)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Card centrada con ancho máximo para mayor legibilidad
                Card(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.92f)
                        .padding(8.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141414))
                ) {
                    Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        // Logo compacto en la parte superior, más distintivo
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1B1B1B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "App logo",
                                tint = Color(0xFFBB86FC),
                                modifier = Modifier.size(46.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val loginTitle = "Inicio de Sesión" // Cambiar nombre de variable para diferenciación
                        Text(text = loginTitle, style = MaterialTheme.typography.headlineMedium, color = Color(0xFFEFEFF1))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Accede a tu cuenta para comenzar", style = MaterialTheme.typography.bodySmall, color = Color(0xFFBDBDBD))

                        Spacer(modifier = Modifier.height(16.dp))

                        // Divider sutil para separar header del formulario
                        HorizontalDivider(color = Color(0xFF222222), thickness = 1.dp, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp))

                        // Campos con alineación consistente
                        Column(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email", color = Color(0xFFBDBDBD)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFFBB86FC), modifier = Modifier.size(24.dp))
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Contraseña", color = Color(0xFFBDBDBD)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Text(if (passwordVisible) "Ocultar" else "Mostrar", color = Color(0xFFBB86FC))
                                    }
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFBB86FC), modifier = Modifier.size(24.dp))
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = rememberMe,
                                        onCheckedChange = { rememberMe = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Color(0xFFBB86FC),
                                            uncheckedColor = Color.Transparent,
                                            checkmarkColor = Color.White
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Recordarme", color = Color(0xFFBDBDBD))
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                TextButton(onClick = { /* recuperar contraseña */ }) {
                                    Text("¿Olvidaste tu contraseña?", color = Color(0xFFBDBDBD))
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Mensaje de error centrado y discreto
                            errorMessage?.let {
                                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            // Botón principal
                            val loginButtonLabel = "Iniciar Sesión" // Cambiar nombre de variable para diferenciación
                            Button(
                                onClick = {
                                    if (email.isNotBlank() && password.isNotBlank()) {
                                        errorMessage = null
                                        authViewModel.login(email, password)
                                    } else {
                                        errorMessage = "Por favor completa todos los campos"
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                enabled = authState !is AuthState.Loading,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC), contentColor = Color(0xFF0F0F0F))
                            ) {
                                if (authState is AuthState.Loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF0F0F0F), modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("Iniciar Sesión", color = Color(0xFF0F0F0F))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(onClick = onNavigateToRegister, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                Text("Crear cuenta", color = Color(0xFFEFEFF1))
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Sección de alternativa con separador
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF222222))
                                Text(text = "  O continuar con  ", color = Color(0xFFBDBDBD), style = MaterialTheme.typography.bodySmall)
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF222222))
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Social / alternativas - centradas con fondo circular
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = CircleShape, color = Color(0xFF1B1B1B), modifier = Modifier.size(44.dp)) {
                                    IconButton(onClick = { /* Google login */ }) { Icon(Icons.Default.Person, contentDescription = "Google", tint = Color(0xFFBB86FC), modifier = Modifier.size(22.dp)) }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Surface(shape = CircleShape, color = Color(0xFF1B1B1B), modifier = Modifier.size(44.dp)) {
                                    IconButton(onClick = { /* Facebook login */ }) { Icon(Icons.Default.Email, contentDescription = "Facebook", tint = Color(0xFFBB86FC), modifier = Modifier.size(22.dp)) }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Surface(shape = CircleShape, color = Color(0xFF1B1B1B), modifier = Modifier.size(44.dp)) {
                                    IconButton(onClick = { /* Otro */ }) { Icon(Icons.Default.LocationOn, contentDescription = "Otro", tint = Color(0xFFBB86FC), modifier = Modifier.size(22.dp)) }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(text = "Al iniciar aceptas los términos y la política de privacidad.", color = Color(0xFF6D6D6D), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
    }
}
