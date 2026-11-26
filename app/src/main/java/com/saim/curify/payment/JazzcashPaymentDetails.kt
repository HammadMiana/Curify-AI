package com.saim.curify.payment

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.saim.curify.R
import com.saim.curify.databinding.ActivityJazzcashPaymentDetailsBinding

class JazzcashPaymentDetails : AppCompatActivity() {

    lateinit var binding: ActivityJazzcashPaymentDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityJazzcashPaymentDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.holdernamejc.setText("Muhammad Saim")
        binding.holdernamejc.isEnabled = false     // Disable editing

        binding.holderphonenumberjc.setText("03116449980")
        binding.holderphonenumberjc.isEnabled = false   // Disable editing


        binding.addbtnjc.text = "Make Payment"


        binding.addbtnjc.setOnClickListener {

            val launchIntent = packageManager.getLaunchIntentForPackage("https://jazzcash.onelink.me/6wyU/lnhi7jfb")

            if (launchIntent != null) {
                startActivity(launchIntent)   // JazzCash app opens
            } else {
                Toast.makeText(this, "JazzCash app not installed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
