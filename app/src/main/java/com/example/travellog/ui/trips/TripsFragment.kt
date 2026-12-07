package com.example.travellog.ui.trips

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travellog.R
import com.example.travellog.TripDetailActivity
import com.example.travellog.data.Trip
import com.example.travellog.ui.TravelViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.util.Locale

class TripsFragment : Fragment() {
    private val viewModel: TravelViewModel by activityViewModels()
    private lateinit var adapter: com.example.travellog.ui.adapters.TripAdapter
    private lateinit var emptyState: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_trips, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView = view.findViewById<RecyclerView>(R.id.trips_list)
        emptyState = view.findViewById(R.id.trips_empty)
        adapter = com.example.travellog.ui.adapters.TripAdapter { trip ->
            startActivity(Intent(requireContext(), TripDetailActivity::class.java).putExtra(TripDetailActivity.EXTRA_TRIP_ID, trip.id))
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        view.findViewById<ExtendedFloatingActionButton>(R.id.add_trip_button).setOnClickListener {
            showCreateTripDialog()
        }
        viewModel.trips.observe(viewLifecycleOwner) { trips ->
            adapter.submitList(trips)
            emptyState.visibility = if (trips.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.refreshTrips()
    }

    private fun showCreateTripDialog() {
        val context = requireContext()
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
        }
        val titleInput = createInput(context.getString(R.string.trip_name_hint))
        val destinationInput = createInput(context.getString(R.string.destination_hint))
        val startInput = createInput(context.getString(R.string.start_date_hint)).apply {
            setText(LocalDate.now().toString())
            isFocusable = false
            isClickable = true
            setOnClickListener { showDatePicker(this) }
        }
        val endInput = createInput(context.getString(R.string.end_date_hint)).apply {
            setText(LocalDate.now().toString())
            isFocusable = false
            isClickable = true
            setOnClickListener { showDatePicker(this) }
        }
        container.addView(wrapInput(titleInput))
        container.addView(wrapInput(destinationInput))
        container.addView(wrapInput(startInput))
        container.addView(wrapInput(endInput))

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(R.string.create_trip_title)
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.create, null)
            .show()

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val title = titleInput.text?.toString()?.trim().orEmpty()
            val destination = destinationInput.text?.toString()?.trim().orEmpty()
            val startDate = startInput.text?.toString()?.trim().orEmpty()
            val endDate = endInput.text?.toString()?.trim().orEmpty()
            if (title.isBlank() || destination.isBlank()) {
                titleInput.error = if (title.isBlank()) context.getString(R.string.required_field) else null
                destinationInput.error = if (destination.isBlank()) context.getString(R.string.required_field) else null
                return@setOnClickListener
            }
            if (startDate > endDate) {
                endInput.error = context.getString(R.string.end_date_error)
                return@setOnClickListener
            }
            val trip = Trip(
                title = title,
                destination = destination,
                startDate = startDate,
                endDate = endDate
            )
            viewModel.createTrip(trip) { id ->
                dialog.dismiss()
                startActivity(Intent(context, TripDetailActivity::class.java).putExtra(TripDetailActivity.EXTRA_TRIP_ID, id))
            }
        }
    }

    private fun createInput(hint: String): TextInputEditText =
        TextInputEditText(requireContext()).apply {
            this.hint = hint
            textSize = 16f
            setSingleLine(true)
        }

    private fun wrapInput(input: TextInputEditText): TextInputLayout = TextInputLayout(requireContext()).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 10
        }
        addView(input)
    }

    private fun showDatePicker(input: EditText) {
        val date = runCatching { LocalDate.parse(input.text.toString()) }.getOrElse { LocalDate.now() }
        DatePickerDialog(
            requireContext(),
            { _, year, month, day -> input.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)) },
            date.year,
            date.monthValue - 1,
            date.dayOfMonth
        ).show()
    }
}
