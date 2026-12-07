package com.example.travellog.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.travellog.R
import com.example.travellog.data.Trip
import com.example.travellog.utils.DateFormatters
import com.google.android.material.card.MaterialCardView

class TripAdapter(
    private val onClick: (Trip) -> Unit
) : RecyclerView.Adapter<TripAdapter.TripViewHolder>() {
    private var items: List<Trip> = emptyList()

    fun submitList(value: List<Trip>) {
        items = value
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TripViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_trip, parent, false)
        return TripViewHolder(view)
    }

    override fun onBindViewHolder(holder: TripViewHolder, position: Int) {
        holder.bind(items[position], onClick)
    }

    override fun getItemCount(): Int = items.size

    class TripViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val card = view as MaterialCardView
        private val title = view.findViewById<TextView>(R.id.trip_title)
        private val destination = view.findViewById<TextView>(R.id.trip_destination)
        private val dates = view.findViewById<TextView>(R.id.trip_dates)

        fun bind(item: Trip, onClick: (Trip) -> Unit) {
            title.text = item.title
            destination.text = item.destination
            dates.text = DateFormatters.range(card.context, item.startDate, item.endDate)
            card.setOnClickListener { onClick(item) }
        }
    }
}
