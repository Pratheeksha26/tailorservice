package com.example.tailorservice.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.tailorservice.fragments.AppointmentListFragment

class AppointmentPagerAdapter(
    fragmentActivity: FragmentActivity,
    private val userId: String,
    private val userType: String
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 4  // Changed from 3 to 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> AppointmentListFragment.newInstance(userId, userType, "pending")      // Appointment tab
            1 -> AppointmentListFragment.newInstance(userId, userType, "approved")     // Approved tab
            2 -> AppointmentListFragment.newInstance(userId, userType, "in_progress")  // In Progress tab
            3 -> AppointmentListFragment.newInstance(userId, userType, "completed")    // Completed tab
            else -> throw IllegalStateException("Invalid position $position")
        }
    }
}