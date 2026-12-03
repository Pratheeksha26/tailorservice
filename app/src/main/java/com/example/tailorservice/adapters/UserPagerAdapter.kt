package com.example.tailorservice.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.tailorservice.fragments.TailorListFragment
import com.example.tailorservice.fragments.UserAppointmentFragment

class UserPagerAdapter(
    fragmentActivity: FragmentActivity,
    private val customerId: String
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TailorListFragment.newInstance(customerId)
            1 -> UserAppointmentFragment.newInstance(customerId)
            else -> throw IllegalStateException("Invalid position $position")
        }
    }
}