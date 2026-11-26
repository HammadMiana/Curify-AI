package com.hammad.DoctorModule

data class AppointmentModel(
    var id: String = "",
    var doctorEmail: String = "",
    var doctorName: String = "",
    var patientName: String = "",
    var patientEmail: String = "",
    var date: String = "",
    var time: String = "",
    var status: String = "",
    var doctorUnread: Boolean = false
)
