package com.example.bb2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.picasso.Picasso
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream

class ProfileFragment : Fragment() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var profileImage: ImageView
    private var imageUri: Uri? = null

    // Use Activity Result API for selecting an image
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                imageUri = uri
                profileImage.setImageURI(uri)
                // Convert image to Base64 and save to Firestore
                val base64Image = convertImageToBase64(uri)
                base64Image?.let {
                    saveImageToFirestore(it)
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Find views by ID
        profileImage = view.findViewById(R.id.profileImage)
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val etEmail: EditText = view.findViewById(R.id.etEmail)
        val etPhoneNumber: EditText = view.findViewById(R.id.etPhoneNumber)
        val btnUpdate: Button = view.findViewById(R.id.btnUpdate)
        val btnLogout: Button = view.findViewById(R.id.btnLogout) // Find logout button

        // Load user information
        val userId = auth.currentUser?.uid
        userId?.let {
            db.collection("users").document(it).get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        tvUsername.text = document.getString("name") ?: "Default Name"
                        etEmail.setText(document.getString("email") ?: "")
                        etPhoneNumber.setText(document.getString("phone") ?: "")
                        document.getString("profileImage")?.let { base64Image ->
                            val bitmap = decodeBase64ToBitmap(base64Image)
                            profileImage.setImageBitmap(bitmap)
                        }
                    } else {
                        Toast.makeText(requireActivity(), "No user data found", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(requireActivity(), "Failed to load user data", Toast.LENGTH_SHORT).show()
                }
        }

        // Set email field to non-editable
        etEmail.isEnabled = false

        // Set up profile image click listener to launch image picker
        profileImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnUpdate.setOnClickListener {
            // Update phone number
            val newPhoneNumber = etPhoneNumber.text.toString()

            userId?.let {
                db.collection("users").document(it).update("phone", newPhoneNumber)
                    .addOnSuccessListener {
                        Toast.makeText(requireActivity(), "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(requireActivity(), "Failed to update profile: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        // Set up logout button to sign out and go to main activity
        btnLogout.setOnClickListener {
            auth.signOut() // Sign out from Firebase
            val intent = Intent(requireActivity(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            requireActivity().finish() // Close the current activity
        }

        return view
    }

    // Utility function to convert image URI to Base64 string
    private fun convertImageToBase64(uri: Uri): String? {
        val contentResolver = requireActivity().contentResolver
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, byteArrayOutputStream) // Compress for size
            val imageBytes = byteArrayOutputStream.toByteArray()
            Base64.encodeToString(imageBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Save Base64 encoded image string to Firestore
    private fun saveImageToFirestore(base64Image: String) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).update("profileImage", base64Image)
            .addOnSuccessListener {
                Toast.makeText(requireActivity(), "Profile image updated successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireActivity(), "Failed to update profile image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Utility function to decode Base64 string to Bitmap
    private fun decodeBase64ToBitmap(base64Str: String): Bitmap? {
        return try {
            val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
