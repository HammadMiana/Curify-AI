package com.hammad.curify.chat

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.hammad.adapters.GenericListAdapter
import com.hammad.curify.databinding.FragmentChatBinding
import com.hammad.curify.databinding.ItemChatMessageBinding
import com.hammad.DataSources.CloudinaryUploadHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DoctorUserChatFragment : Fragment() {

    private lateinit var binding: FragmentChatBinding
    private val viewModel: ChatViewModel by viewModels()

    // ✅ REAL Doctor–User Adapter
    private lateinit var realAdapter: GenericListAdapter<ChatMessage, ItemChatMessageBinding>

    private var imageUri: Uri? = null

    private val appointmentId: String by lazy {
        requireActivity().intent.getStringExtra("appointmentId") ?: ""
    }

    private val senderType: String by lazy {
        requireActivity().intent.getStringExtra("senderType") ?: "user"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        CloudinaryUploadHelper.initializeCloudinary(requireContext())

        // ================= ✅ REAL CHAT ADAPTER =================

        realAdapter = GenericListAdapter(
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

                if (item.senderType == "user") {
                    b.userBubble.visibility = View.VISIBLE
                    b.userRole.text = "USER"
                    b.userText.text = item.text
                } else {
                    b.aiBubble.visibility = View.VISIBLE
                    b.aiRole.text = "DOCTOR"
                    b.aiText.text = item.text
                }
            },
            diff = GenericListAdapter.simpleDiff(
                areItemsTheSame = { o, n -> o.messageId == n.messageId },
                areContentsTheSame = { o, n -> o == n }
            )
        )

        binding.messages.layoutManager =
            LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }

        binding.messages.adapter = realAdapter

        // ✅ LISTEN REAL-TIME CHAT
        if (appointmentId.isNotEmpty()) {
            viewModel.listenToChat(appointmentId)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.realChatMessages.collect { msgs ->
                realAdapter.submitList(msgs)
                if (msgs.isNotEmpty()) {
                    binding.messages.scrollToPosition(msgs.size - 1)
                }
            }
        }

        // ================= ✅ SEND TEXT MESSAGE =================

        binding.sendButton.setOnClickListener {
            val text = binding.input.text?.toString()?.trim().orEmpty()

            if (text.isNotEmpty()) {
                viewModel.sendUserDoctorMessage(
                    appointmentId = appointmentId,
                    text = text,
                    senderType = senderType
                )

                binding.input.setText("")
            }
        }

        // ================= ✅ IMAGE PICK =================

        binding.attachImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            imagePickerLauncher.launch(intent)
        }
    }

    // ================= ✅ IMAGE PICKER RESULT =================

    private val imagePickerLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {
                imageUri = result.data?.data
                uploadImageToCloudinary()
            }
        }

    // ================= ✅ CLOUDINARY UPLOAD =================

    private fun uploadImageToCloudinary() {
        val uri = imageUri ?: return

        val uploader = CloudinaryUploadHelper()

        uploader.uploadFile(uri.toString()) { success, imageUrl ->

            if (success && !imageUrl.isNullOrEmpty()) {

                viewModel.sendUserDoctorMessage(
                    appointmentId = appointmentId,
                    text = "📷 Image",
                    imageUrl = imageUrl,
                    senderType = senderType
                )
            }
        }
    }
}
