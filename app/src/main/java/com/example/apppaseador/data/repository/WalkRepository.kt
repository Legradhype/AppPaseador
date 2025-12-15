package com.example.apppaseador.data.repository

import com.example.apppaseador.data.api.RetrofitClient
import com.example.apppaseador.data.model.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

object WalkRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun getPendingWalks(): Result<List<Walk>> {
        return try {
            val response = apiService.getPendingWalks()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAcceptedWalks(): Result<List<Walk>> {
        return try {
            val response = apiService.getAcceptedWalks()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWalkHistory(): Result<List<Walk>> {
        return try {
            val response = apiService.getWalkHistory()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWalkById(id: Int): Result<Walk> {
        return try {
            val response = apiService.getWalkById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun acceptWalk(id: Int): Result<Walk> {
        return try {
            val response = apiService.acceptWalk(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rejectWalk(id: Int): Result<Walk> {
        return try {
            val response = apiService.rejectWalk(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun startWalk(id: Int): Result<Walk> {
        return try {
            val response = apiService.startWalk(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun endWalk(id: Int): Result<Walk> {
        return try {
            val response = apiService.endWalk(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadWalkPhoto(id: Int, photoBase64: String): Result<WalkPhoto> {
        return try {
            println("WalkRepository: Subiendo foto para walk $id")
            println("WalkRepository: Tamaño Base64: ${photoBase64.length} caracteres")

            // Convertir Base64 a bytes (decodificar)
            val photoBytes = android.util.Base64.decode(photoBase64, android.util.Base64.NO_WRAP)
            println("WalkRepository: Tamaño archivo: ${photoBytes.size} bytes")

            // Crear RequestBody desde los bytes como imagen JPEG
            val requestBody = photoBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())

            // Crear MultipartBody.Part como si fuera un archivo real
            val photoPart = okhttp3.MultipartBody.Part.createFormData(
                "photo",           // Nombre del campo
                "photo.jpg",       // Nombre del archivo
                requestBody        // Contenido como bytes
            )

            val response = apiService.uploadWalkPhoto(id, photoPart)
            if (response.isSuccessful) {
                // Crear un WalkPhoto dummy ya que el servidor puede devolver formato diferente
                val photo = WalkPhoto(
                    id = 0,
                    walk_id = id,
                    photo = photoBase64,
                    created_at = null
                )
                Result.success(photo)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                println("WalkRepository.uploadWalkPhoto error response: $errorBody")
                Result.failure(Exception("Error ${response.code()}: ${response.message()} - $errorBody"))
            }
        } catch (e: Exception) {
            println("WalkRepository.uploadWalkPhoto exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun getWalkPhotos(id: Int): Result<List<WalkPhoto>> {
        return try {
            val response = apiService.getWalkPhotos(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            println("WalkRepository.getWalkPhotos exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

