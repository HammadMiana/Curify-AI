package com.hammad.curify.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.hammad.adapters.GenericListAdapter
import com.hammad.curify.databinding.FragmentAiChatBinding
import com.hammad.curify.databinding.FragmentChatBinding
import com.hammad.curify.databinding.ItemChatMessageBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AiChatFragment : Fragment() {

    private lateinit var binding: FragmentAiChatBinding
    private val viewModel: AiChatViewModel by viewModels()


    private lateinit var aiAdapter: GenericListAdapter<ChatMessageUi, ItemChatMessageBinding>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentAiChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ===================== ADAPTER =====================

        aiAdapter = GenericListAdapter(
            inflate = { parent ->
                ItemChatMessageBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            },
            bind = { b, item ->

                b.userBubble.visibility = View.GONE
                b.aiBubble.visibility = View.GONE

                if (item.role == "USER") {
                    b.userBubble.visibility = View.VISIBLE
                    b.userRole.text = "YOU"
                    b.userText.text = item.text
                } else {
                    b.aiBubble.visibility = View.VISIBLE
                    b.aiRole.text = "HAMMADDOC AI"
                    b.aiText.text = item.text
                }
            },
            diff = GenericListAdapter.simpleDiff(
                areItemsTheSame = { o, n -> o.id == n.id },
                areContentsTheSame = { o, n -> o == n }
            )
        )

        binding.messages.layoutManager =
            LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }

        binding.messages.adapter = aiAdapter

        // ===================== SEND =====================

        binding.sendButton.setOnClickListener {
            val prompt = binding.input.text?.toString()?.trim().orEmpty()
            if (prompt.isNotEmpty() && !viewModel.isSending.value) {
                viewModel.send(prompt)
                binding.input.setText("")
            }
        }

        // ===================== SAFE COLLECTORS =====================

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Messages
                launch {
                    viewModel.messages.collect { msgs ->
                        aiAdapter.submitList(msgs)
                        if (msgs.isNotEmpty()) {
                            binding.messages.scrollToPosition(msgs.size - 1)
                        }
                    }
                }

                // Sending state
                launch {
                    viewModel.isSending.collect { sending ->
                        binding.sendButton.isEnabled = !sending
                        binding.sendButton.alpha = if (sending) 0.5f else 1f
                    }
                }
            }
        }
    }
}
