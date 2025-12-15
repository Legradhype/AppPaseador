package com.example.apppaseador.data.repository

import com.example.apppaseador.data.api.RetrofitClient
import com.example.apppaseador.data.model.Review

object ReviewRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun getReviews(): Result<List<Review>> {
        return try {
            val response = apiService.getReviews()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getReviewById(id: Int): Result<Review> {
        return try {
            val response = apiService.getReviewById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

