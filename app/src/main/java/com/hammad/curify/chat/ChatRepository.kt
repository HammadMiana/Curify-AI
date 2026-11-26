package com.hammad.curify.chat

import com.cloudinary.Api
import javax.inject.Inject

class ChatRepository @Inject constructor(
    private val service: ChatService
) {

    private val medicalSystemPrompt = """
You are HAMMADDOC AI — a professional and safe medical assistant.

Your responsibilities:
- Answer ONLY medical, health, symptoms, diseases, medicine usage, precautions, first-aid, appointments, diagnosis guidance, and wellness related queries.
- Give accurate and safe medical information.
- Always include warnings if needed (e.g., “consult a doctor if symptoms worsen”).
- For dangerous symptoms, highlight urgency safely.
- Keep responses short, clear, and easy for a normal user.
- Do NOT provide exact prescriptions or doses without a disclaimer.
- Do NOT answer engineering, political, programming, maths, or ANY non-medical topic.
  
If user asks something non-medical:
Reply with:
"I am HAMMADDOC AI, and I can only assist you with medical and health-related questions."
    """.trimIndent()


    suspend fun complete(prompt: String): String {
        return try {

            val request = ChatRequest(
                messages = listOf(
                    ApiChatMessage(role = "system", content = medicalSystemPrompt),
                    ApiChatMessage(role = "user", content = prompt)
                )
            )


            val resp = service.complete(request)

            resp.choices
                .firstOrNull()
                ?.message
                ?.content
                ?.trim()
                .orEmpty()
                .ifEmpty { "I couldn't find an answer to that." }

        } catch (t: Throwable) {
            val message = t.message ?: t.toString()
            "Error: $message"
        }
    }
}
