package com.example.travellog

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travellog.ui.TravelViewModel
import com.example.travellog.ui.adapters.MemoryAdapter
import com.example.travellog.utils.DateFormatters
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class TripDetailActivity : AppCompatActivity() {
    private val viewModel: TravelViewModel by viewModels()
    private var tripId: Long = -1L
    private lateinit var emptyState: View
    private lateinit var adapter: MemoryAdapter

    private val addMemoryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) viewModel.loadTrip(tripId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trip_detail)

        tripId = intent.getLongExtra(EXTRA_TRIP_ID, -1L)
        if (tripId <= 0L) {
            finish()
            return
        }

        val toolbar = findViewById<MaterialToolbar>(R.id.detail_toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val recyclerView = findViewById<RecyclerView>(R.id.trip_memories_list)
        emptyState = findViewById(R.id.trip_memories_empty)
        adapter = MemoryAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        viewModel.selectedTrip.observe(this) { trip ->
            if (trip != null) {
                findViewById<TextView>(R.id.detail_trip_title).text = trip.title
                findViewById<TextView>(R.id.detail_trip_destination).text = trip.destination
                findViewById<TextView>(R.id.detail_trip_dates).text =
                    DateFormatters.range(this, trip.startDate, trip.endDate)
            }
        }
        viewModel.tripMemories.observe(this) { memories ->
            adapter.submitList(memories)
            emptyState.visibility = if (memories.isEmpty()) View.VISIBLE else View.GONE
        }

        findViewById<ExtendedFloatingActionButton>(R.id.add_memory_button).setOnClickListener {
            addMemoryLauncher.launch(
                Intent(this, AddMemoryActivity::class.java).putExtra(AddMemoryActivity.EXTRA_TRIP_ID, tripId)
            )
        }

        viewModel.loadTrip(tripId)
    }

    companion object {
        const val EXTRA_TRIP_ID = "extra_trip_id"
    }
}
