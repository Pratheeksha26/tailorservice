package com.example.tailorservice.fragments

import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tailorservice.R // <--- MUST BE THIS R
import com.example.tailorservice.adapters.UserAdapter
import com.example.tailorservice.databinding.FragmentAdminUserListBinding
import com.example.tailorservice.models.User
import com.google.firebase.firestore.FirebaseFirestore


class AdminUserListFragment : Fragment(R.layout.fragment_admin_user_list) {

    private var _binding: FragmentAdminUserListBinding? = null
    private val binding get() = _binding!!

    private lateinit var userAdapter: UserAdapter
    private val db = FirebaseFirestore.getInstance()
    private var userType: String = "customer"

    private var fullList: List<User> = listOf()

    companion object {
        fun newInstance(type: String) = AdminUserListFragment().apply {
            arguments = Bundle().apply { putString("user_type", type) }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAdminUserListBinding.bind(view)

        userType = arguments?.getString("user_type") ?: "customer"

        setupRecyclerView()
        setupSearch()
        loadUsers()
    }

    private fun setupRecyclerView() {
        // Updated to include the delete/edit functionality if you want it
        userAdapter = UserAdapter { user ->
            // Handle clicks
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = userAdapter
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText ?: "")
                return true
            }
        })
    }

    private fun filterList(query: String) {
        val filtered = if (query.isEmpty()) {
            fullList
        } else {
            fullList.filter { it.name.contains(query, ignoreCase = true) }
        }
        userAdapter.submitList(filtered)
    }

    private fun loadUsers() {
        db.collection("users")
            .whereEqualTo("userType", userType)
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener

                val users = snapshot?.map { doc ->
                    User(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        email = doc.getString("email") ?: "",
                        phone = doc.getString("phone") ?: "",
                        userType = doc.getString("userType") ?: ""
                    )
                } ?: emptyList()

                fullList = users
                userAdapter.submitList(users)
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}