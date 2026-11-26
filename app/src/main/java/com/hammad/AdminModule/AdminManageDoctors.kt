package com.hammad.AdminModule

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.DataSources.CloudinaryUploadHelper
import com.hammad.curify.databinding.ActivityAdminManageDoctorsBinding
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class AdminManageDoctors : AppCompatActivity() {

    private lateinit var binding: ActivityAdminManageDoctorsBinding
    private var selectedImageUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 1001

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminManageDoctorsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Add Doctor"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        CloudinaryUploadHelper.initializeCloudinary(this)

        binding.btnSelectImage.setOnClickListener { pickImage() }
        binding.btnAddDoctor.setOnClickListener { saveDoctor() }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun pickImage() {
        val intent = Intent()
        intent.type = "image/*"
        intent.action = Intent.ACTION_GET_CONTENT
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            binding.imgDoctor.setImageURI(selectedImageUri)
        }
    }

    private fun saveDoctor() {

        val name = binding.etName.text.toString().trim()
        val age = binding.etAge.text.toString().trim()
        val gender = binding.etGender.text.toString().trim()
        val qualification = binding.etQualification.text.toString().trim()
        val specialization = binding.etSpecialization.text.toString().trim()
        val startTimeRaw = binding.etStartTime.text.toString().trim()
        val endTimeRaw = binding.etEndTime.text.toString().trim()
        val hospital = binding.etHospital.text.toString().trim()
        val fee = binding.etFee.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (selectedImageUri == null) {
            Toast.makeText(this, "Select Doctor Photo", Toast.LENGTH_SHORT).show()
            return
        }

        if (name.isEmpty() || age.isEmpty() || gender.isEmpty() ||
            qualification.isEmpty() || specialization.isEmpty() ||
            startTimeRaw.isEmpty() || endTimeRaw.isEmpty() ||
            hospital.isEmpty() || fee.isEmpty() ||
            email.isEmpty() || password.isEmpty()
        ) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }


        val startTime = convertTo24Hour(startTimeRaw)
        val endTime = convertTo24Hour(endTimeRaw)


        val dialog = ProgressDialog(this)
        dialog.setMessage("Creating doctor account...")
        dialog.setCancelable(false)
        dialog.show()


        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {

                dialog.setMessage("Uploading photo...")

                CloudinaryUploadHelper().uploadFile(selectedImageUri.toString()) { success, url ->

                    if (!success || url == null) {
                        dialog.dismiss()
                        Toast.makeText(this, "Image Upload Failed!", Toast.LENGTH_SHORT).show()
                        return@uploadFile
                    }

                    dialog.setMessage("Saving doctor data...")

                    val doctorId = db.collection("Doctors").document().id

                    val doctorData = hashMapOf(
                        "id" to doctorId,
                        "name" to name,
                        "age" to age,
                        "gender" to gender,
                        "qualification" to qualification,
                        "specialization" to specialization,
                        "photo" to url,
                        "startTime" to startTime,
                        "endTime" to endTime,
                        "status" to "available",
                        "hospital" to hospital,
                        "fee" to "$fee PKR",
                        "email" to email
                    )

                    db.collection("Doctors")
                        .document(doctorId)
                        .set(doctorData)
                        .addOnSuccessListener {
                            dialog.dismiss()
                            Toast.makeText(this, "Doctor Added!", Toast.LENGTH_LONG).show()

                            startActivity(Intent(this, AdminDoctorListActivity::class.java))
                            finish()
                        }
                        .addOnFailureListener {
                            dialog.dismiss()
                            Toast.makeText(this, "Failed to Save Data", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener {
                dialog.dismiss()
                Toast.makeText(this, "Auth Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }


    private fun convertTo24Hour(time: String): String {
        return try {
            val clean = time.replace(" ", "").uppercase() // "4:00pm" -> "4:00PM"

            val parser = DateTimeFormatter.ofPattern("h:mma")
            val formatter = DateTimeFormatter.ofPattern("H:mm")

            LocalTime.parse(clean, parser).format(formatter) // Output -> 16:00
        } catch (e: Exception) {
            time
        }
    }
}
