package com.example.tailorservice.models

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val userId: String = "",
    val createdAt: Long = 0,
    val userType: String = "", // "admin", "tailor", "customer"

    // Tailor-specific fields
    val specialization: String = "",
    val experience: String = "",
    val isAvailable: Boolean = true,
    val rating: Double = 0.0
)