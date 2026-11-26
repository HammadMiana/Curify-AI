package com.hammad.curify.medicine.prescription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hammad.DataSources.CloudinaryUploadHelper
import com.hammad.curify.ServiceLocator
import com.hammad.domain.entities.PrescriptionData
import com.hammad.domain.repositories.PrescriptionRepositoryContract
import com.hammad.curify.medicine.prescription.local.PrescriptionDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PrescriptionViewModel @Inject constructor(
    private val repo: PrescriptionRepositoryContract = ServiceLocator.prescriptionRepository,
    private val localDao: PrescriptionDao
): ViewModel() {

    val isUploading = MutableStateFlow(false)
    val isSaved = MutableStateFlow<Boolean?>(null)
    val error = MutableStateFlow<String?>(null)

    // DIRECT CLOUDINARY METHOD
    fun uploadAndSave(uid: String, localUriPath: String, note: String) {
        isUploading.value = true

        CloudinaryUploadHelper().uploadFile(localUriPath) { success, resultUrl ->
            viewModelScope.launch {

                if (!success || resultUrl.isNullOrBlank()) {
                    isUploading.value = false
                    error.value = "Upload failed"
                    return@launch
                }

                val model = PrescriptionData().apply {
                    imageUrl = resultUrl
                    this.note = note
                    this.uid = uid
                    status = "uploaded"
                }

                val saved = repo.save(uid, model)

                isUploading.value = false

                if (saved.isSuccess) {
                    isSaved.value = true
                } else {
                    error.value = saved.exceptionOrNull()?.localizedMessage
                }
            }
        }
    }
}
