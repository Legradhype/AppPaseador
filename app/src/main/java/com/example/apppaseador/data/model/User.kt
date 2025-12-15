package com.example.apppaseador.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String?,
    val walker: Walker?
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val price_hour: String
)

data class Walker(
    val id: Int = 0,
    val name: String? = null,
    val email: String? = null,
    val role: String? = null,
    @SerializedName("photoUrl")
    val photoUrl: String? = null,
    @SerializedName("is_available")
    val isAvailable: Int = 0  // 0 = no disponible, 1 = disponible
) {
    // Helper para trabajar con Boolean en la UI
    val available: Boolean
        get() = isAvailable == 1

    // Helper para compatibilidad con código antiguo
    val photo: String?
        get() = photoUrl

    val full_name: String?
        get() = name
}

data class AvailabilityRequest(
    @SerializedName("is_available")
    val isAvailable: Int  // 0 o 1
)

