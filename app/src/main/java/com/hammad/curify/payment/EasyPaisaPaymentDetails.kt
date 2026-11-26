package com.hammad.curify.payment

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.hammad.curify.databinding.ActivityEasyPaisaPaymentDetailsBinding

class EasyPaisaPaymentDetails : AppCompatActivity() {

    lateinit var binding: ActivityEasyPaisaPaymentDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEasyPaisaPaymentDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.holdernameep.setText("Muhammad Hammad Tahir")
        binding.holdernameep.isEnabled = false

        binding.holderphonenumberep.setText("03342016666")
        binding.holderphonenumberep.isEnabled = false


        binding.addbtnep.text = "Make Payment"


        binding.addbtnep.setOnClickListener {

            val launchIntent = packageManager.getLaunchIntentForPackage("pk.com.telenor.easypaisa")

            if (launchIntent != null) {
                startActivity(launchIntent)   // Easypaisa app opens
            } else {
                Toast.makeText(this, "Easypaisa app not installed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
