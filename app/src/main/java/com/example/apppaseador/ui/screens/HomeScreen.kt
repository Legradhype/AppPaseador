package com.example.apppaseador.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.apppaseador.ui.viewmodel.AuthViewModel
import com.example.apppaseador.ui.viewmodel.WalkerViewModel
import com.example.apppaseador.ui.viewmodel.WalkerState
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    walkerViewModel: WalkerViewModel,
    walkViewModel: com.example.apppaseador.ui.viewmodel.WalkViewModel,
    onNavigateToWalks: () -> Unit,
    onNavigateToReviews: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val isAvailable by walkerViewModel.isAvailable.collectAsState()
    val walkerState by walkerViewModel.walkerState.collectAsState()
    val hasActiveWalks by walkViewModel.hasActiveWalks.collectAsState()
    var hasLocationPermission by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(Unit) {
        hasLocationPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasLocationPermission) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Observar errores del estado
    LaunchedEffect(walkerState) {
        if (walkerState is WalkerState.Error) {
            showError = (walkerState as WalkerState.Error).message
        }
    }

    // Send location every 3 minutes when available OR when there are active walks
    LaunchedEffect(isAvailable, hasActiveWalks, hasLocationPermission) {
        // Cargar paseos aceptados periódicamente para actualizar el estado de paseos activos
        while (isActive) {
            walkViewModel.loadAcceptedWalks()
            delay(30 * 1000) // Actualizar cada 30 segundos
        }
    }

    LaunchedEffect(isAvailable, hasActiveWalks, hasLocationPermission) {
        if ((isAvailable || hasActiveWalks) && hasLocationPermission) {
            while (isActive) {
                try {
                    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                        location?.let {
                            println("HomeScreen: Enviando ubicación: lat=${it.latitude}, lng=${it.longitude}")
                            walkerViewModel.updateLocation(it.latitude, it.longitude)
                        }
                    }
                } catch (_: SecurityException) {
                    // Handle permission error
                }
                delay(3 * 60 * 1000) // 3 minutes
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inicio - Paseador") },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        },
        snackbarHost = {
            if (showError != null) {
                Snackbar(
                    action = {
                        TextButton(onClick = { showError = null }) {
                            Text("OK")
                        }
                    },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(showError ?: "")
                }
            }
        }
    ) { paddingValues ->
        // Reemplazo del contenido principal por un diseño más atractivo sin cambiar la lógica
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Encabezado con tarjeta
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Indicador circular de disponibilidad
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(if (isAvailable) Color(0xFF4CAF50) else Color(0xFF9E9E9E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAvailable) Icons.Default.CheckCircle else Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¡Hola, Paseador!",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isAvailable) "Estás marcado como disponible" else "No estás disponible",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Toggle dentro de la tarjeta para mayor visibilidad
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text(text = "Disponibilidad", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.width(12.dp))

                            if (walkerState is WalkerState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            }

                            Switch(
                                checked = isAvailable,
                                enabled = walkerState !is WalkerState.Loading,
                                onCheckedChange = { newValue ->
                                    if (newValue && !hasLocationPermission) {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    } else {
                                        walkerViewModel.updateAvailability(newValue)
                                    }
                                },
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        if (isAvailable && !hasLocationPermission) {
                            Text(
                                text = "Se requiere permiso de ubicación",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Accesos rápidos: Tres botones grandes
            Column(modifier = Modifier.fillMaxWidth()) {
                ElevatedButton(
                    onClick = onNavigateToWalks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Mis Paseos", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(12.dp))

                ElevatedButton(
                    onClick = onNavigateToReviews,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Mis Reviews", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(12.dp))

                ElevatedButton(
                    onClick = onNavigateToProfile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Mi Perfil", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Pequeña tarjeta informativa
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Última sincronización", style = MaterialTheme.typography.bodySmall)
                        Text("Actualiza tu ubicación periódicamente mientras estás disponible.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
