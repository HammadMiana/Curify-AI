package com.hammad.curify.medicine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hammad.domain.entities.Drugs
import com.hammad.data.repositories.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class MedicineFragmentViewModel: ViewModel(){
    val medicinerepo = MedicineRepository()

    val failuremessge = MutableStateFlow<String?>(null)
    val data= MutableStateFlow<List<Drugs>?>(null)
   // val dataone= MutableStateFlow<Medicine?>(null)


    init {
        readmedicine()
    }




    fun readmedicine(){
        viewModelScope.launch {
            medicinerepo.getmedicine().catch {
                failuremessge.value=it.message
            }

                .collect{
                    data.value=it
                }
        }
    }

}