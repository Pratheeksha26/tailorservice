package com.example.tailorservice.models

data class Tailor(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val specialization: String = "",
    val experience: String = "",
    val address: String = "",
    val rating: Float = 0f,
    val isAvailable: Boolean = true
)