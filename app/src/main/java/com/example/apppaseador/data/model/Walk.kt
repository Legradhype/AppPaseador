package com.example.apppaseador.data.model

import com.google.gson.annotations.SerializedName

data class Walk(
    val id: Int = 0,
    val owner_id: Int? = null,
    val walker_id: Int? = null,
    val pet_id: Int? = null,
    val user_address_id: Int? = null,
    val status: String? = null,
    val scheduled_at: String? = null,
    val duration_minutes: Int? = null,
    val notes: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
    val pet: Pet? = null,
    val owner: Owner? = null,
    val walker: Walker? = null,
    val address: Address? = null,
    val photos: List<WalkPhoto>? = null
) {
    // Helpers para compatibilidad con UI antigua
    val scheduled_date: String?
        get() = scheduled_at?.split(" ")?.firstOrNull()

    val scheduled_time: String?
        get() = scheduled_at?.split(" ")?.lastOrNull()
}

data class Pet(
    val id: Int = 0,
    val owner_id: Int? = null,
    val name: String? = null,
    val species: String? = null,
    val notes: String? = null,
    @SerializedName("photoUrl")
    val photoUrl: String? = null
) {
    // Helper para compatibilidad
    val breed: String?
        get() = species

    val photo: String?
        get() = photoUrl

    val age: Int?
        get() = null // La API no devuelve edad
}

data class Owner(
    val id: Int = 0,
    val name: String? = null,
    val email: String? = null,
    val role: String? = null,
    @SerializedName("photoUrl")
    val photoUrl: String? = null
)

data class Address(
    val id: Int = 0,
    val owner_id: Int? = null,
    val label: String? = null,
    val address: String? = null,
    val lat: String? = null,
    val lng: String? = null
)

data class WalkPhoto(
    val id: Int = 0,
    val walk_id: Int? = null,
    val photo: String? = null,
    val taken_at: String? = null,
    val photoUrl: String? = null,
    val created_at: String? = null
)

data class WalkPhotoRequest(
    val photo: String
)

