package com.hammad.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.hammad.domain.entities.Drugs
import com.hammad.domain.repositories.MedicineRepositoryContract
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class MedicineRepository @Inject constructor() : MedicineRepositoryContract {

    // ✅ IMPORTANT FIX: Collection name STANDARDized
    private val medicineCollection =
        FirebaseFirestore.getInstance().collection("medicines")

    override suspend fun savemedicine(medicine: Drugs): Result<Boolean> {
        return try {
            val document = medicineCollection.document()
            medicine.id = document.id

            document.set(medicine).await()

            // ✅ REAL SUCCESS
            Result.success(true)

        } catch (e: Exception) {
            // ✅ REAL FAILURE
            Result.failure(e)
        }
    }

    override suspend fun deletemedicine(medId: String): Result<Boolean> {
        return try {
            medicineCollection.document(medId).delete().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatemedicine(med: Drugs): Result<Boolean> {
        return try {
            val document = medicineCollection.document(med.id)
            document.set(med).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getmedicine() =
        medicineCollection
            .snapshots()
            .map { it.toObjects(Drugs::class.java) }
}
