package com.example.tailorservice.activities

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tailorservice.databinding.ActivityViewMeasurementBinding
import com.example.tailorservice.models.Measurement
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class ViewMeasurementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewMeasurementBinding
    private lateinit var db: FirebaseFirestore
    private var customerId: String = ""
    private var customerName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewMeasurementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()

        // Get customer info from intent
        customerId = intent.getStringExtra("customerId") ?: ""
        customerName = intent.getStringExtra("customerName") ?: "Customer"

        setupToolbar()
        loadMeasurements()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "$customerName's Measurements"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            // Use OnBackPressedDispatcher instead of deprecated onBackPressed()
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun loadMeasurements() {
        binding.progressBar.visibility = android.view.View.VISIBLE

        db.collection("measurements")
            .whereEqualTo("customerId", customerId)
            .get()
            .addOnSuccessListener { documents ->
                binding.progressBar.visibility = android.view.View.GONE

                if (!documents.isEmpty) {
                    val measurement = documents.documents[0].toObject(Measurement::class.java)
                    displayMeasurements(measurement)
                } else {
                    binding.tvNoData.visibility = android.view.View.VISIBLE
                    binding.scrollView.visibility = android.view.View.GONE
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = android.view.View.GONE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    @SuppressLint("SetTextI18n")
    private fun displayMeasurements(measurement: Measurement?) {
        measurement?.let {
            // Add logging
            android.util.Log.d("ViewMeasurement", "Measurement data: $it")
            android.util.Log.d("ViewMeasurement", "Chest value: ${it.chest}")
            android.util.Log.d("ViewMeasurement", "Waist value: ${it.waist}")

            // Date
            val date = Date(it.lastUpdated)
            val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            binding.tvLastUpdated.text = "Last updated: ${format.format(date)}"
            binding.tvLastUpdated.visibility = android.view.View.VISIBLE

            // Upper body
            displayIfNotEmpty(binding.tvChest, it.chest, "Chest")
            displayIfNotEmpty(binding.tvWaist, it.waist, "Waist")
            displayIfNotEmpty(binding.tvHips, it.hips, "Hips")
            displayIfNotEmpty(binding.tvShoulders, it.shoulders, "Shoulders")
            displayIfNotEmpty(binding.tvSleeveLength, it.sleeveLength, "Sleeve Length")
            displayIfNotEmpty(binding.tvArmLength, it.armLength, "Arm Length")
            displayIfNotEmpty(binding.tvBicep, it.bicep, "Bicep")
            displayIfNotEmpty(binding.tvWrist, it.wrist, "Wrist")
            displayIfNotEmpty(binding.tvNeck, it.neck, "Neck")
            displayIfNotEmpty(binding.tvShirtLength, it.shirtLength, "Shirt Length")
            displayIfNotEmpty(binding.tvBackWidth, it.backWidth, "Back Width")

            // Lower body
            displayIfNotEmpty(binding.tvThigh, it.thigh, "Thigh")
            displayIfNotEmpty(binding.tvCalf, it.calf, "Calf")
            displayIfNotEmpty(binding.tvInseam, it.inseam, "Inseam")
            displayIfNotEmpty(binding.tvOutseam, it.outseam, "Outseam")
            displayIfNotEmpty(binding.tvHipWidth, it.hipWidth, "Hip Width")
            displayIfNotEmpty(binding.tvKnee, it.knee, "Knee")
            displayIfNotEmpty(binding.tvAnkle, it.ankle, "Ankle")

            // Notes
            if (it.notes.isNotEmpty()) {
                binding.tvNotes.text = it.notes
                binding.notesSection.visibility = android.view.View.VISIBLE
            } else {
                binding.notesSection.visibility = android.view.View.GONE
            }

            // Show the scroll view
            binding.scrollView.visibility = android.view.View.VISIBLE
            binding.llNoData.visibility = android.view.View.GONE
        }
    }

    @SuppressLint("SetTextI18n")
    private fun displayIfNotEmpty(textView: android.widget.TextView, value: Float, label: String) {
        if (value > 0) {
            textView.text = "$label: $value cm"
            textView.visibility = android.view.View.VISIBLE
            android.util.Log.d("ViewMeasurement", "Showing $label: $value")
        } else {
            textView.visibility = android.view.View.GONE
            android.util.Log.d("ViewMeasurement", "Hiding $label (value = $value)")
        }
    }
}