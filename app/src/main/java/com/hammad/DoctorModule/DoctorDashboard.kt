package com.hammad.DoctorModule

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.chat.ChatHostActivity   // ✅ CORRECT IMPORT
import com.hammad.curify.databinding.ActivityDoctorDashboardBinding

class DoctorDashboard : AppCompatActivity() {

    private lateinit var binding: ActivityDoctorDashboardBinding
    private val db = FirebaseFirestore.getInstance()
    private val appointments = ArrayList<AppointmentModel>()
    private lateinit var adapter: DoctorAppointmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Doctor Panel"

        adapter = DoctorAppointmentAdapter(appointments)


        binding.recyclerAppointments.layoutManager = LinearLayoutManager(this)
        binding.recyclerAppointments.adapter = adapter

        loadAppointments()
    }

    private fun loadAppointments() {
        val doctorEmail = FirebaseAuth.getInstance().currentUser?.email

        if (doctorEmail == null) {
            Toast.makeText(this, "Login Error", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("appointments")
            .whereEqualTo("doctorEmail", doctorEmail)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                appointments.clear()
                for (doc in snapshot!!) {
                    val data = doc.toObject(AppointmentModel::class.java)
                    data.id = doc.id
                    appointments.add(data)
                }

                adapter.notifyDataSetChanged()
            }
    }
}
