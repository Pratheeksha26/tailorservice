package com.example.tailorservice.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tailorservice.adapters.AppointmentAdapter
import com.example.tailorservice.databinding.FragmentAppointmentListBinding
import com.example.tailorservice.models.Appointment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

class AppointmentListFragment : Fragment() {

    private var _binding: FragmentAppointmentListBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var appointmentAdapter: AppointmentAdapter
    private var listenerRegistration: ListenerRegistration? = null

    // This stores the original list from Firebase so we can filter it locally
    private var allAppointments = mutableListOf<Appointment>()

    private var userId: String = ""
    private var userType: String = ""
    private var status: String = ""

    companion object {
        fun newInstance(userId: String, userType: String, status: String): AppointmentListFragment {
            val fragment = AppointmentListFragment()
            val args = Bundle()
            args.putString("userId", userId)
            args.putString("userType", userType)
            args.putString("status", status)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            userId = it.getString("userId", "")
            userType = it.getString("userType", "")
            status = it.getString("status", "")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAppointmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = FirebaseFirestore.getInstance()
        setupRecyclerView()
        loadAppointments()

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                // Use the adapter's built-in filter to keep everything in sync
                appointmentAdapter.filter(newText ?: "")
                return true
            }
        })
    }

    private fun setupRecyclerView() {
        // We must use names because the Adapter has an optional 'fullList' as the 2nd parameter
        appointmentAdapter = AppointmentAdapter(
            appointments = mutableListOf(),
            userType = userType,            // Maps to the 3rd parameter in Adapter
            userId = userId,                // Maps to the 4th parameter in Adapter
            fragment = this                 // Maps to the 5th parameter in Adapter
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = appointmentAdapter
    }

    // Standardized filter function to match TailorListFragment style
    fun filterList(query: String) {
        val lowerQuery = query.lowercase(Locale.getDefault()).trim()

        if (lowerQuery.isEmpty()) {
            showEmptyView(allAppointments.isEmpty(), "No appointments found")
            appointmentAdapter.updateList(allAppointments)
            return
        }

        val filtered = allAppointments.filter {
            it.tailorName.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                    it.description.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                    it.customerName.lowercase(Locale.getDefault()).contains(lowerQuery)
        }

        if (filtered.isEmpty()) {
            showEmptyView(true, "No matches found for '$query'")
        } else {
            showEmptyView(false)
            appointmentAdapter.updateList(filtered)
        }
    }

    private fun loadAppointments() {
        if (userId.isEmpty()) {
            showEmptyView(true, "User not logged in")
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            if (userDoc.exists()) {
                val field = if (userType == "tailor") "tailorId" else "customerId"
                listenToAppointments(field, userId) // Use userId directly
            } else {
                binding.progressBar.visibility = View.GONE
                showEmptyView(true, "User profile not found")
            }
        }.addOnFailureListener {
            binding.progressBar.visibility = View.GONE
            showEmptyView(true, "Network error")
        }
    }

    private fun listenToAppointments(field: String, id: String) {
        val query = if (status == "all") {
            db.collection("appointments").whereEqualTo(field, id)
        } else {
            db.collection("appointments").whereEqualTo(field, id).whereEqualTo("status", status)
        }

        listenerRegistration = query.addSnapshotListener { snapshot, error ->
            binding.progressBar.visibility = View.GONE

            if (error != null || snapshot == null) return@addSnapshotListener

            val appointments = snapshot.documents.mapNotNull { doc ->
                Appointment(
                    id = doc.id,
                    customerId = doc.getString("customerId") ?: "",
                    customerName = doc.getString("customerName") ?: "",
                    tailorId = doc.getString("tailorId") ?: "",
                    tailorName = doc.getString("tailorName") ?: "",
                    date = doc.getString("date") ?: "",
                    time = doc.getString("time") ?: "",
                    description = doc.getString("description") ?: "",
                    status = doc.getString("status") ?: "pending"
                )
            }

            allAppointments = appointments.sortedByDescending { parseDate(it.date) }.toMutableList()

            // KEY FIX: If the user is currently typing, don't reset the list!
            val currentQuery = binding.searchView.query.toString()
            if (currentQuery.isNotEmpty()) {
                filterList(currentQuery)
            } else {
                if (allAppointments.isEmpty()) {
                    showEmptyView(true, "No appointments found")
                } else {
                    showEmptyView(false)
                    appointmentAdapter.updateList(allAppointments)
                }
            }
        }
    }

    private fun parseDate(dateStr: String): Long {
        return try {
            val parts = dateStr.split("/")
            parts[2].toLong() * 10000 + parts[1].toLong() * 100 + parts[0].toLong()
        } catch (_: Exception) { 0L }
    }

    private fun showEmptyView(show: Boolean, message: String = "") {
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