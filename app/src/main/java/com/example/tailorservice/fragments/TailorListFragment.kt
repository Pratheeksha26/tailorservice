package com.example.tailorservice.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tailorservice.adapters.TailorAdapter
import com.example.tailorservice.databinding.FragmentTailorListBinding
import com.example.tailorservice.models.Tailor
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

class TailorListFragment : Fragment() {

    private var _binding: FragmentTailorListBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var tailorAdapter: TailorAdapter

    // Original list from Firebase
    private var tailorList = mutableListOf<Tailor>()
    private var listenerRegistration: ListenerRegistration? = null
    private var customerId: String = ""

    companion object {
        fun newInstance(customerId: String): TailorListFragment {
            val fragment = TailorListFragment()
            val args = Bundle()
            args.putString("customerId", customerId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            customerId = it.getString("customerId", "")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTailorListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = FirebaseFirestore.getInstance()

        setupRecyclerView()
        loadTailors()
        setupSwipeRefresh()

        // Link the UI SearchBar to our Fragment logic
        binding.searchTailor.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterTailors(newText ?: "") // This now uses the function below
                return true
            }
        })
    }

    private fun setupRecyclerView() {
        tailorAdapter = TailorAdapter(mutableListOf(), customerId, this)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = tailorAdapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener { loadTailors() }
    }

    private fun loadTailors() {
        binding.progressBar.visibility = View.VISIBLE
        listenerRegistration = db.collection("users")
            .whereEqualTo("userType", "tailor")
            .addSnapshotListener { snapshot, error ->
                binding.swipeRefresh.isRefreshing = false
                binding.progressBar.visibility = View.GONE

                if (error != null) {
                    showEmptyView(true, "Error loading tailors")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val fetchedTailors = snapshot.documents.mapNotNull { doc ->
                        Tailor(
                            id = doc.id,
                            name = doc.getString("name") ?: return@mapNotNull null,
                            email = doc.getString("email") ?: "",
                            phone = doc.getString("phone") ?: "",
                            specialization = doc.getString("specialization") ?: "General",
                            experience = doc.getString("experience") ?: "Not specified",
                            address = doc.getString("address") ?: "Not specified",
                            rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                            isAvailable = doc.getBoolean("isAvailable") ?: true
                        )
                    }

                    tailorList = fetchedTailors.toMutableList()

                    if (tailorList.isEmpty()) {
                        showEmptyView(true, "No tailors available")
                    } else {
                        showEmptyView(false)
                        tailorAdapter.updateList(tailorList)
                    }
                }
            }
    }

    // This is the function that was "never used"
    private fun filterTailors(query: String) {
        val lowerQuery = query.lowercase(Locale.getDefault()).trim()

        if (lowerQuery.isEmpty()) {
            showEmptyView(false)
            tailorAdapter.updateList(tailorList)
            return
        }

        val filtered = tailorList.filter {
            it.name.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                    it.specialization.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                    it.address.lowercase(Locale.getDefault()).contains(lowerQuery)
        }

        if (filtered.isEmpty()) {
            showEmptyView(true, "No tailors found matching '$query'")
        } else {
            showEmptyView(false)
            tailorAdapter.updateList(filtered)
        }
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