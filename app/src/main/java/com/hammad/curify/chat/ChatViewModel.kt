package com.hammad.curify.chat

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor() : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _realChatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val realChatMessages: StateFlow<List<ChatMessage>> = _realChatMessages

    fun sendUserDoctorMessage(
        appointmentId: String,
        text: String,
        imageUrl: String? = null,
        senderType: String
    ) {
        val senderId = auth.currentUser?.uid ?: return

        val msgRef = db.collection("chats")
            .document(appointmentId)
            .collection("messages")
            .document()

        val message = ChatMessage(
            messageId = msgRef.id,
            chatId = appointmentId,
            senderId = senderId,
            senderType = senderType,
            text = text,
            imageUrl = imageUrl,
            timestamp = System.currentTimeMillis()
        )

        msgRef.set(message)
    }

    fun listenToChat(appointmentId: String) {
        db.collection("chats")
            .document(appointmentId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { value, error ->

                if (error != null || value == null) return@addSnapshotListener

                _realChatMessages.value = value.toObjects(ChatMessage::class.java)
            }
    }
}
