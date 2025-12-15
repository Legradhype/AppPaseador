package com.example.apppaseador.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apppaseador.data.model.Review
import com.example.apppaseador.ui.viewmodel.ReviewState
import com.example.apppaseador.ui.viewmodel.ReviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(
    reviewViewModel: ReviewViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val reviewState by reviewViewModel.reviewState.collectAsState()
    val currentReviewState = reviewState // Crear una variable temporal para evitar problemas de smart cast

    LaunchedEffect(Unit) {
        reviewViewModel.loadReviews()
    }

    val reviewsTitle = "Reseñas" // Cambiar nombre de variable para diferenciación

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reseñas", color = Color(0xFFEFEFF1)) },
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
            val isLoading = reviewState is ReviewState.Loading
            val errorMessage = (reviewState as? ReviewState.Error)?.message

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
                            text = "Error al cargar las reseñas",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFF6B6B)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFBDBDBD)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { reviewViewModel.loadReviews() }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC))) {
                            Text("Reintentar", color = Color.Black)
                        }
                    }
                }
                currentReviewState is ReviewState.Success && currentReviewState.reviews.isNotEmpty() -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(currentReviewState.reviews) { review ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Paseo #${review.walk_id ?: "N/A"}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFEFEFF1)
                                        )
                                        Text(
                                            text = "${review.rating ?: 0} estrellas",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFFBB86FC)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = review.comment ?: "Sin comentario",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFFBDBDBD)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Fecha: ${review.created_at ?: "N/A"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFBDBDBD)
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text(
                        text = "No hay reseñas disponibles",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFBDBDBD),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}
