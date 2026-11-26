package com.hammad.AdminModule

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.DataSources.CloudinaryUploadHelper
import com.hammad.curify.databinding.ActivityAdminUpdateDoctorBinding
import com.hammad.domain.entities.Doctor

class AdminUpdateDoctorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminUpdateDoctorBinding
    private var doctor: Doctor? = null
    private var selectedImageUri: Uri? = null

    private val PICK_IMAGE = 999
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminUpdateDoctorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        doctor = intent.getSerializableExtra("doctorData") as Doctor?

        if (doctor == null) {
            Toast.makeText(this, "Error loading doctor data", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadData()

        binding.btnSelectImage.setOnClickListener { pickImage() }
        binding.btnUpdateDoctor.setOnClickListener { updateDoctor() }
    }

    private fun loadData() {
        binding.etName.setText(doctor!!.name)
        binding.etAge.setText(doctor!!.age)
        binding.etGender.setText(doctor!!.gender)
        binding.etQualification.setText(doctor!!.qualification)
        binding.etSpecialization.setText(doctor!!.specialization)
        binding.etStartTime.setText(doctor!!.startTime)
        binding.etEndTime.setText(doctor!!.endTime)
        binding.etHospital.setText(doctor!!.hospital)
        binding.etFee.setText(doctor!!.fee.replace(" PKR", ""))
        binding.etEmail.setText(doctor!!.email)

        Glide.with(this)
            .load(doctor!!.photo)
            .into(binding.imgDoctor)
    }

    private fun pickImage() {
        val i = Intent(Intent.ACTION_GET_CONTENT)
        i.type = "image/*"
        startActivityForResult(i, PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            binding.imgDoctor.setImageURI(selectedImageUri)
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun updateDoctor() {

        val dialog = ProgressDialog(this)
        dialog.setMessage("Updating doctor...")
        dialog.setCancelable(false)
        dialog.show()


        doctor!!.apply {
            name = binding.etName.text.toString()
            age = binding.etAge.text.toString()
            gender = binding.etGender.text.toString()
            qualification = binding.etQualification.text.toString()
            specialization = binding.etSpecialization.text.toString()
            startTime = binding.etStartTime.text.toString()
            endTime = binding.etEndTime.text.toString()
            hospital = binding.etHospital.text.toString()
            fee = binding.etFee.text.toString() + " PKR"
            email = binding.etEmail.text.toString()
        }


        if (selectedImageUri == null) {
            saveToFirestore(dialog)
            return
        }


        CloudinaryUploadHelper().uploadFile(selectedImageUri.toString()) { success, url ->
            if (!success || url == null) {
                dialog.dismiss()
                Toast.makeText(this, "Image upload failed!", Toast.LENGTH_SHORT).show()
                return@uploadFile
            }

            doctor!!.photo = url
            saveToFirestore(dialog)
        }
    }

    private fun saveToFirestore(dialog: ProgressDialog) {
        db.collection("Doctors")
            .document(doctor!!.id)
            .set(doctor!!)
            .addOnSuccessListener {
                dialog.dismiss()
                Toast.makeText(this, "Doctor Updated!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                dialog.dismiss()
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
    }
}
