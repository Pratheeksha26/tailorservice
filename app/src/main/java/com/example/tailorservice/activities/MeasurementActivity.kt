package com.example.tailorservice.activities

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tailorservice.databinding.ActivityMeasurementBinding
import com.example.tailorservice.models.Measurement
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.view.isGone

class MeasurementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMeasurementBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var customerId: String = ""
    private var measurementId: String = ""
    private var isEditMode: Boolean = false
    private var currentMeasurement: Measurement? = null

    // Measurement type selector
    private val measurementTypes = arrayOf("Upper Body", "Lower Body", "Full Body")
    private var selectedType = "Full Body"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMeasurementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        customerId = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        setupMeasurementTypeSpinner()
        setupSections()
        checkExistingMeasurement()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            // Use the new OnBackPressedDispatcher instead of deprecated onBackPressed()
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupMeasurementTypeSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, measurementTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMeasurementType.adapter = adapter

        binding.spinnerMeasurementType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedType = measurementTypes[position]
                updateVisibilityBasedOnType()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing
            }
        }
    }

    private fun updateVisibilityBasedOnType() {
        when (selectedType) {
            "Upper Body" -> {
                binding.upperBodySection.visibility = View.VISIBLE
                binding.lowerBodySection.visibility = View.GONE
            }
            "Lower Body" -> {
                binding.upperBodySection.visibility = View.GONE
                binding.lowerBodySection.visibility = View.VISIBLE
            }
            else -> { // Full Body
                binding.upperBodySection.visibility = View.VISIBLE
                binding.lowerBodySection.visibility = View.VISIBLE
            }
        }
    }

    private fun setupSections() {
        // Upper body section
        binding.btnExpandUpper.setOnClickListener {
            if (binding.upperBodyContent.isGone) {
                binding.upperBodyContent.visibility = View.VISIBLE
                binding.ivExpandUpper.setImageResource(android.R.drawable.arrow_up_float)
            } else {
                binding.upperBodyContent.visibility = View.GONE
                binding.ivExpandUpper.setImageResource(android.R.drawable.arrow_down_float)
            }
        }

        // Lower body section
        binding.btnExpandLower.setOnClickListener {
            if (binding.lowerBodyContent.isGone) {
                binding.lowerBodyContent.visibility = View.VISIBLE
                binding.ivExpandLower.setImageResource(android.R.drawable.arrow_up_float)
            } else {
                binding.lowerBodyContent.visibility = View.GONE
                binding.ivExpandLower.setImageResource(android.R.drawable.arrow_down_float)
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun checkExistingMeasurement() {
        binding.progressBar.visibility = View.VISIBLE

        db.collection("measurements")
            .whereEqualTo("customerId", customerId)
            .get()
            .addOnSuccessListener { documents ->
                binding.progressBar.visibility = View.GONE

                if (!documents.isEmpty) {
                    // Existing measurement found
                    val doc = documents.documents[0]
                    measurementId = doc.id
                    currentMeasurement = doc.toObject(Measurement::class.java)
                    loadMeasurementData()

                    binding.btnSave.text = "Update Measurements"
                    binding.tvExistingInfo.text = "Last updated: ${formatDate(currentMeasurement?.lastUpdated ?: 0)}"
                    binding.tvExistingInfo.visibility = View.VISIBLE
                } else {
                    // No existing measurement
                    binding.btnSave.text = "Save Measurements"
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadMeasurementData() {
        currentMeasurement?.let { measurement ->
            // Upper body
            binding.etChest.setText(measurement.chest.takeIf { it > 0 }?.toString() ?: "")
            binding.etWaist.setText(measurement.waist.takeIf { it > 0 }?.toString() ?: "")
            binding.etHips.setText(measurement.hips.takeIf { it > 0 }?.toString() ?: "")
            binding.etShoulders.setText(measurement.shoulders.takeIf { it > 0 }?.toString() ?: "")
            binding.etSleeveLength.setText(measurement.sleeveLength.takeIf { it > 0 }?.toString() ?: "")
            binding.etArmLength.setText(measurement.armLength.takeIf { it > 0 }?.toString() ?: "")
            binding.etBicep.setText(measurement.bicep.takeIf { it > 0 }?.toString() ?: "")
            binding.etWrist.setText(measurement.wrist.takeIf { it > 0 }?.toString() ?: "")
            binding.etNeck.setText(measurement.neck.takeIf { it > 0 }?.toString() ?: "")
            binding.etShirtLength.setText(measurement.shirtLength.takeIf { it > 0 }?.toString() ?: "")
            binding.etBackWidth.setText(measurement.backWidth.takeIf { it > 0 }?.toString() ?: "")

            // Lower body
            binding.etThigh.setText(measurement.thigh.takeIf { it > 0 }?.toString() ?: "")
            binding.etCalf.setText(measurement.calf.takeIf { it > 0 }?.toString() ?: "")
            binding.etInseam.setText(measurement.inseam.takeIf { it > 0 }?.toString() ?: "")
            binding.etOutseam.setText(measurement.outseam.takeIf { it > 0 }?.toString() ?: "")
            binding.etHipWidth.setText(measurement.hipWidth.takeIf { it > 0 }?.toString() ?: "")
            binding.etKnee.setText(measurement.knee.takeIf { it > 0 }?.toString() ?: "")
            binding.etAnkle.setText(measurement.ankle.takeIf { it > 0 }?.toString() ?: "")

            // Notes
            binding.etNotes.setText(measurement.notes)
        }
    }

    private fun formatDate(timestamp: Long): String {
        val date = Date(timestamp)
        val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return format.format(date)
    }

    private fun validateInputs(): Boolean {
        // Only validate fields based on selected type
        var isValid = true

        when (selectedType) {
            "Upper Body" -> {
                if (binding.etChest.text.toString().isEmpty() &&
                    binding.etWaist.text.toString().isEmpty() &&
                    binding.etShoulders.text.toString().isEmpty()) {
                    Toast.makeText(this, "Please enter at least chest, waist, or shoulders measurement", Toast.LENGTH_SHORT).show()
                    isValid = false
                }
            }
            "Lower Body" -> {
                if (binding.etThigh.text.toString().isEmpty() &&
                    binding.etInseam.text.toString().isEmpty() &&
                    binding.etHipWidth.text.toString().isEmpty()) {
                    Toast.makeText(this, "Please enter at least thigh, inseam, or hip measurement", Toast.LENGTH_SHORT).show()
                    isValid = false
                }
            }
            else -> {
                // Full body - at least one measurement from each section
                val hasUpper = binding.etChest.text.toString().isNotEmpty() ||
                        binding.etWaist.text.toString().isNotEmpty() ||
                        binding.etShoulders.text.toString().isNotEmpty()

                val hasLower = binding.etThigh.text.toString().isNotEmpty() ||
                        binding.etInseam.text.toString().isNotEmpty() ||
                        binding.etHipWidth.text.toString().isNotEmpty()

                if (!hasUpper && !hasLower) {
                    Toast.makeText(this, "Please enter at least one measurement", Toast.LENGTH_SHORT).show()
                    isValid = false
                }
            }
        }

        return isValid
    }

    private fun saveMeasurements() {
        if (!validateInputs()) return

        binding.progressBar.visibility = View.VISIBLE

        // Get customer name
        db.collection("users").document(customerId)
            .get()
            .addOnSuccessListener { doc ->
                val customerName = doc.getString("name") ?: "Customer"

                val measurement = Measurement(
                    id = measurementId,
                    customerId = customerId,
                    customerName = customerName,
                    lastUpdated = System.currentTimeMillis(),

                    // Upper body
                    chest = binding.etChest.text.toString().toFloatOrNull() ?: 0f,
                    waist = binding.etWaist.text.toString().toFloatOrNull() ?: 0f,
                    hips = binding.etHips.text.toString().toFloatOrNull() ?: 0f,
                    shoulders = binding.etShoulders.text.toString().toFloatOrNull() ?: 0f,
                    sleeveLength = binding.etSleeveLength.text.toString().toFloatOrNull() ?: 0f,
                    armLength = binding.etArmLength.text.toString().toFloatOrNull() ?: 0f,
                    bicep = binding.etBicep.text.toString().toFloatOrNull() ?: 0f,
                    wrist = binding.etWrist.text.toString().toFloatOrNull() ?: 0f,
                    neck = binding.etNeck.text.toString().toFloatOrNull() ?: 0f,
                    shirtLength = binding.etShirtLength.text.toString().toFloatOrNull() ?: 0f,
                    backWidth = binding.etBackWidth.text.toString().toFloatOrNull() ?: 0f,

                    // Lower body
                    thigh = binding.etThigh.text.toString().toFloatOrNull() ?: 0f,
                    calf = binding.etCalf.text.toString().toFloatOrNull() ?: 0f,
                    inseam = binding.etInseam.text.toString().toFloatOrNull() ?: 0f,
                    outseam = binding.etOutseam.text.toString().toFloatOrNull() ?: 0f,
                    hipWidth = binding.etHipWidth.text.toString().toFloatOrNull() ?: 0f,
                    knee = binding.etKnee.text.toString().toFloatOrNull() ?: 0f,
                    ankle = binding.etAnkle.text.toString().toFloatOrNull() ?: 0f,

                    notes = binding.etNotes.text.toString()
                )

                // Save to Firestore
                if (measurementId.isNotEmpty()) {
                    // Update existing
                    db.collection("measurements").document(measurementId)
                        .set(measurement)
                        .addOnSuccessListener {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this, "Measurements updated successfully", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener { e ->
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this, "Failed to update: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    // Create new
                    db.collection("measurements")
                        .add(measurement)
                        .addOnSuccessListener {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this, "Measurements saved successfully", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener { e ->
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
    }

    // Call this from button click
    fun onSaveClick(view: View) {
        saveMeasurements()
    }
}