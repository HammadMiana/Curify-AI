package com.hammad.UserModule

data class UserAppointmentModel(
    val doctorName: String = "",
    var docId: String? = null,

    val date: String = "",
    val time: String = "",
    val status: String = "",
    val note: String = ""
)
