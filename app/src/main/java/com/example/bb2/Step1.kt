package com.example.bb2

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import java.util.Calendar

class Step1Fragment : Fragment(R.layout.fragment_step1) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // References to the input fields
        val nameEditText: EditText = view.findViewById(R.id.etName)
        val dateOfBirthEditText: EditText = view.findViewById(R.id.etDateOfBirth)
        val ageEditText: EditText = view.findViewById(R.id.etAge)
        val genderRadioGroup: RadioGroup = view.findViewById(R.id.rgGender)
        val maritalStatusRadioGroup: RadioGroup = view.findViewById(R.id.rgMaritalStatus)
        val occupationEditText: EditText = view.findViewById(R.id.etOccupation)
        val weightEditText: EditText = view.findViewById(R.id.etWeight)
        val addressEditText: EditText = view.findViewById(R.id.etHomeAddress)
        val stateEditText: EditText = view.findViewById(R.id.etHomeState)
        val postcodeEditText: EditText = view.findViewById(R.id.etHomePostcode)
        val nextButton: Button = view.findViewById(R.id.btnNext)

        // Date picker for Date of Birth
        dateOfBirthEditText.setOnClickListener {
            showDatePickerDialog(dateOfBirthEditText, ageEditText)
        }

        // Setup blood type spinner
        val bloodTypeSpinner: Spinner = view.findViewById(R.id.spinnerBloodType)
        val bloodTypes = arrayOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, bloodTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        bloodTypeSpinner.adapter = adapter

        // Navigate to Step2Fragment with validation
        nextButton.setOnClickListener {
            if (validateFields(
                    nameEditText,
                    dateOfBirthEditText,
                    ageEditText,
                    genderRadioGroup,
                    maritalStatusRadioGroup,
                    occupationEditText,
                    weightEditText,
                    addressEditText,
                    stateEditText,
                    postcodeEditText
                )
            ) {
                findNavController().navigate(R.id.action_step1Fragment_to_step2Fragment)
            }
        }
    }

    private fun showDatePickerDialog(dateOfBirthEditText: EditText, ageEditText: EditText) {
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = "${selectedDay.toString().padStart(2, '0')}/" +
                        "${(selectedMonth + 1).toString().padStart(2, '0')}/$selectedYear"
                dateOfBirthEditText.setText(selectedDate)

                // Calculate age
                val age = currentYear - selectedYear -
                        if (currentMonth < selectedMonth || (currentMonth == selectedMonth && currentDay < selectedDay)) 1 else 0

                // Age validation
                if (age in 18..65) {
                    ageEditText.setText(age.toString())
                } else {
                    Toast.makeText(requireContext(), "Age must be between 18 and 65", Toast.LENGTH_SHORT).show()
                    dateOfBirthEditText.setText("")  // Clear the DOB field
                }
            },
            currentYear, currentMonth, currentDay
        )

        datePickerDialog.show()
    }

    private fun validateFields(
        nameEditText: EditText,
        dateOfBirthEditText: EditText,
        ageEditText: EditText,
        genderRadioGroup: RadioGroup,
        maritalStatusRadioGroup: RadioGroup,
        occupationEditText: EditText,
        weightEditText: EditText,
        addressEditText: EditText,
        stateEditText: EditText,
        postcodeEditText: EditText
    ): Boolean {
        var isValid = true

        if (TextUtils.isEmpty(nameEditText.text)) {
            nameEditText.error = "Name is required"
            isValid = false
        }

        if (TextUtils.isEmpty(dateOfBirthEditText.text)) {
            dateOfBirthEditText.error = "Date of Birth is required"
            isValid = false
        }

        val age = ageEditText.text.toString()
        if (TextUtils.isEmpty(age) || age.toIntOrNull() == null || age.toInt() !in 18..65) {
            ageEditText.error = "Age must be between 18 and 65"
            isValid = false
        }

        if (genderRadioGroup.checkedRadioButtonId == -1) {
            Toast.makeText(requireContext(), "Please select your gender", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        if (maritalStatusRadioGroup.checkedRadioButtonId == -1) {
            Toast.makeText(requireContext(), "Please select your marital status", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        if (TextUtils.isEmpty(occupationEditText.text)) {
            occupationEditText.error = "Occupation is required"
            isValid = false
        }

        val weight = weightEditText.text.toString()
        if (TextUtils.isEmpty(weight) || weight.toIntOrNull() == null || weight.toInt() !in 50..200) {
            weightEditText.error = "Weight must be between 50 and 200 kg"
            isValid = false
        }

        if (TextUtils.isEmpty(addressEditText.text)) {
            addressEditText.error = "Address is required"
            isValid = false
        }

        if (TextUtils.isEmpty(stateEditText.text)) {
            stateEditText.error = "State is required"
            isValid = false
        }

        val postcode = postcodeEditText.text.toString()
        if (TextUtils.isEmpty(postcode) || postcode.toIntOrNull() == null) {
            postcodeEditText.error = "Postcode must be a valid number"
            isValid = false
        }

        return isValid
    }
}
