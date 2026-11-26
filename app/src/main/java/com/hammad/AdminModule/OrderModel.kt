package com.hammad.curify.admin

data class OrderModel(
    var id: String = "",
    var orderId: String = "",
    var userId: String = "",
    var userName: String = "",
    var totalAmount: String = "",
    var paymentMethod: String = "",
    var status: String = "",
    var timestamp: Long = 0L
)
