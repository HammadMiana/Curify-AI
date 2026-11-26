package com.hammad.AdminModule

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.hammad.curify.databinding.ActivityAdminDoctorIntroBinding

class AdminDoctorIntroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDoctorIntroBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDoctorIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.btnContinue.setOnClickListener {
            startActivity(Intent(this, AdminDoctorListActivity::class.java))
        }
    }
}
