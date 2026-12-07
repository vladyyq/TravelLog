package com.example.travellog.ui.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.travellog.R
import com.example.travellog.data.MemoryRecord
import com.example.travellog.utils.DateFormatters
import com.google.android.material.card.MaterialCardView
import java.io.File

class MemoryAdapter : RecyclerView.Adapter<MemoryAdapter.MemoryViewHolder>() {
    private var items: List<MemoryRecord> = emptyList()

    fun submitList(value: List<MemoryRecord>) {
        items = value
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_memory, parent, false)
        return MemoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MemoryViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class MemoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val card = view as MaterialCardView
        private val tripTitle = view.findViewById<TextView>(R.id.memory_trip_title)
        private val date = view.findViewById<TextView>(R.id.memory_date)
        private val note = view.findViewById<TextView>(R.id.memory_note)
        private val location = view.findViewById<TextView>(R.id.memory_location)
        private val photo = view.findViewById<ImageView>(R.id.memory_photo)

        fun bind(item: MemoryRecord) {
            tripTitle.text = item.tripTitle
            date.text = DateFormatters.display(card.context, item.date)
            note.text = item.note
            if (item.location.isNullOrBlank()) {
                location.visibility = View.GONE
            } else {
                location.visibility = View.VISIBLE
                location.text = card.context.getString(R.string.location_value, item.location)
            }
            val file = item.photoPath?.let(::File)
            if (file != null && file.exists()) {
                photo.visibility = View.VISIBLE
                photo.setImageURI(Uri.fromFile(file))
            } else {
                photo.setImageDrawable(null)
                photo.visibility = View.GONE
            }
        }
    }
}
