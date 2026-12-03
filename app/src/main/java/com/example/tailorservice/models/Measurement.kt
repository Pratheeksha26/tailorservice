package com.example.tailorservice.models

data class Measurement(
    val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val lastUpdated: Long = System.currentTimeMillis(),

    // Upper body measurements
    val chest: Float = 0f,
    val waist: Float = 0f,
    val hips: Float = 0f,
    val shoulders: Float = 0f,
    val sleeveLength: Float = 0f,
    val armLength: Float = 0f,
    val bicep: Float = 0f,
    val wrist: Float = 0f,
    val neck: Float = 0f,
    val shirtLength: Float = 0f,
    val backWidth: Float = 0f,

    // Lower body measurements
    val thigh: Float = 0f,
    val calf: Float = 0f,
    val inseam: Float = 0f,
    val outseam: Float = 0f,
    val hipWidth: Float = 0f,
    val knee: Float = 0f,
    val ankle: Float = 0f,

    // Additional notes
    val notes: String = ""
)