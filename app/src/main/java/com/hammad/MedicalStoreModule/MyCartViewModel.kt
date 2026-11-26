package com.hammad.MedicalStoreModule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hammad.domain.entities.MyCartData
import com.hammad.domain.repositories.MyCartRepositoryContract
import com.hammad.domain.repositories.StorageRepositoryContract
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyCartViewModel @Inject constructor(
    private val myCartRepository: MyCartRepositoryContract,
    private val storageRepository: StorageRepositoryContract
) : ViewModel() {

    val isSuccessfullyDeleted = MutableStateFlow<Boolean?>(null)
    val isSuccessfullySaved = MutableStateFlow<Boolean?>(null)
    val failureMessage = MutableStateFlow<String?>(null)

    val failuremessge = MutableStateFlow<String?>(null)
    val data = MutableStateFlow<List<MyCartData>?>(null)

    // -------------------------
    //  SAVE TO CART
    // -------------------------
    fun savemycart(uid: String, mycart: MyCartData) {
        viewModelScope.launch {
            val result = myCartRepository.savemycart(uid, mycart)
            if (result.isSuccess) {
                isSuccessfullySaved.value = true
            } else {
                failureMessage.value = result.exceptionOrNull()?.message
            }
        }
    }


    fun deletemycart(uid: String, cartId: String) {
        viewModelScope.launch {
            val result = myCartRepository.deletemycart(uid, cartId)
            if (result.isSuccess) {
                isSuccessfullyDeleted.value = true
            } else {
                failuremessge.value = result.exceptionOrNull()?.message
            }
        }
    }


    fun readmycart(uid: String) {
        viewModelScope.launch {
            myCartRepository.getmycart(uid)
                .catch { failuremessge.value = it.message }
                .collect { list ->
                    data.value = list
                }
        }
    }


    fun getTotalPrice(): Double {
        return data.value?.sumOf {
            val unitPrice = it.price.toDoubleOrNull() ?: 0.0
            val qty = it.quantity.toIntOrNull() ?: 0
            unitPrice * qty
        } ?: 0.0
    }
}
