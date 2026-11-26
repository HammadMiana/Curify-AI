package com.hammad.UserModule

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.databinding.ActivityBookAppointmentBinding
import java.util.Calendar

class BookAppointmentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookAppointmentBinding
    private val db = FirebaseFirestore.getInstance()

    private var doctorName = ""
    private var doctorEmail = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookAppointmentBinding.inflate(layoutInflater)
        setContentView(binding.root)


        doctorName = intent.getStringExtra("doctorName") ?: ""
        doctorEmail = intent.getStringExtra("doctorEmail") ?: ""

        binding.txtDoctorName.text = doctorName

        binding.btnSelectDate.setOnClickListener { pickDate() }
        binding.btnSelectTime.setOnClickListener { pickTime() }

        binding.btnBook.setOnClickListener { saveAppointment() }
    }

    private fun pickDate() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(this,
            { _, year, month, day ->
                binding.txtSelectedDate.text = "$day-${month + 1}-$year"
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun pickTime() {
        val calendar = Calendar.getInstance()

        TimePickerDialog(this,
            { _, hour, minute ->
                binding.txtSelectedTime.text = "$hour:$minute"
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun saveAppointment() {

        val date = binding.txtSelectedDate.text.toString()
        val time = binding.txtSelectedTime.text.toString()
        val note = binding.etNote.text.toString()

        if (date.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Select date & time", Toast.LENGTH_SHORT).show()
            return
        }

        val patientEmail = FirebaseAuth.getInstance().currentUser?.email ?: "Unknown User"

        val appointmentId = db.collection("appointments").document().id

        val data = hashMapOf(
            "id" to appointmentId,
            "doctorName" to doctorName,
            "doctorEmail" to doctorEmail,
            "patientEmail" to patientEmail,
            "date" to date,
            "time" to time,
            "note" to note,
            "status" to "Pending"
        )

        db.collection("appointments")
            .document(appointmentId)
            .set(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Appointment Booked!", Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to book appointment!", Toast.LENGTH_LONG).show()
            }
    }
}
