package com.example.tailorservice.adapters

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.tailorservice.fragments.AppointmentFragment
import com.example.tailorservice.fragments.ApprovedFragment
import com.example.tailorservice.fragments.CompletedFragment
import com.example.tailorservice.fragments.InProgressFragment

class TailorPagerAdapter(
    activity: FragmentActivity,
    private val tailorId: String
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 4 // Total number of tabs

    override fun createFragment(position: Int): Fragment {
        // Create the fragment based on the tab position
        val fragment = when (position) {
            0 -> AppointmentFragment()
            1 -> ApprovedFragment()
            2 -> InProgressFragment()
            else -> CompletedFragment()
        }

        // Pass the tailorId to the fragment so it can query Firebase
        val bundle = Bundle()
        bundle.putString("tailorId", tailorId)
        fragment.arguments = bundle

        return fragment
    }
}