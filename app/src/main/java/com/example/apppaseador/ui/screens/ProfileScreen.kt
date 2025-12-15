package com.example.apppaseador.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.apppaseador.data.model.Walker
import com.example.apppaseador.data.repository.WalkerRepository
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var walker by remember { mutableStateOf<Walker?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var uploadSuccess by remember { mutableStateOf<String?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val scope = rememberCoroutineScope()

    // Función para procesar la imagen
    val processImage: (Uri) -> Unit = { uri ->
        scope.launch {
            try {
                isUploadingPhoto = true
                uploadSuccess = null
                errorMessage = null

                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                val outputStream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
                val photoBytes = outputStream.toByteArray()

                val result = WalkerRepository.uploadWalkerPhoto(photoBytes)
                result.onSuccess { updatedWalker ->
                    walker = updatedWalker
                    uploadSuccess = "Foto actualizada exitosamente"
                    isUploadingPhoto = false
                }.onFailure { exception ->
                    errorMessage = "Error al subir foto: ${exception.message}"
                    isUploadingPhoto = false
                }
            } catch (e: Exception) {
                errorMessage = "Error al procesar imagen: ${e.message}"
                isUploadingPhoto = false
            }
        }
    }

    // Launcher para la galería
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { processImage(it) }
    }

    // Launcher para la cámara
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            tempPhotoUri?.let { processImage(it) }
        }
    }

    // Función para abrir la cámara
    val openCamera: () -> Unit = {
        val photoFile = File(context.cacheDir, "profile_photo_${System.currentTimeMillis()}.jpg")
        tempPhotoUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
        cameraLauncher.launch(tempPhotoUri)
    }

    // Launcher para solicitar permiso de cámara
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            openCamera()
        } else {
            errorMessage = "Se necesita permiso de cámara para tomar fotos"
        }
    }


    LaunchedEffect(Unit) {
        scope.launch {
            isLoading = true
            val result = WalkerRepository.getCurrentWalker()
            result.onSuccess { walkerData ->
                walker = walkerData
                isLoading = false
            }.onFailure { exception ->
                errorMessage = exception.message
                isLoading = false
            }
        }
    }

    // Diálogo para seleccionar fuente de foto
    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Cambiar Foto de Perfil") },
            text = { Text("¿De dónde quieres obtener la foto?") },
            confirmButton = {
                TextButton(onClick = {
                    showPhotoSourceDialog = false
                    photoPickerLauncher.launch("image/*")
                }) {
                    Text("Galería")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPhotoSourceDialog = false
                    // Solicitar permiso de cámara
                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                }) {
                    Text("Cámara")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF0F0F0F))
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFFBB86FC)
                    )
                }
                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error al cargar el perfil",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFF6B6B)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage ?: "Error desconocido",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFBDBDBD)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                val result = WalkerRepository.getCurrentWalker()
                                result.onSuccess { walkerData ->
                                    walker = walkerData
                                    isLoading = false
                                }.onFailure { exception ->
                                    errorMessage = exception.message
                                    isLoading = false
                                }
                            }
                        }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC))) {
                            Text("Reintentar", color = Color.Black)
                        }
                    }
                }
                walker != null -> {
                    // REEMPLAZO: Nuevo layout oscuro y profesional para el perfil
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header: foto + nombre + acciones
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Imagen circular grande
                            Box(modifier = Modifier.size(140.dp), contentAlignment = Alignment.BottomEnd) {
                                Card(
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(CircleShape),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A))
                                ) {
                                    AsyncImage(
                                        model = "${walker?.photoUrl}?t=${System.currentTimeMillis()}",
                                        contentDescription = "Foto de perfil",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Botón flotante más grande y visible
                                FloatingActionButton(
                                    onClick = { },
                                    modifier = Modifier
                                        .offset(x = (-8).dp, y = (-8).dp)
                                        .size(48.dp),
                                    containerColor = Color(0xFFBB86FC),
                                    contentColor = Color(0xFF0F0F0F)
                                ) {
                                    if (isUploadingPhoto) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color(0xFF0F0F0F))
                                    } else {
                                        Icon(Icons.Filled.Edit, contentDescription = "Cambiar foto", modifier = Modifier.size(20.dp), tint = Color(0xFF0F0F0F))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = walker?.name ?: "Sin nombre", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFFEFEFF1))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = walker?.email ?: "Sin email", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBDBDBD))

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = Color(0xFFBB86FC), shape = RoundedCornerShape(8.dp)) {
                                        Text(text = "Paseador", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color(0xFF0F0F0F))
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Estado disponibilidad / pequeño indicador
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Disponible", color = Color(0xFFBDBDBD))
                                    }
                                }
                            }

                            // Acción rápida: editar perfil
                            IconButton(onClick = { /* abrir edición */ }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar perfil", tint = Color(0xFFEFEFF1))
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Tarjetas: Stats y detalles
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Paseos", style = MaterialTheme.typography.titleMedium, color = Color(0xFFBB86FC))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("12", style = MaterialTheme.typography.headlineSmall, color = Color(0xFFEFEFF1))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Aceptados", style = MaterialTheme.typography.bodySmall, color = Color(0xFFBDBDBD))
                                }
                            }

                            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Valoración", style = MaterialTheme.typography.titleMedium, color = Color(0xFFBB86FC))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("4.8", style = MaterialTheme.typography.headlineSmall, color = Color(0xFFEFEFF1))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Promedio", style = MaterialTheme.typography.bodySmall, color = Color(0xFFBDBDBD))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Información personal ampliada con iconos
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Información Personal", style = MaterialTheme.typography.titleMedium, color = Color(0xFFBB86FC), fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(onClick = { /* editar info */ }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Color(0xFFEFEFF1))
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                ProfileInfoRow(label = "Email", value = walker?.email ?: "No disponible")
                                Spacer(modifier = Modifier.height(8.dp))
                                // Mostrar rol y ID (campos disponibles en el modelo Walker)
                                ProfileInfoRow(label = "Rol", value = walker?.role ?: "No disponible")
                                Spacer(modifier = Modifier.height(8.dp))
                                ProfileInfoRow(label = "ID", value = walker?.id?.toString() ?: "-")
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Botones de acciones rápidas
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = { /* ver paseos */ }, modifier = Modifier.weight(1f)) {
                                Text("Mis Paseos")
                            }
                            OutlinedButton(onClick = { /* ver reviews */ }, modifier = Modifier.weight(1f)) {
                                Text("Mis Reviews")
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Footer: pequeños mensajes
                        uploadSuccess?.let { msg ->
                            Text(text = msg, color = Color(0xFFEFEFF1))
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFBDBDBD)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFEFEFF1)
        )
    }
}
