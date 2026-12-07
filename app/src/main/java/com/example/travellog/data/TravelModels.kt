package com.example.travellog.data

data class Trip(
    val id: Long = 0,
    val title: String,
    val destination: String,
    val startDate: String,
    val endDate: String
)

data class MemoryRecord(
    val id: Long = 0,
    val tripId: Long,
    val tripTitle: String,
    val date: String,
    val note: String,
    val photoPath: String?,
    val location: String?
)
