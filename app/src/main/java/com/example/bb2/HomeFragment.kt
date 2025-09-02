package com.example.bb2

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Set up "Book Appointment" button to navigate to AttentionFragment
        val bookAppointmentButton: Button = view.findViewById(R.id.button_book_appointment)
        bookAppointmentButton.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_attentionFragment)
        }

        // Set up "View Center" button to navigate to CenterActivity
        val viewCenterButton: Button = view.findViewById(R.id.button_view_centers)
        viewCenterButton.setOnClickListener {
            val intent = Intent(activity, CentersActivity::class.java)
            startActivity(intent)
        }

        return view
    }
}
