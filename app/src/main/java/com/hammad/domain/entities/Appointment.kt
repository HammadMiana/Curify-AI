package com.hammad.domain.entities

data class Appointment(
    var id: String = "",
    var doctorId: String = "",
    var doctorName: String = "",
    var doctorEmail: String = "",
    var patientName: String = "",
    var patientEmail: String = "",
    var date: String = "",
    var time: String = "",
    var status: String = "Pending"
)
