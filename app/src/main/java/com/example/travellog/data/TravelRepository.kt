package com.example.travellog.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TravelRepository(context: Context) {
    private val database = TravelDatabase(context.applicationContext)

    suspend fun getTrips(): List<Trip> = withContext(Dispatchers.IO) {
        database.getTrips()
    }

    suspend fun getTrip(id: Long): Trip? = withContext(Dispatchers.IO) {
        database.getTrip(id)
    }

    suspend fun addTrip(trip: Trip): Long = withContext(Dispatchers.IO) {
        database.insertTrip(trip)
    }

    suspend fun getMemoriesForTrip(tripId: Long): List<MemoryRecord> = withContext(Dispatchers.IO) {
        database.getMemoriesForTrip(tripId)
    }

    suspend fun getHistory(): List<MemoryRecord> = withContext(Dispatchers.IO) {
        database.getAllMemories()
    }

    suspend fun addMemory(memory: MemoryRecord): Long = withContext(Dispatchers.IO) {
        database.insertMemory(memory)
    }
}
