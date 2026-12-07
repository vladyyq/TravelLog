package com.example.travellog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.travellog.data.MemoryRecord
import com.example.travellog.data.TravelRepository
import com.example.travellog.data.Trip
import kotlinx.coroutines.launch

class TravelViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TravelRepository(application)

    private val _trips = MutableLiveData<List<Trip>>(emptyList())
    val trips: LiveData<List<Trip>> = _trips

    private val _history = MutableLiveData<List<MemoryRecord>>(emptyList())
    val history: LiveData<List<MemoryRecord>> = _history

    private val _selectedTrip = MutableLiveData<Trip?>()
    val selectedTrip: LiveData<Trip?> = _selectedTrip

    private val _tripMemories = MutableLiveData<List<MemoryRecord>>(emptyList())
    val tripMemories: LiveData<List<MemoryRecord>> = _tripMemories

    fun refreshTrips() {
        viewModelScope.launch {
            _trips.value = repository.getTrips()
        }
    }

    fun refreshHistory() {
        viewModelScope.launch {
            _history.value = repository.getHistory()
        }
    }

    fun createTrip(trip: Trip, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.addTrip(trip)
            refreshTrips()
            onCreated(id)
        }
    }

    fun loadTrip(tripId: Long) {
        viewModelScope.launch {
            _selectedTrip.value = repository.getTrip(tripId)
            _tripMemories.value = repository.getMemoriesForTrip(tripId)
        }
    }
}
