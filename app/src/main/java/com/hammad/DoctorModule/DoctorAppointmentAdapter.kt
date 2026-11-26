package com.hammad.DoctorModule

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.chat.ChatHostActivity
import com.hammad.curify.chat.ChatMessage
import com.hammad.curify.databinding.ItemAppointmentDoctorBinding

class DoctorAppointmentAdapter(
    private val items: List<AppointmentModel>
) : RecyclerView.Adapter<DoctorAppointmentAdapter.ViewHolder>() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    class ViewHolder(val binding: ItemAppointmentDoctorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAppointmentDoctorBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.patientName.text = item.patientName
        holder.binding.patientEmail.text = item.patientEmail
        holder.binding.date.text = item.date
        holder.binding.time.text = item.time
        holder.binding.status.text = item.status

        when (item.status.lowercase()) {
            "pending" -> holder.binding.status.setTextColor(Color.parseColor("#FF9800"))
            "approved" -> holder.binding.status.setTextColor(Color.parseColor("#2196F3"))
            "completed" -> holder.binding.status.setTextColor(Color.parseColor("#4CAF50"))
            "rejected" -> holder.binding.status.setTextColor(Color.parseColor("#F44336"))
        }

        holder.binding.btnAccept.setOnClickListener {
            updateStatusWithAutoMessage(item, "Approved")
        }

        holder.binding.btnReject.setOnClickListener {
            updateStatusWithAutoMessage(item, "Rejected")
        }

        holder.binding.btnComplete.setOnClickListener {
            if (item.status.equals("Approved", true)) {
                updateStatusWithAutoMessage(item, "Completed")
            } else {
                Toast.makeText(
                    holder.itemView.context,
                    "Only approved appointments are marked as completed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }


        holder.binding.unreadDot.visibility =
            if (item.doctorUnread) View.VISIBLE else View.GONE

        // 💬 CHAT WITH USER BUTTON
        holder.binding.btnChatUser.setOnClickListener {

            val intent = Intent(it.context, ChatHostActivity::class.java)
            intent.putExtra("chatType", "DOCTOR")
            intent.putExtra("appointmentId", item.id)
            intent.putExtra("senderType", "doctor")
            it.context.startActivity(intent)

            // unread clear
            db.collection("appointments")
                .document(item.id)
                .update("doctorUnread", false)
        }
    }

    private fun updateStatusWithAutoMessage(item: AppointmentModel, newStatus: String) {

        db.collection("appointments")
            .document(item.id)
            .update("status", newStatus)
            .addOnSuccessListener {

                val doctorId = auth.currentUser?.uid ?: return@addOnSuccessListener
                val chatRef = db.collection("chats")
                    .document(item.id)
                    .collection("messages")
                    .document()

                val autoText = when (newStatus.lowercase()) {
                    "approved" -> "✅ Your appointment has been approved."
                    "rejected" -> "❌ Your appointment has been rejected."
                    "completed" -> "🏁 Your consultation has been completed."
                    else -> "Status updated."
                }

                val message = ChatMessage(
                    messageId = chatRef.id,
                    chatId = item.id,
                    senderId = doctorId,
                    senderType = "doctor",
                    text = autoText,
                    imageUrl = null,
                    timestamp = System.currentTimeMillis()
                )

                chatRef.set(message)

                // user ko unread mark
                db.collection("appointments")
                    .document(item.id)
                    .update("userUnread", true)
            }
    }
}
