package com.example.bb2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class HelpFragment : Fragment() {

    private lateinit var faqSections: List<Pair<LinearLayout, TextView>>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_help, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize FAQ sections
        faqSections = listOf(
            Pair(view.findViewById(R.id.faq_section_1), view.findViewById(R.id.faq_answer_1)),
            Pair(view.findViewById(R.id.faq_section_2), view.findViewById(R.id.faq_answer_2)),
            Pair(view.findViewById(R.id.faq_section_3), view.findViewById(R.id.faq_answer_3)),
            Pair(view.findViewById(R.id.faq_section_4), view.findViewById(R.id.faq_answer_4)),
            Pair(view.findViewById(R.id.faq_section_5), view.findViewById(R.id.faq_answer_5))
        )

        // Set click listeners for FAQ sections
        for ((section, answer) in faqSections) {
            section.setOnClickListener {
                toggleAnswer(answer)
            }
        }

        // Set click listener for email button
        view.findViewById<View>(R.id.button_email).setOnClickListener {
            sendEmail()
        }

        // Set click listener for chat support button
        view.findViewById<View>(R.id.button_chat_support).setOnClickListener {
            chatSupport()
        }
    }

    private fun toggleAnswer(answerView: TextView) {
        answerView.visibility = if (answerView.visibility == View.GONE) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    private fun sendEmail() {
        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822" // Use appropriate MIME type
            putExtra(Intent.EXTRA_EMAIL, arrayOf("help@crimsoncare.in"))
            putExtra(Intent.EXTRA_SUBJECT, "Help Request")
            putExtra(Intent.EXTRA_TEXT, "Your message here...") // Optional
        }
        try {
            startActivity(Intent.createChooser(emailIntent, "Send email using..."))
        } catch (ex: android.content.ActivityNotFoundException) {
            Toast.makeText(requireContext(), "No email clients installed.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun chatSupport() {
        val phoneIntent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:9902981023")
        }
        if (phoneIntent.resolveActivity(requireActivity().packageManager) != null) {
            startActivity(phoneIntent)
        }
    }
}
