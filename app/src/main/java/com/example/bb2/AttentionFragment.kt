package com.example.bb2

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class AttentionFragment : Fragment(R.layout.fragment_attention) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find the Continue button
        val continueButton: Button = view.findViewById(R.id.button)

        // Navigate to Step1Fragment on button click
        continueButton.setOnClickListener {
            findNavController().navigate(R.id.action_attentionFragment_to_step1Fragment)
        }
    }
}
