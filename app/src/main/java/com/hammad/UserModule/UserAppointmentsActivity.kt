package com.hammad.UserModule

import UserAppointmentsAdapter
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.chat.ChatHostActivity
import com.hammad.curify.databinding.ActivityUserAppointmentsBinding

class UserAppointmentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserAppointmentsBinding
    private val db = FirebaseFirestore.getInstance()
    private val list = ArrayList<UserAppointmentModel>()
    private lateinit var adapter: UserAppointmentsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserAppointmentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = UserAppointmentsAdapter(list,
            onLongPress = { item -> showDeleteDialog(item) },
            onChatClick = { item ->

                val intent = Intent(this, ChatHostActivity::class.java)
                intent.putExtra("chatType", "DOCTOR")          // ✅ MOST IMPORTANT
                intent.putExtra("appointmentId", item.docId)   // ✅ Firestore docId
                intent.putExtra("senderType", "user")

                startActivity(intent)
            }

        )

        binding.recyclerAppointments.layoutManager = LinearLayoutManager(this)
        binding.recyclerAppointments.adapter = adapter

        loadAppointments()
    }

    private fun loadAppointments() {
        val email = FirebaseAuth.getInstance().currentUser?.email

        db.collection("appointments")
            .whereEqualTo("patientEmail", email)
            .addSnapshotListener { snap, _ ->
                list.clear()
                if (snap != null) {
                    for (d in snap.documents) {
                        val obj = d.toObject(UserAppointmentModel::class.java)
                        if (obj != null) {
                            obj.docId = d.id
                            list.add(obj)
                        }
                    }
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun showDeleteDialog(item: UserAppointmentModel) {
        AlertDialog.Builder(this)
            .setTitle("Cancel Appointment?")
            .setMessage("Are you sure you want to cancel this appointment?")
            .setPositiveButton("Yes") { _, _ -> deleteAppointment(item) }
            .setNegativeButton("No", null)
            .show()
    }

    private fun deleteAppointment(item: UserAppointmentModel) {
        val id = item.docId ?: return

        db.collection("appointments").document(id)
            .delete()
            .addOnSuccessListener {
                android.widget.Toast.makeText(this, "Appointment cancelled", android.widget.Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                android.widget.Toast.makeText(this, "Failed to delete", android.widget.Toast.LENGTH_SHORT).show()
            }
    }
}
