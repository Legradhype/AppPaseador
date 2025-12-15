package com.example.apppaseador.data.repository

import com.example.apppaseador.data.api.RetrofitClient
import com.example.apppaseador.data.model.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

object WalkerRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun getCurrentWalker(): Result<Walker> {
        return try {
            val response = apiService.getCurrentWalker()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                val errorMessage = "Error ${response.code()}: ${response.message()}"
                println("WalkerRepository.getCurrentWalker error: $errorMessage - $errorBody")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            println("WalkerRepository.getCurrentWalker exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun updateAvailability(available: Boolean): Result<Walker> {
        return try {
            // Convertir Boolean a Int: true = 1, false = 0
            val isAvailable = if (available) 1 else 0
            val response = apiService.updateAvailability(AvailabilityRequest(isAvailable))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                val errorMessage = "Error ${response.code()}: ${response.message()} - $errorBody"
                println("WalkerRepository.updateAvailability error: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            println("WalkerRepository.updateAvailability exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun updateLocation(latitude: Double, longitude: Double): Result<Unit> {
        return try {
            val response = apiService.updateLocation(LocationUpdate(latitude, longitude))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadWalkerPhoto(photoBytes: ByteArray): Result<Walker> {
        return try {
            val requestBody = photoBytes.toRequestBody("image/jpeg".toMediaType())
            val photoPart = MultipartBody.Part.createFormData("photo", "profile.jpg", requestBody)

            val response = apiService.uploadWalkerPhoto(photoPart)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                val errorMessage = "Error ${response.code()}: ${response.message()} - $errorBody"
                println("WalkerRepository.uploadWalkerPhoto error: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            println("WalkerRepository.uploadWalkerPhoto exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

