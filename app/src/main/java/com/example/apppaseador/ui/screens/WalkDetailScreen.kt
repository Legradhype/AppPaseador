package com.example.apppaseador.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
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
import coil.compose.AsyncImage
import com.example.apppaseador.ui.viewmodel.WalkActionState
import com.example.apppaseador.ui.viewmodel.WalkViewModel
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkDetailScreen(
    walkId: Int,
    walkViewModel: WalkViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val selectedWalk by walkViewModel.selectedWalk.collectAsState()
    val actionState by walkViewModel.walkActionState.collectAsState()
    val walkPhotos by walkViewModel.walkPhotos.collectAsState()
    var showPhotoDialog by remember { mutableStateOf(false) }
    var photoBase64 by remember { mutableStateOf<String?>(null) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    // Launcher para permisos de almacenamiento
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showPhotoDialog = true
        } else {
            showPermissionDialog = true
        }
    }

    // Launcher para seleccionar imagen de galería
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)

                // Comprimir la imagen más para reducir tamaño
                val outputStream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
                val byteArray = outputStream.toByteArray()

                // Usar NO_WRAP para evitar saltos de línea en el Base64
                val base64String = Base64.encodeToString(byteArray, Base64.NO_WRAP)

                // Enviar solo el Base64 sin prefijo
                photoBase64 = base64String

                println("Foto codificada, tamaño: ${base64String.length} caracteres")
            } catch (e: Exception) {
                println("Error al codificar imagen: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    // Launcher para tomar foto con cámara
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            try {
                val outputStream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
                val byteArray = outputStream.toByteArray()

                val base64String = Base64.encodeToString(byteArray, Base64.NO_WRAP)
                photoBase64 = base64String

                println("Foto tomada, tamaño: ${base64String.length} caracteres")
            } catch (e: Exception) {
                println("Error al procesar foto: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(walkId) {
        walkViewModel.loadWalkById(walkId)
        walkViewModel.loadWalkPhotos(walkId)
    }

    LaunchedEffect(actionState) {
        when (actionState) {
            is WalkActionState.Success -> {
                walkViewModel.resetActionState()
                walkViewModel.loadWalkById(walkId)
            }
            is WalkActionState.PhotoUploaded -> {
                showPhotoDialog = false
                photoBase64 = null
                walkViewModel.resetActionState()
            }
            else -> {}
        }
    }

    // Dialog de permisos
    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Permiso Necesario") },
            text = {
                Text("La aplicación necesita permiso para acceder a las fotos. Por favor, activa el permiso en Ajustes.")
            },
            confirmButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Entendido")
                }
            }
        )
    }

    // Dialog de selección de foto
    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = {
                showPhotoDialog = false
                photoBase64 = null
            },
            title = { Text("Subir Foto del Paseo") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Elige cómo agregar la foto:")

                    // Botón para galería
                    OutlinedButton(
                        onClick = {
                            imagePickerLauncher.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📷 Seleccionar de Galería")
                    }

                    // Botón para cámara
                    OutlinedButton(
                        onClick = {
                            takePictureLauncher.launch(null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📸 Tomar Foto")
                    }

                    photoBase64?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "✓ Foto seleccionada",
                                modifier = Modifier.padding(8.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        photoBase64?.let {
                            walkViewModel.uploadWalkPhoto(walkId, it)
                        }
                    },
                    enabled = photoBase64 != null && actionState !is WalkActionState.Loading
                ) {
                    if (actionState is WalkActionState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    } else {
                        Text("Subir")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPhotoDialog = false
                    photoBase64 = null
                }) {
                    Text("Cancelar")
                }
            }
        )
    }

    val walkDetailTitle = "Detalle del Paseo" // Cambiar nombre de variable para diferenciación

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(walkDetailTitle, color = Color(0xFFEFEFF1)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color(0xFFBB86FC))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F0F0F)
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF121212))
        ) {
            when {
                // selectedWalk es nulo mientras se carga
                selectedWalk == null -> {
                    // Mostrar un indicador de carga mientras se obtiene la información
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFFBB86FC)
                    )
                }
                // Si hay un error, mostrar mensaje de error
                actionState is WalkActionState.Error -> {
                    val errorMessage = (actionState as WalkActionState.Error).message
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error al cargar el detalle del paseo",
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
                        Button(onClick = { /* Retry logic */ }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC))) {
                            Text("Reintentar", color = Color.Black)
                        }
                    }
                }
                // Si todo está bien, mostrar los detalles del paseo
                else -> {
                    val walk = selectedWalk!!

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Paseo #${walk.id}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFEFEFF1)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Fecha: ${walk.scheduled_date}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFBDBDBD)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Duración: ${walk.duration_minutes} minutos",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFBDBDBD)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Estado: ${when (walk.status) {
                                            "pending" -> "Pendiente"
                                            "accepted" -> "Aceptado"
                                            "in_progress" -> "En Curso"
                                            "completed" -> "Completado"
                                            "finished" -> "Finalizado"
                                            "rejected" -> "Rechazado"
                                            else -> walk.status ?: "Desconocido"
                                        }}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFBDBDBD)
                                    )
                                }
                            }
                        }

                        item {
                            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                            val isToday = walk.scheduled_date == today
                            val walkStatus = walk.status ?: "unknown"

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = when (walkStatus) {
                                        "accepted" -> MaterialTheme.colorScheme.primaryContainer
                                        "in_progress" -> MaterialTheme.colorScheme.tertiaryContainer
                                        "completed", "finished" -> MaterialTheme.colorScheme.surfaceVariant
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Estado del Paseo",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = when (walkStatus) {
                                                    "accepted" -> "Aceptado"
                                                    "in_progress" -> "En Curso"
                                                    "completed" -> "Completado"
                                                    "finished" -> "Finalizado"
                                                    "pending" -> "Pendiente"
                                                    "rejected" -> "Rechazado"
                                                    else -> walkStatus.replaceFirstChar { it.uppercase() }
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        if (isToday) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Text(
                                                    text = "HOY",
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider()


                                    when (walkStatus) {
                                        "accepted" -> {
                                            if (isToday) {
                                                Button(
                                                    onClick = { walkViewModel.startWalk(walkId) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    enabled = actionState !is WalkActionState.Loading
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.PlayArrow,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("Iniciar Paseo Ahora")
                                                }

                                                Text(
                                                    text = "Este paseo está programado para hoy. Puedes iniciarlo cuando estés listo.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            } else {
                                                Text(
                                                    text = "Este paseo está aceptado pero no es para hoy. Podrás iniciarlo el día programado.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        "in_progress" -> {
                                            Text(
                                                text = "Paseo en curso",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.tertiary
                                            )

                                            Text(
                                                text = "Tu ubicación se está enviando automáticamente cada 3 minutos mientras el paseo esté activo.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )

                                            Button(
                                                onClick = {

                                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {

                                                        permissionLauncher.launch(android.Manifest.permission.READ_MEDIA_IMAGES)
                                                    } else {

                                                        permissionLauncher.launch(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                enabled = actionState !is WalkActionState.Loading
                                            ) {
                                                Text(" Subir Foto del Paseo")
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Button(
                                                onClick = { walkViewModel.endWalk(walkId) },
                                                modifier = Modifier.fillMaxWidth(),
                                                enabled = actionState !is WalkActionState.Loading,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.tertiary
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Finalizar Paseo")
                                            }
                                        }
                                        "completed" -> {
                                            Text(
                                                text = "Este paseo ha sido completado.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (actionState is WalkActionState.Loading) {
                                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    }

                                    if (actionState is WalkActionState.Error) {
                                        Text(
                                            text = (actionState as WalkActionState.Error).message,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        // Photos from walk
                        if (walkPhotos.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Fotos del Paseo (${walkPhotos.size})",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }

                            items(walkPhotos) { photo ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    Column {
                                        AsyncImage(
                                            model = photo.photoUrl,
                                            contentDescription = "Foto del paseo",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(250.dp),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                        photo.taken_at?.let { takenAt ->
                                            Text(
                                                text = "Subida: $takenAt",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
