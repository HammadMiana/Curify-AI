package com.hammad.curify.chat

data class ChatMessage(
    var messageId: String = "",
    var chatId: String = "",       // appointmentId
    var senderId: String = "",     // Firebase UID
    var senderType: String = "",   // "user" or "doctor"
    var text: String = "",         // text message
    var imageUrl: String? = null,  // image (optional)
    var timestamp: Long = System.currentTimeMillis()
)
