package com.hammad.AuthenticationModule

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.hammad.AdminModule.AdminMainScreen
import com.hammad.AdminModule.AuthViewModel
import com.hammad.DoctorModule.DoctorDashboard
import com.hammad.curify.MainActivity
import com.hammad.curify.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var progressDialog: ProgressDialog
    private lateinit var viewModel: AuthViewModel

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = AuthViewModel()
        viewModel.checkcurrentuser()

        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Please wait")
        progressDialog.setCancelable(false)

        // ---------- ERROR LISTENER ----------
        lifecycleScope.launch {
            viewModel.failureMessage.collect {
                if (it != null) {
                    progressDialog.dismiss()
                    Toast.makeText(this@LoginActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // ---------- LOGIN SUCCESS LISTENER ----------
        lifecycleScope.launch {
            viewModel.currentUser.collect { user ->

                if (user != null) {
                    progressDialog.dismiss()

                    val email = user.email ?: return@collect

                    // CHECK: ADMIN LOGIN
                    if (email == "curify90@gmail.com") {
                        startActivity(Intent(this@LoginActivity, AdminMainScreen::class.java))
                        finish()
                        return@collect
                    }

                    // CHECK: DOCTOR LOGIN
                    db.collection("Doctors")
                        .whereEqualTo("email", email)
                        .get()
                        .addOnSuccessListener { snap ->

                            if (!snap.isEmpty) {
                                // ----- SAVE DOCTOR FCM TOKEN -----
                                FirebaseMessaging.getInstance().token
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            val token = task.result
                                            db.collection("Doctors")
                                                .document(email)
                                                .update("fcmToken", token)
                                        }
                                    }

                                startActivity(Intent(this@LoginActivity, DoctorDashboard::class.java))
                                finish()
                            } else {

                                // ----- NORMAL USER LOGIN → SAVE USER TOKEN -----
                                FirebaseMessaging.getInstance().token
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            val token = task.result
                                            db.collection("users")
                                                .document(email)
                                                .update("fcmToken", token)
                                        }
                                    }

                                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                finish()
                            }
                        }
                }
            }
        }

        // ---------- BUTTONS ----------
        binding.signupbtn.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
            finish()
        }

        binding.forgotbtn.setOnClickListener {
            startActivity(Intent(this, Forgetpassword::class.java))
            finish()
        }

        binding.backbtn.setOnClickListener { finish() }

        // ---------- LOGIN BUTTON ----------
        binding.loginbtn.setOnClickListener {

            val email = binding.email.text.toString()
            val password = binding.password.text.toString()

            if (!email.contains("@")) {
                Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            // ADMIN SPECIAL LOGIN (STATIC)
            if (email == "curify90@gmail.com" && password == "66732979") {
                startActivity(Intent(this@LoginActivity, AdminMainScreen::class.java))
                finish()
            } else {
                progressDialog.show()
                viewModel.login(email, password)
            }
        }
    }
}
