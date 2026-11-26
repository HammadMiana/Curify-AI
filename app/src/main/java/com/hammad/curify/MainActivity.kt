package com.hammad.curify

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseUser
import com.hammad.AdminModule.AuthViewModel
import com.hammad.DataSources.CloudinaryUploadHelper
import com.hammad.curify.databinding.ActivityMainBinding
import com.hammad.data.repositories.AuthRepository
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: AuthViewModel

    companion object {
        var adminUid = "Z0cazFv6s9drY0CGi4woTEuOstj1"
        var useremail = ""
        var isAdmin = false
        var names = ""
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        CloudinaryUploadHelper.initializeCloudinary(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ CHECK USER LOGIN
        val user: FirebaseUser? = AuthRepository().getCurrentUser()
        if (user == null) {
            startActivity(
                Intent(this, com.hammad.AuthenticationModule.LoginActivity::class.java)
            )
            finish()
            return
        }

        names = user.displayName ?: "User"

        // ✅ NAV HOST
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // ✅ BOTTOM NAV (CORRECT WAY)
        val bottomNavigationView: BottomNavigationView =
            findViewById(R.id.bottomNavigation)

        bottomNavigationView.setupWithNavController(navController)

        // ✅ FORCE SYNC (FIXES SHADOW BUG)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.item_home ->
                    bottomNavigationView.menu.findItem(R.id.item_home).isChecked = true

                R.id.item_doctors ->
                    bottomNavigationView.menu.findItem(R.id.item_doctors).isChecked = true

                R.id.item_medicine ->
                    bottomNavigationView.menu.findItem(R.id.item_medicine).isChecked = true

                R.id.item_chat ->
                    bottomNavigationView.menu.findItem(R.id.item_chat).isChecked = true

                R.id.item_profile ->
                    bottomNavigationView.menu.findItem(R.id.item_profile).isChecked = true
            }
        }

        // ✅ OPTIONAL: prevent reloading on same tab tap
        bottomNavigationView.setOnItemReselectedListener {
            // do nothing
        }
    }
}
