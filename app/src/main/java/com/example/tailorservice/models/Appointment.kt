package com.example.tailorservice.models

data class Appointment(
    val id: String = "",
    val customerId: String = "",
    var customerName: String = "",
    val tailorId: String = "",
    val tailorName: String = "",
    val date: String = "",
    val time: String = "",
    val description: String = "",
    var status: String = "pending" // pending, approved, in_progress, completed, rejected
)