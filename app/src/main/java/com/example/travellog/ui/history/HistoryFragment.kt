package com.example.travellog.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travellog.R
import com.example.travellog.ui.TravelViewModel
import com.example.travellog.ui.adapters.MemoryAdapter

class HistoryFragment : Fragment() {
    private val viewModel: TravelViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_history, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView = view.findViewById<RecyclerView>(R.id.history_list)
        val emptyState = view.findViewById<View>(R.id.history_empty)
        val adapter = MemoryAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        viewModel.history.observe(viewLifecycleOwner) { memories ->
            adapter.submitList(memories)
            emptyState.visibility = if (memories.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.refreshHistory()
    }
}
