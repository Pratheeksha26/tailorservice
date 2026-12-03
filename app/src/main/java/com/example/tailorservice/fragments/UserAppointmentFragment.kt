package com.example.tailorservice.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tailorservice.adapters.AppointmentAdapter
import com.example.tailorservice.databinding.FragmentUserAppointmentBinding
import com.example.tailorservice.models.Appointment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class UserAppointmentFragment : Fragment() {

    private var _binding: FragmentUserAppointmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var appointmentAdapter: AppointmentAdapter
    private var listenerRegistration: ListenerRegistration? = null
    private var customerId: String = ""



    companion object {
        fun newInstance(customerId: String): UserAppointmentFragment {
            val fragment = UserAppointmentFragment()
            val args = Bundle()
            args.putString("customerId", customerId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            customerId = it.getString("customerId", "")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserAppointmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()
        setupRecyclerView()
        loadAppointments()
        setupSwipeRefresh()
        setupSearch()
    }
    private fun setupSearch() {
        binding.searchAppointment.setOnQueryTextListener(
            object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean = false

                override fun onQueryTextChange(newText: String?): Boolean {
                    val query = newText ?: ""
                    appointmentAdapter.filter(query)

                    // Check if the filtered list is empty to show "No Results"
                    if (appointmentAdapter.itemCount == 0 && query.isNotEmpty()) {
                        showEmptyView(true, "No appointments matching '$query'")
                    } else if (query.isEmpty() && appointmentAdapter.itemCount == 0) {
                        showEmptyView(true, "No appointments found")
                    } else {
                        showEmptyView(false)
                    }
                    return true
                }
            }
        )
    }
    private fun setupRecyclerView() {
        appointmentAdapter = AppointmentAdapter(
            appointments = mutableListOf(),
            fullList = mutableListOf(), // Added this to match your adapter constructor
            userType = "customer",
            userId = customerId,        // This is the 'userId' parameter the adapter wants
            fragment = this
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = appointmentAdapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            loadAppointments()
        }
    }

    private fun loadAppointments() {
        listenerRegistration = db.collection("appointments")
            .whereEqualTo("customerId", customerId)
            .addSnapshotListener { snapshot, error ->
                binding.swipeRefresh.isRefreshing = false

                if (error != null) {
                    binding.progressBar.visibility = View.GONE
                    showEmptyView(true, "Error loading appointments")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val appointments = snapshot.documents.map { document ->
                        Appointment(
                            id = document.id,
                            customerId = document.getString("customerId") ?: "",
                            customerName = document.getString("customerName") ?: "You",
                            tailorId = document.getString("tailorId") ?: "",
                            tailorName = document.getString("tailorName") ?: "Unknown Tailor",
                            date = document.getString("date") ?: "",
                            time = document.getString("time") ?: "",
                            description = document.getString("description") ?: "",
                            status = document.getString("status") ?: "pending"
                        )
                    }

                    binding.progressBar.visibility = View.GONE

                    if (appointments.isEmpty()) {
                        showEmptyView(true, "No appointments found")
                    } else {
                        showEmptyView(false)
                        appointmentAdapter.updateList(appointments)
                    }
                }
            }
    }

    private fun showEmptyView(show: Boolean, message: String = "No appointments found") {
        if (show) {
            binding.recyclerView.visibility = View.GONE
            binding.llEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = message
        } else {
            binding.recyclerView.visibility = View.VISIBLE
            binding.llEmpty.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
        _binding = null
    }
}