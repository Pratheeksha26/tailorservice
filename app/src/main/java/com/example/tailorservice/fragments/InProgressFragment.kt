package com.example.tailorservice.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tailorservice.adapters.AppointmentAdapter
import com.example.tailorservice.databinding.FragmentApprovedBinding
import com.example.tailorservice.databinding.FragmentInprogressBinding
import com.example.tailorservice.models.Appointment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

class InProgressFragment : Fragment() {

    private var _binding: FragmentInprogressBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var appointmentAdapter: AppointmentAdapter
    private var appointmentList = mutableListOf<Appointment>()
    private var listenerRegistration: ListenerRegistration? = null
    private var tailorId: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInprogressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Retrieve tailorId passed from Dashboard
        tailorId = arguments?.getString("tailorId") ?: ""
        db = FirebaseFirestore.getInstance()

        setupRecyclerView()
        loadAppointments()
        setupSearch()

        binding.swipeRefresh.setOnRefreshListener { loadAppointments() }
    }

    private fun setupRecyclerView() {
        // Initialize adapter with empty lists
        appointmentAdapter = AppointmentAdapter(
            appointments = mutableListOf(),
            fullList = mutableListOf(),
            userType = "tailor",
            userId = tailorId,
            fragment = this
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = appointmentAdapter
    }

    private fun setupSearch() {
        binding.searchAppointment.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText ?: ""
                appointmentAdapter.filter(query)

                // Toggle empty view if search results are 0
                if (appointmentAdapter.itemCount == 0 && query.isNotEmpty()) {
                    showEmptyView(true, "No matches for '$query'")
                } else if (query.isEmpty() && appointmentList.isEmpty()) {
                    showEmptyView(true, "No approved appointments")
                } else {
                    showEmptyView(false)
                }
                return true
            }
        })
    }

    private fun loadAppointments() {
        binding.progressBar.visibility = View.VISIBLE

        // Query for specifically "approved" status
        listenerRegistration = db.collection("appointments")
            .whereEqualTo("tailorId", tailorId)
            .whereEqualTo("status", "in_progress")
            .addSnapshotListener { snapshot, error ->
                binding.swipeRefresh.isRefreshing = false
                binding.progressBar.visibility = View.GONE

                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Appointment::class.java)?.copy(id = doc.id)
                    }
                    appointmentList = list.toMutableList()
                    appointmentAdapter.updateList(list)

                    showEmptyView(list.isEmpty(), "No approved appointments found")
                }
            }
    }

    // Adding =" " makes the message optional
    private fun showEmptyView(show: Boolean, message: String = "") {
        binding.llEmpty.visibility = if (show) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (show) View.GONE else View.VISIBLE
        binding.tvEmpty.text = message
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
        _binding = null
    }
}