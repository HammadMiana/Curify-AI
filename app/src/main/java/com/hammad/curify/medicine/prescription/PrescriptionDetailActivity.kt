package com.hammad.curify.medicine.prescription

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.hammad.curify.databinding.ActivityPrescriptionDetailBinding

class PrescriptionDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPrescriptionDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrescriptionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val imageUrl = intent.getStringExtra("imageUrl")
        val note = intent.getStringExtra("note")
        val status = intent.getStringExtra("status")

        Glide.with(this).load(imageUrl).into(binding.prescriptionImage)
        binding.prescriptionNote.text = note ?: ""
        binding.prescriptionStatus.text = status ?: ""

            //binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
