package com.example.bb2

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.ScrollView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class Step2Fragment : Fragment(R.layout.fragment_step2) {

    private lateinit var rgQuestion1: RadioGroup
    private lateinit var rgQuestion2: RadioGroup
    private lateinit var rgDonationProblem: RadioGroup
    private lateinit var etSpecifyDonationProblem: EditText
    private lateinit var rgMedication: RadioGroup
    private lateinit var etSpecifyMedication: EditText
    private lateinit var rgFeverCold: RadioGroup
    private lateinit var rgHealthProblems: RadioGroup
    private lateinit var etSpecifyHealthProblem: EditText
    private lateinit var rgTattooPiercing: RadioGroup
    private lateinit var rgAlcohol: RadioGroup
    private lateinit var btnNext: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupListeners()
    }

    private fun initializeViews(view: View) {
        rgQuestion1 = view.findViewById(R.id.rgQuestion1)
        rgQuestion2 = view.findViewById(R.id.rgQuestion2)
        rgDonationProblem = view.findViewById(R.id.rgDonationProblem)
        etSpecifyDonationProblem = view.findViewById(R.id.etSpecifyDonationProblem)
        rgMedication = view.findViewById(R.id.rgMedication)
        etSpecifyMedication = view.findViewById(R.id.etSpecifyMedication)
        rgFeverCold = view.findViewById(R.id.rgFeverCold)
        rgHealthProblems = view.findViewById(R.id.rgHealthProblems)
        etSpecifyHealthProblem = view.findViewById(R.id.etSpecifyHealthProblem)
        rgTattooPiercing = view.findViewById(R.id.rgTattooPiercing)
        rgAlcohol = view.findViewById(R.id.rgAlcohol)
        btnNext = view.findViewById(R.id.btnNext)

        btnNext.isEnabled = false // Disable Next button initially
    }

    private fun setupListeners() {
        btnNext.setOnClickListener {
            if (validateForm()) {
                findNavController().navigate(R.id.action_step2Fragment_to_step3Fragment)
            }
        }

        view?.findViewById<Button>(R.id.btnBack)?.setOnClickListener {
            findNavController().navigate(R.id.action_step2Fragment_to_step1Fragment)
        }

        rgQuestion2.setOnCheckedChangeListener { _, checkedId ->
            val isVisible = checkedId == R.id.rbYesQ2
            rgDonationProblem.visibility = View.GONE
            etSpecifyDonationProblem.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        rgMedication.setOnCheckedChangeListener { _, checkedId ->
            etSpecifyMedication.visibility = if (checkedId == R.id.rbYesMedication) View.VISIBLE else View.GONE
        }

        rgHealthProblems.setOnCheckedChangeListener { _, checkedId ->
            etSpecifyHealthProblem.visibility = if (checkedId == R.id.rbYesHealthProblems) View.VISIBLE else View.GONE
        }

        // Listen to questions 4, 5, 6, and 7 for eligibility check
        rgFeverCold.setOnCheckedChangeListener { _, checkedId ->
            checkEligibility(checkedId, R.id.rbYesFeverCold, "Fever, cold, or cough in the past week")
        }

        rgHealthProblems.setOnCheckedChangeListener { _, checkedId ->
            checkEligibility(checkedId, R.id.rbYesHealthProblems, "Any past health problems")
        }

        rgTattooPiercing.setOnCheckedChangeListener { _, checkedId ->
            checkEligibility(checkedId, R.id.rbYesTattooPiercing, "Body piercing or tattooing in the past")
        }

        rgAlcohol.setOnCheckedChangeListener { _, checkedId ->
            checkEligibility(checkedId, R.id.rbYesAlcohol, "Alcohol consumption in the past 24 hours")
        }
    }

    private fun checkEligibility(checkedId: Int, yesOptionId: Int, reason: String) {
        if (checkedId == yesOptionId) {
            showIneligibilityDialog(reason)
            btnNext.isEnabled = false
        } else {
            checkIfEligible()
        }
    }

    private fun showIneligibilityDialog(reason: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Ineligible to Proceed")
            .setMessage("You are not eligible to proceed due to the following reason:\n\n$reason")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun checkIfEligible() {
        // Check that all eligibility questions (4, 5, 6, 7) are answered with "No"
        val isEligible = rgFeverCold.checkedRadioButtonId != R.id.rbYesFeverCold &&
                rgHealthProblems.checkedRadioButtonId != R.id.rbYesHealthProblems &&
                rgTattooPiercing.checkedRadioButtonId != R.id.rbYesTattooPiercing &&
                rgAlcohol.checkedRadioButtonId != R.id.rbYesAlcohol
        btnNext.isEnabled = isEligible
    }

    private fun validateForm(): Boolean {
        when {
            rgQuestion1.checkedRadioButtonId == -1 -> {
                showError("Please answer if you're feeling healthy and well today", rgQuestion1)
                return false
            }
            rgQuestion2.checkedRadioButtonId == -1 -> {
                showError("Please answer if you've donated blood before", rgQuestion2)
                return false
            }
            rgQuestion2.checkedRadioButtonId == R.id.rbYesQ2 && etSpecifyDonationProblem.text.isBlank() -> {
                showError("Please specify if you've had any problem during or after donation", etSpecifyDonationProblem)
                return false
            }
            rgMedication.checkedRadioButtonId == -1 -> {
                showError("Please answer if you've taken any medication in the past week", rgMedication)
                return false
            }
            rgMedication.checkedRadioButtonId == R.id.rbYesMedication && etSpecifyMedication.text.isBlank() -> {
                showError("Please specify the medication you've taken", etSpecifyMedication)
                return false
            }
            rgFeverCold.checkedRadioButtonId == -1 -> {
                showError("Please answer if you've suffered from fever, cold, or cough in the past week", rgFeverCold)
                return false
            }
            rgHealthProblems.checkedRadioButtonId == -1 -> {
                showError("Please answer if you have or have had any of the listed health problems", rgHealthProblems)
                return false
            }
            rgHealthProblems.checkedRadioButtonId == R.id.rbYesHealthProblems && etSpecifyHealthProblem.text.isBlank() -> {
                showError("Please specify the health problem(s) you have or have had", etSpecifyHealthProblem)
                return false
            }
            rgTattooPiercing.checkedRadioButtonId == -1 -> {
                showError("Please answer if you've had any body piercing, tattooing, or blood-letting/cupping", rgTattooPiercing)
                return false
            }
            rgAlcohol.checkedRadioButtonId == -1 -> {
                showError("Please answer if you've consumed alcohol to the point of intoxication in the past 24 hours", rgAlcohol)
                return false
            }
        }
        return true
    }

    private fun showError(message: String, view: View) {
        Snackbar.make(view, message, Snackbar.LENGTH_LONG).show()
        scrollToView(view)
    }

    private fun scrollToView(view: View) {
        view.post {
            (view.parent as? ScrollView)?.smoothScrollTo(0, view.top)
        }
    }
}
