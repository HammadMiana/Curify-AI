package com.hammad.AdminModule

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.databinding.ActivityAdminDoctorListBinding
import com.hammad.domain.entities.Doctor
import com.google.android.material.floatingactionbutton.FloatingActionButton

class AdminDoctorListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDoctorListBinding
    private val db = FirebaseFirestore.getInstance()
    private val list = ArrayList<Doctor>()
    private lateinit var adapter: AdminDoctorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDoctorListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "All Doctors"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        binding.fabAddDoctor.setOnClickListener {
            startActivity(Intent(this, AdminManageDoctors::class.java))
        }


        adapter = AdminDoctorAdapter(
            list,
            onDelete = { doctorId -> deleteDoctor(doctorId) },
            onUpdate = { doctor -> openUpdateDoctor(doctor) }
        )

        binding.recyclerDoctors.layoutManager = LinearLayoutManager(this)
        binding.recyclerDoctors.adapter = adapter

        loadDoctors()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun loadDoctors() {
        db.collection("Doctors").addSnapshotListener { snapshot, error ->
            if (error != null) {
                Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            list.clear()
            for (doc in snapshot!!) {
                val d = doc.toObject(Doctor::class.java)
                list.add(d)
            }

            adapter.notifyDataSetChanged()
        }
    }

    private fun deleteDoctor(id: String) {
        db.collection("Doctors")
            .document(id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Doctor Deleted!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun openUpdateDoctor(doctor: Doctor) {
        val i = Intent(this, AdminUpdateDoctorActivity::class.java)
        i.putExtra("doctorData", doctor)
        startActivity(i)
    }
}
