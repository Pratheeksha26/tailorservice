package com.example.tailorservice.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tailorservice.databinding.ActivityTailorDashboardBinding
import com.example.tailorservice.adapters.TailorPagerAdapter // Use the new Adapter
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TailorDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTailorDashboardBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var tailorId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTailorDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        tailorId = currentUser.uid
        Log.d("TailorDashboard", "Current user ID: $tailorId")

        // 1. Verify user role
        verifyTailorExists()

        // 2. Setup UI
        setupToolbar()
        setupViewPager() // Call the setup function
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            logout()
        }
    }

    private fun setupViewPager() {
        // Use TailorPagerAdapter (The one we created to handle 4 fragments)
        val adapter = TailorPagerAdapter(this, tailorId)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Appointment"
                1 -> "Approved"
                2 -> "InProgress"
                3 -> "Completed"
                else -> ""
            }
        }.attach()
    }

    private fun verifyTailorExists() {
        db.collection("users").document(tailorId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val userType = document.getString("userType") ?: ""
                    if (userType != "tailor") {
                        Toast.makeText(this, "Not registered as a tailor", Toast.LENGTH_LONG).show()
                        logout()
                    }
                } else {
                    logout()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun logout() {
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}