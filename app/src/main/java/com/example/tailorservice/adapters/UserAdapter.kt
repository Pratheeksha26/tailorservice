package com.example.tailorservice.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.tailorservice.databinding.ItemUserBinding
import com.example.tailorservice.models.User
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.firestore.FirebaseFirestore
import androidx.core.graphics.toColorInt

class    UserAdapter(
    private val onItemClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    private var users = mutableListOf<User>()
    private lateinit var db: FirebaseFirestore
    private lateinit var context: Context

    class UserViewHolder(val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        context = parent.context
        val binding = ItemUserBinding.inflate(LayoutInflater.from(context), parent, false)
        db = FirebaseFirestore.getInstance()
        return UserViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.binding.apply {
            tvUserName.text = user.name
            tvUserEmail.text = user.email
            tvUserPhone.text = if (user.phone.isNotEmpty()) "Phone: ${user.phone}" else "Phone: Not provided"
            tvUserType.text = "Type: ${user.userType.replaceFirstChar { it.uppercase() }}"

            // Set user initial in the circular badge
            tvUserInitial.text = if (user.name.isNotEmpty()) {
                user.name.take(1).uppercase()
            } else {
                "?"
            }

            // Set user type badge color
            when (user.userType) {
                "admin" -> {
                    cvUserTypeBadge.setCardBackgroundColor("#FF5722".toColorInt()) // Orange
                }
                "tailor" -> {
                    cvUserTypeBadge.setCardBackgroundColor("#4CAF50".toColorInt()) // Green
                }
                else -> {
                    cvUserTypeBadge.setCardBackgroundColor("#2196F3".toColorInt()) // Blue
                }
            }

            // Handle item click
            root.setOnClickListener {
                onItemClick(user)
            }

            // Handle delete button click
            btnDelete.setOnClickListener {
                showDeleteConfirmationDialog(user)
            }

            // Handle edit button click
            btnEdit.setOnClickListener {
                showEditUserDialog(user)
            }
        }
    }

    private fun showDeleteConfirmationDialog(user: User) {
        AlertDialog.Builder(context)
            .setTitle("Delete User")
            .setMessage("Are you sure you want to delete ${user.name}?")
            .setPositiveButton("Delete") { _, _ ->
                deleteUser(user)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun deleteUser(user: User) {
        // Delete from Firestore
        db.collection("users").document(user.id)
            .delete()
            .addOnSuccessListener {
                // Also delete tailor data if user is a tailor
                if (user.userType == "tailor") {
                    db.collection("tailors").document(user.id).delete()
                }

                // Remove from local list
                users.remove(user)
                notifyDataSetChanged()

                Toast.makeText(
                    context,
                    "User deleted successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    context,
                    "Failed to delete user: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showEditUserDialog(user: User) {
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Edit User")

        // Create input layout
        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 20, 50, 20)

        // Name input
        val nameInput = TextInputLayout(context)
        nameInput.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        nameInput.hint = "Name"
        nameInput.boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE

        val nameEditText = TextInputEditText(nameInput.context)
        nameEditText.setText(user.name)
        nameInput.addView(nameEditText)
        layout.addView(nameInput)

        // Phone input
        val phoneInput = TextInputLayout(context)
        phoneInput.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        phoneInput.hint = "Phone"
        phoneInput.boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE

        val phoneEditText = TextInputEditText(phoneInput.context)
        phoneEditText.setText(user.phone)
        phoneInput.addView(phoneEditText)
        layout.addView(phoneInput)

        // User type dropdown
        val userTypes = arrayOf("customer", "tailor", "admin")
        var selectedType = user.userType

        val typeInput = TextInputLayout(context)
        typeInput.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        typeInput.hint = "User Type"
        typeInput.boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE

        val typeAutoComplete = MaterialAutoCompleteTextView(typeInput.context)
        typeAutoComplete.setSimpleItems(userTypes)
        typeAutoComplete.setText(user.userType, false)
        typeAutoComplete.setOnItemClickListener { _, _, position, _ ->
            selectedType = userTypes[position]
        }
        typeInput.addView(typeAutoComplete)
        layout.addView(typeInput)

        builder.setView(layout)

        builder.setPositiveButton("Update") { _, _ ->
            val updatedName = nameEditText.text.toString().trim()
            val updatedPhone = phoneEditText.text.toString().trim()

            if (updatedName.isNotEmpty()) {
                updateUser(user.id, updatedName, updatedPhone, selectedType)
            } else {
                Toast.makeText(context, "Name cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }

        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun updateUser(userId: String, name: String, phone: String, userType: String) {
        val updates = hashMapOf<String, Any>(
            "name" to name,
            "phone" to phone,
            "userType" to userType
        )

        db.collection("users").document(userId)
            .update(updates)
            .addOnSuccessListener {
                // Update local list
                val index = users.indexOfFirst { it.id == userId }
                if (index != -1) {
                    users[index] = users[index].copy(
                        name = name,
                        phone = phone,
                        userType = userType
                    )
                    notifyItemChanged(index)
                }

                Toast.makeText(
                    context,
                    "User updated successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    context,
                    "Failed to update user: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    override fun getItemCount() = users.size

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<User>) {
        users.clear()
        users.addAll(newList)
        notifyDataSetChanged()
    }
}