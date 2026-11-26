package com.hammad.curify.medicine.prescription

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.lifecycleScope
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.hammad.curify.databinding.ActivityUploadPrescriptionBinding
import kotlinx.coroutines.launch
import com.hammad.DataSources.CloudinaryUploadHelper.Companion.initializeCloudinary

@AndroidEntryPoint
class UploadPrescriptionActivity: AppCompatActivity() {

    private lateinit var binding: ActivityUploadPrescriptionBinding
    private var imageUri: Uri? = null
    private val vm: PrescriptionViewModel by viewModels()

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            imageUri = uri
            Log.d("PrescriptionUpload", "Image picked uri=$uri")
            Glide.with(this).load(uri).into(binding.preview)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUploadPrescriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeCloudinary(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(
                binding.toolbar.paddingLeft,
                binding.toolbar.paddingTop + systemBars.top,
                binding.toolbar.paddingRight,
                binding.toolbar.paddingBottom
            )
            binding.actions.setPadding(
                binding.actions.paddingLeft,
                binding.actions.paddingTop,
                binding.actions.paddingRight,
                binding.actions.paddingBottom + systemBars.bottom
            )
            insets
        }

        binding.pick.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.upload.setOnClickListener {
            val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            if (user == null) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (imageUri == null) {
                Toast.makeText(this, "Please select image first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val uid = user.uid
            val note = binding.note.text?.toString().orEmpty()

            val path = imageUri.toString()

            binding.upload.isEnabled = false
            binding.upload.text = "Uploading..."

            vm.uploadAndSave(uid, path, note)
        }

        lifecycleScope.launch {
            vm.isSaved.collect { saved ->
                if (saved == true) {
                    Toast.makeText(this@UploadPrescriptionActivity, "Uploaded", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

        lifecycleScope.launch {
            vm.error.collect { err ->
                err?.let {
                    binding.upload.isEnabled = true
                    binding.upload.text = "Upload"
                    Toast.makeText(this@UploadPrescriptionActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
