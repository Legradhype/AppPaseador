package com.example.apppaseador.data.model

data class Review(
    val id: Int = 0,
    val walk_id: Int? = null,
    val rating: Int? = null,
    val comment: String? = null,
    val created_at: String? = null,
    val walk: Walk? = null
)

