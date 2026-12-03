package com.example.tailorservice.adapters

import android.annotation.SuppressLint
import android.content.Intent
import java.util.Locale
import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.tailorservice.databinding.ItemAppointmentBinding
import com.example.tailorservice.models.Appointment
import com.example.tailorservice.activities.ViewMeasurementActivity
import com.google.firebase.firestore.FirebaseFirestore
import androidx.core.graphics.toColorInt

class AppointmentAdapter(

    private var appointments: MutableList<Appointment>,
    private var fullList: MutableList<Appointment> = mutableListOf(),
    private val userType: String, // "customer" or "tailor"
    private val userId: String,
    private val fragment: Fragment

) : RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder>() {
    private lateinit var db: FirebaseFirestore

    class AppointmentViewHolder(val binding: ItemAppointmentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentViewHolder {
        val binding =
            ItemAppointmentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        db = FirebaseFirestore.getInstance()
        return AppointmentViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: AppointmentViewHolder, position: Int) {
        val appointment = appointments[position]
        holder.binding.apply {
            when (userType) {
                "customer" -> {
                    tvTailorName.visibility = View.VISIBLE
                    tvTailorName.text = "Tailor: ${appointment.tailorName}"
                    tvCustomerName.visibility = View.GONE
                    llTailorActions.visibility = View.GONE
                    llUserActions.visibility = View.VISIBLE

                    btnDelete.setOnClickListener {
                        showDeleteConfirmation(appointment)
                    }
                }

                "tailor" -> {
                    tvCustomerName.visibility = View.VISIBLE
                    tvTailorName.visibility = View.GONE
                    llTailorActions.visibility = View.VISIBLE
                    llUserActions.visibility = View.GONE

                    // Fetch customer name if not available
                    if (appointment.customerName.isEmpty()) {
                        fetchCustomerName(appointment.customerId) { customerName ->
                            appointment.customerName = customerName
                            tvCustomerName.text = "Customer: $customerName"
                        }
                    } else {
                        tvCustomerName.text = "Customer: ${appointment.customerName}"
                    }

                    // Set up Measurements button
                    btnViewMeasurements.setOnClickListener {
                        val intent = Intent(fragment.context, ViewMeasurementActivity::class.java)
                        intent.putExtra("customerId", appointment.customerId)
                        intent.putExtra("customerName", appointment.customerName)
                        fragment.startActivity(intent)
                    }

                    // Show appropriate action buttons based on status
                    setupTailorActionButtons(appointment)
                }
            }

            tvDateTime.text = "Date: ${appointment.date} at ${appointment.time}"
            tvDescription.text = "Description: ${appointment.description}"
            tvStatus.text = "Status: ${
                appointment.status.replace("_", " ").replaceFirstChar { it.uppercase() }
            }"

            // Set status color
            tvStatus.setTextColor(
                when (appointment.status) {
                    "pending" -> "#FFA500".toColorInt() // Orange
                    "approved" -> "#0000FF".toColorInt() // Blue
                    "in_progress" -> "#800080".toColorInt() // Purple
                    "completed" -> "#008000".toColorInt() // Green
                    "rejected" -> "#FF0000".toColorInt() // Red
                    else -> "#000000".toColorInt() // Black
                }
            )
        }
    }

    private fun ItemAppointmentBinding.setupTailorActionButtons(appointment: Appointment) {
        // Always show Measurements button
        btnViewMeasurements.visibility = View.VISIBLE

        when (appointment.status) {
            "pending" -> {
                btnApprove.visibility = View.VISIBLE
                btnReject.visibility = View.VISIBLE
                btnInProgress.visibility = View.GONE
                btnComplete.visibility = View.GONE

                btnApprove.setOnClickListener {
                    updateAppointmentStatus(appointment, "approved")
                }

                btnReject.setOnClickListener {
                    showRejectConfirmation(appointment)
                }
            }

            "approved" -> {
                btnApprove.visibility = View.GONE
                btnReject.visibility = View.GONE
                btnInProgress.visibility = View.VISIBLE
                btnComplete.visibility = View.GONE

                btnInProgress.setOnClickListener {
                    updateAppointmentStatus(appointment, "in_progress")
                }
            }

            "inprogress" -> {
                btnApprove.visibility = View.GONE
                btnReject.visibility = View.GONE
                btnInProgress.visibility = View.GONE
                btnComplete.visibility = View.VISIBLE

                btnComplete.setOnClickListener {
                    updateAppointmentStatus(appointment, "completed")
                }
            }

            else -> {
                btnApprove.visibility = View.GONE
                btnReject.visibility = View.GONE
                btnInProgress.visibility = View.GONE
                btnComplete.visibility = View.GONE
            }
        }
    }

    private fun fetchCustomerName(customerId: String, callback: (String) -> Unit) {
        db.collection("users").document(customerId)
            .get()
            .addOnSuccessListener { document ->
                val name = document.getString("name") ?: "Unknown"
                callback(name)
            }
            .addOnFailureListener {
                callback("Unknown")
            }
    }

    private fun showDeleteConfirmation(appointment: Appointment) {
        AlertDialog.Builder(fragment.requireContext())
            .setTitle("Delete Appointment")
            .setMessage("Are you sure you want to delete this appointment?")
            .setPositiveButton("Delete") { _, _ ->
                deleteAppointment(appointment)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showRejectConfirmation(appointment: Appointment) {
        AlertDialog.Builder(fragment.requireContext())
            .setTitle("Reject Appointment")
            .setMessage("Are you sure you want to reject this appointment?")
            .setPositiveButton("Reject") { _, _ ->
                updateAppointmentStatus(appointment, "rejected")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateAppointmentStatus(appointment: Appointment, newStatus: String) {
        db.collection("appointments").document(appointment.id)
            .update("status", newStatus)
            .addOnSuccessListener {
                appointment.status = newStatus
                Toast.makeText(
                    fragment.requireContext(),
                    "Status updated to ${newStatus.replace("_", " ")}",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    fragment.requireContext(),
                    "Failed to update status: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun deleteAppointment(appointment: Appointment) {
        db.collection("appointments").document(appointment.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(
                    fragment.requireContext(),
                    "Appointment deleted successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    fragment.requireContext(),
                    "Failed to delete appointment: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    override fun getItemCount() = appointments.size

    // ... inside AppointmentAdapter.kt ...

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: List<Appointment>) {
        // 1. Clear and update the active list shown in RecyclerView
        appointments.clear()
        appointments.addAll(newList)

        // 2. IMPORTANT: Update the fullList backup every time fresh data
        // comes from Firebase, otherwise search will be performed on old/empty data.
        fullList.clear()
        fullList.addAll(newList)

        notifyDataSetChanged()
    }


    @SuppressLint("NotifyDataSetChanged")
    fun filter(text: String) {
        val query = text.trim().lowercase(Locale.getDefault())

        val filtered = if (query.isEmpty()) {
            fullList
        } else {
            fullList.filter { appointment ->
                // ADDED: appointment.tailorName check here
                appointment.tailorName.lowercase(Locale.getDefault()).contains(query) ||
                        appointment.customerName.lowercase(Locale.getDefault()).contains(query) ||
                        appointment.description.lowercase(Locale.getDefault()).contains(query) ||
                        appointment.date.contains(query)
            }
        }

        appointments.clear()
        appointments.addAll(filtered)
        notifyDataSetChanged()
    }
}