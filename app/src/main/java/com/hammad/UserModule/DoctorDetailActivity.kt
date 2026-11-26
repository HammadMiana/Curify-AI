package com.hammad.UserModule

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.hammad.curify.databinding.ActivityDoctorDetailBinding
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class DoctorDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoctorDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val name = intent.getStringExtra("name") ?: ""
        val specialization = intent.getStringExtra("specialization") ?: ""
        val qualification = intent.getStringExtra("qualification") ?: ""
        val gender = intent.getStringExtra("gender") ?: ""
        val age = intent.getStringExtra("age") ?: ""
        val hospital = intent.getStringExtra("hospital") ?: ""
        val fee = intent.getStringExtra("fee") ?: ""
        val startTime = intent.getStringExtra("startTime") ?: ""
        val endTime = intent.getStringExtra("endTime") ?: ""
        val email = intent.getStringExtra("email") ?: ""
        val image = intent.getStringExtra("photo") ?: ""


        binding.txtName.text = name
        binding.txtSpecialization.text = specialization
        binding.txtQualification.text = qualification
        binding.txtGender.text = gender
        binding.txtAge.text = "$age Years"
        binding.txtHospital.text = hospital
        binding.txtFee.text = fee
        binding.txtTime.text = "$startTime to $endTime"
        binding.txtEmail.text = email

        Glide.with(this).load(image).into(binding.imgDoctor)


        val formatter = DateTimeFormatter.ofPattern("H:mm")
        val now = LocalTime.now()

        try {
            val s = LocalTime.parse(startTime, formatter)
            val e = LocalTime.parse(endTime, formatter)

            if (now.isAfter(s) && now.isBefore(e)) {
                binding.txtStatus.text = "Available"
                binding.statusDot.setImageResource(com.hammad.curify.R.drawable.green_dot)
            } else {
                binding.txtStatus.text = "Offline"
                binding.statusDot.setImageResource(com.hammad.curify.R.drawable.red_dot)
            }
        } catch (ex: Exception) {
            binding.txtStatus.text = "Offline"
            binding.statusDot.setImageResource(com.hammad.curify.R.drawable.red_dot)
        }


        binding.btnBook.setOnClickListener {
            val intent = Intent(this, BookAppointmentActivity::class.java)
            intent.putExtra("doctorName", name)
            intent.putExtra("doctorEmail", email)
            startActivity(intent)
        }
    }
}
