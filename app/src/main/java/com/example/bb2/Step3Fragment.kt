package com.example.bb2

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class Step3Fragment : Fragment(R.layout.fragment_step3) {

    private lateinit var editTextName: EditText
    private lateinit var editTextSignature: EditText

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        editTextName = view.findViewById(R.id.editTextName)
        editTextSignature = view.findViewById(R.id.editTextSignature)
        val btnPrevious = view.findViewById<Button>(R.id.btnPrevious)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmit)

        // Navigate to the previous step
        btnPrevious.setOnClickListener {
            findNavController().navigate(R.id.action_step3Fragment_to_step2Fragment)
        }

        // Set up submit button with validation
        btnSubmit.setOnClickListener {
            if (isFormValid()) {
                findNavController().navigate(R.id.action_step3Fragment_to_scheduleFragment)
            }
        }
    }

    // Function to validate form fields
    private fun isFormValid(): Boolean {
        val name = editTextName.text.toString().trim()
        val signature = editTextSignature.text.toString().trim()

        return when {
            name.isEmpty() -> {
                showToast("Please enter your name.")
                false
            }

            signature.isEmpty() -> {
                showToast("Please enter your signature.")
                false
            }
            else -> true
        }
    }

    // Function to show a toast message
    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
