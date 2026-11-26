package com.hammad.curify.chat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.hammad.curify.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChatHostActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_host)

        val chatType = intent.getStringExtra("chatType")

        val fragment = when (chatType) {
            "AI" -> AiChatFragment()
            "DOCTOR" -> DoctorUserChatFragment().apply {
                arguments = intent.extras
            }
            else -> {
                finish()
                return
            }
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.chatContainer, fragment)
            .commit()
    }
}
