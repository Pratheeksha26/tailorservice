package com.example.tailorservice.adapters

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.tailorservice.databinding.ItemTailorBinding
import com.example.tailorservice.models.Tailor
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.net.toUri

class TailorAdapter(
    private var tailors: MutableList<Tailor>,
    private val customerId: String,
    private val fragment: Fragment
) : RecyclerView.Adapter<TailorAdapter.TailorViewHolder>() {

    private lateinit var db: FirebaseFirestore

    // Backup of the original data to restore after clearing search
    private var fullList: List<Tailor> = ArrayList(tailors)

    class TailorViewHolder(val binding: ItemTailorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TailorViewHolder {
        val binding = ItemTailorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        db = FirebaseFirestore.getInstance()
        return TailorViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: TailorViewHolder, position: Int) {
        val tailor = tailors[position]
        holder.binding.apply {
            tvTailorName.text = tailor.name
            tvSpecialization.text = "Specialization: ${tailor.specialization}"
            tvExperience.text = "Experience: ${tailor.experience}"
            tvPhone.text = "Phone: ${tailor.phone}"
            tvAddress.text = "Address: ${tailor.address}"

            if (!tailor.isAvailable) {
                btnBook.isEnabled = false
                btnBook.text = "Not Available"
            } else {
                btnBook.isEnabled = true
                btnBook.text = "Book"
            }

            btnBook.setOnClickListener {
                if (tailor.isAvailable) {
                    showBookingDialog(tailor)
                } else {
                    Toast.makeText(fragment.requireContext(), "Tailor is not available", Toast.LENGTH_SHORT).show()
                }
            }

            btnContact.setOnClickListener {
                val intent = Intent(Intent.ACTION_DIAL, "tel:${tailor.phone}".toUri())
                fragment.startActivity(intent)
            }
        }
    }

    /**
     * Filters the list based on name, specialization, OR address
     */
    @SuppressLint("NotifyDataSetChanged")
    fun filter(query: String) {
        val lowerCaseQuery = query.lowercase(Locale.getDefault()).trim()

        val filteredList = if (lowerCaseQuery.isEmpty()) {
            fullList // Restore original data if search is cleared
        } else {
            fullList.filter { tailor ->
                // Check all three fields for a match
                tailor.name.lowercase(Locale.getDefault()).contains(lowerCaseQuery) ||
                        tailor.specialization.lowercase(Locale.getDefault()).contains(lowerCaseQuery) ||
                        tailor.address.lowercase(Locale.getDefault()).contains(lowerCaseQuery)
            }
        }

        tailors.clear()
        tailors.addAll(filteredList)
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: List<Tailor>) {
        // Essential: Keep the backup updated with the latest Firebase data
        this.fullList = ArrayList(newList)
        this.tailors.clear()
        this.tailors.addAll(newList)
        notifyDataSetChanged()
    }

    // ... createAppointment and showBookingDialog stay the same as your previous code ...

    private fun showBookingDialog(tailor: Tailor) {
        val context = fragment.requireContext()
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Book Appointment with ${tailor.name}")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 20, 50, 20)

        val descriptionInput = TextInputLayout(context)
        descriptionInput.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        descriptionInput.hint = "Description (optional)"
        descriptionInput.isHintEnabled = true
        descriptionInput.boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE

        val descriptionEditText = TextInputEditText(descriptionInput.context)
        descriptionEditText.hint = "e.g., Suit fitting, Dress alteration, etc."
        descriptionInput.addView(descriptionEditText)

        layout.addView(descriptionInput)
        builder.setView(layout)

        builder.setPositiveButton("Confirm Booking") { _, _ ->
            val description = descriptionEditText.text?.toString()?.trim() ?: ""
            createAppointment(tailor, description)
        }

        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun createAppointment(tailor: Tailor, description: String) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        val currentTime = timeFormat.format(Date())

        db.collection("users").document(customerId).get()
            .addOnSuccessListener { document ->
                val customerName = document.getString("name") ?: "Customer"
                val appointment = hashMapOf(
                    "customerId" to customerId,
                    "customerName" to customerName,
                    "tailorId" to tailor.id,
                    "tailorName" to tailor.name,
                    "date" to currentDate,
                    "time" to currentTime,
                    "description" to description.ifEmpty { "Tailoring service with ${tailor.name}" },
                    "status" to "pending"
                )

                db.collection("appointments").add(appointment)
                    .addOnSuccessListener {
                        Toast.makeText(fragment.requireContext(), "Appointment booked!", Toast.LENGTH_LONG).show()
                    }
            }
    }

    override fun getItemCount() = tailors.size
}