package com.example.apppaseador.data.api

import com.example.apppaseador.data.model.*
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth endpoints
    @POST("auth/walkerlogin")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/walkerregister")
    suspend fun register(@Body request: RegisterRequest): Response<Walker>

    // Walker endpoints
    @GET("me")
    suspend fun getCurrentWalker(): Response<Walker>

    @POST("walkers/availability")
    suspend fun updateAvailability(@Body request: AvailabilityRequest): Response<Walker>

    @POST("walkers/location")
    suspend fun updateLocation(@Body location: LocationUpdate): Response<Unit>

    @Multipart
    @POST("walkers/photo")
    suspend fun uploadWalkerPhoto(@Part photo: MultipartBody.Part): Response<Walker>

    // Walks endpoints
    @GET("walks/pending")
    suspend fun getPendingWalks(): Response<List<Walk>>

    @GET("walks/accepted")
    suspend fun getAcceptedWalks(): Response<List<Walk>>

    @GET("walks")
    suspend fun getWalkHistory(): Response<List<Walk>>

    @GET("walks/{id}")
    suspend fun getWalkById(@Path("id") id: Int): Response<Walk>

    @POST("walks/{id}/accept")
    suspend fun acceptWalk(@Path("id") id: Int): Response<Walk>

    @POST("walks/{id}/reject")
    suspend fun rejectWalk(@Path("id") id: Int): Response<Walk>

    @POST("walks/{id}/start")
    suspend fun startWalk(@Path("id") id: Int): Response<Walk>

    @POST("walks/{id}/end")
    suspend fun endWalk(@Path("id") id: Int): Response<Walk>

    @Multipart
    @POST("walks/{id}/photo")
    suspend fun uploadWalkPhoto(
        @Path("id") id: Int,
        @Part photo: MultipartBody.Part
    ): Response<ResponseBody>

    @GET("walks/{id}/photos")
    suspend fun getWalkPhotos(@Path("id") id: Int): Response<List<WalkPhoto>>

    // Reviews endpoints
    @GET("reviews")
    suspend fun getReviews(): Response<List<Review>>

    @GET("reviews/{id}")
    suspend fun getReviewById(@Path("id") id: Int): Response<Review>
}

