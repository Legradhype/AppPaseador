package com.example.apppaseador.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apppaseador.ui.viewmodel.ReviewViewModel
import com.example.apppaseador.ui.viewmodel.WalkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewDetailScreen(
    reviewId: Int,
    reviewViewModel: ReviewViewModel,
    walkViewModel: WalkViewModel,
    onNavigateToWalk: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val selectedReview by reviewViewModel.selectedReview.collectAsState()
    val reviewDetailTitle = "Detalle de la Reseña" // Cambiar nombre de variable para diferenciación

    LaunchedEffect(reviewId) {
        reviewViewModel.loadReviewById(reviewId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Review") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        selectedReview?.let { review ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = reviewDetailTitle,
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            repeat(5) { index ->
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Star ${index + 1}",
                                    tint = if (index < (review.rating ?: 0)) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                    },
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Text(
                            text = "${review.rating ?: 0} de 5 estrellas",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        HorizontalDivider()

                        Spacer(modifier = Modifier.height(16.dp))

                        review.comment?.let { comment ->
                            Text(
                                text = "Comentario:",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = comment,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Fecha: ${review.created_at ?: "N/A"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                review.walk_id?.let { walkId ->
                    Button(
                        onClick = {
                            walkViewModel.setSelectedWalk(null)
                            onNavigateToWalk(walkId)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver Paseo Relacionado")
                    }
                }
            }
        } ?: Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            reviewViewModel.clearSelectedReview()
        }
    }
}
