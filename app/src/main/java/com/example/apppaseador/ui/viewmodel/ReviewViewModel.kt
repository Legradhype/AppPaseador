package com.example.apppaseador.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppaseador.data.model.Review
import com.example.apppaseador.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ReviewState {
    object Idle : ReviewState()
    object Loading : ReviewState()
    data class Success(val reviews: List<Review>) : ReviewState()
    data class Error(val message: String) : ReviewState()
}

class ReviewViewModel : ViewModel() {

    private val _reviewState = MutableStateFlow<ReviewState>(ReviewState.Idle)
    val reviewState: StateFlow<ReviewState> = _reviewState.asStateFlow()

    private val _selectedReview = MutableStateFlow<Review?>(null)
    val selectedReview: StateFlow<Review?> = _selectedReview.asStateFlow()

    fun loadReviews() {
        viewModelScope.launch {
            _reviewState.value = ReviewState.Loading

            val result = ReviewRepository.getReviews()
            result.onSuccess { reviews ->
                _reviewState.value = ReviewState.Success(reviews.sortedByDescending { it.created_at })
            }.onFailure { exception ->
                _reviewState.value = ReviewState.Error(exception.message ?: "Error al cargar reviews")
            }
        }
    }

    fun loadReviewById(id: Int) {
        viewModelScope.launch {
            val result = ReviewRepository.getReviewById(id)
            result.onSuccess { review ->
                _selectedReview.value = review
            }.onFailure {
                _selectedReview.value = null
            }
        }
    }

    fun clearSelectedReview() {
        _selectedReview.value = null
    }
}

