package com.example.bb2

import android.Manifest
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class ScheduleFragment : Fragment(R.layout.fragment_schedule) {

    private lateinit var btnSelectDate: Button
    private lateinit var btnSelectTime: Button
    private lateinit var btnSubmit: Button

    private lateinit var tvSelectedDate: TextView
    private lateinit var tvSelectedTime: TextView
    private lateinit var tvBookingDetails: TextView

    private var selectedDate: Date? = null
    private var selectedTime: String? = null

    private val CHANNEL_ID = "booking_notifications"
    private lateinit var db: FirebaseFirestore

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()

        btnSelectDate = view.findViewById(R.id.btnSelectDate)
        btnSelectTime = view.findViewById(R.id.btnSelectTime)
        btnSubmit = view.findViewById(R.id.btnSubmit)

        tvSelectedDate = view.findViewById(R.id.tvSelectedDate)
        tvSelectedTime = view.findViewById(R.id.tvSelectedTime)
        tvBookingDetails = view.findViewById(R.id.tvBookingDetails)

        createNotificationChannel()
        requestNotificationPermission()

        btnSelectDate.setOnClickListener { selectDate() }
        btnSelectTime.setOnClickListener { selectTime() }
        btnSubmit.setOnClickListener { validateBooking() }
    }

    private fun selectDate() {
        val datePicker = MaterialDatePicker.Builder.datePicker().build()
        datePicker.show(childFragmentManager, "DATE_PICKER")
        datePicker.addOnPositiveButtonClickListener { dateInMillis ->
            selectedDate = Date(dateInMillis)
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            tvSelectedDate.text = "Selected Date: ${sdf.format(selectedDate)}"
        }
    }

    private fun selectTime() {
        val timeOptions = arrayOf("09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00")
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Select Time")
        builder.setItems(timeOptions) { _, which ->
            selectedTime = timeOptions[which]
            tvSelectedTime.text = "Selected Time: $selectedTime"
        }
        builder.show()
    }

    private fun validateBooking() {
        if (selectedDate == null || selectedTime == null) {
            Toast.makeText(requireContext(), "Please select both date and time", Toast.LENGTH_SHORT).show()
            return
        }

        val currentTime = Calendar.getInstance()
        val selectedDateTime = Calendar.getInstance()
        selectedDateTime.time = selectedDate!!

        val thirtyDaysLater = currentTime.clone() as Calendar
        thirtyDaysLater.add(Calendar.DAY_OF_YEAR, 30)

        if (selectedDateTime.before(currentTime)) {
            Toast.makeText(requireContext(), "Bookings cannot be made for past dates", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDateTime.after(thirtyDaysLater)) {
            Toast.makeText(requireContext(), "Bookings can only be made for the next 30 days", Toast.LENGTH_SHORT).show()
            return
        }

        storeBookingInFirebase(selectedDate!!, selectedTime!!)
    }

    private fun storeBookingInFirebase(date: Date, time: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val bookingData = hashMapOf("date" to date, "time" to time)

        db.collection("users").document(userId).collection("bookings")
            .add(bookingData)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Booking saved successfully!", Toast.LENGTH_SHORT).show()
                sendNotification(date, time)
                displayBookingDetails(date, time)

                // Retrieve user details for email
                db.collection("users").document(userId).get()
                    .addOnSuccessListener { document ->
                        if (document != null) {
                            val name = document.getString("name") ?: "User"
                            val email = document.getString("email") ?: "no-email@example.com"
                            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)
                            sendBookingEmail(name, email, dateStr, time)
                        }
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Error saving booking: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun displayBookingDetails(date: Date, time: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document != null) {
                    val name = document.getString("name") ?: "Unknown Name"
                    val email = document.getString("email") ?: "Unknown Email"
                    val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)

                    tvBookingDetails.text = """
                        Booking Details:
                        Name: $name
                        Email: $email
                        Date: $dateStr
                        Time: $time
                    """.trimIndent()
                    tvBookingDetails.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Failed to load user details: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun sendBookingEmail(name: String, email: String, date: String, time: String) {
        val subject = "Booking Confirmation"
        val message = """
            Hello $name,
            
            Thank you for scheduling with us! Here are your booking details:
            
            Date: $date
            Time: $time
            
            Please reach out if you have any questions.
            
            Best regards,
            Crimson Care 
        """.trimIndent()

        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(email)) // Recipient's email
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, message)
        }

        try {
            startActivity(Intent.createChooser(emailIntent, "Send email using..."))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "No email clients installed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendNotification(date: Date, time: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {

            val notificationManager = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val intent = Intent(requireContext(), MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(requireContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            val notification = NotificationCompat.Builder(requireContext(), CHANNEL_ID)
                .setSmallIcon(R.drawable.bbc)
                .setContentTitle("Booking Confirmed")
                .setContentText("Booking confirmed for ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)} at $time")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            notificationManager.notify(1, notification.build())
        } else {
            Toast.makeText(requireContext(), "Notification permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Booking Notifications", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Notifications for booking confirmations"
            }
            val notificationManager = requireContext().getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(requireContext(), "Notification permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }
}
