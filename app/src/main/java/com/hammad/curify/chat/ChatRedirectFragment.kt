package com.hammad.curify.chat

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment

class ChatRedirectFragment : Fragment() {

    override fun onResume() {
        super.onResume()

        val intent = Intent(requireContext(), ChatHostActivity::class.java)
        intent.putExtra("chatType", "AI")
        startActivity(intent)

        requireActivity().supportFragmentManager.popBackStack()
    }
}
