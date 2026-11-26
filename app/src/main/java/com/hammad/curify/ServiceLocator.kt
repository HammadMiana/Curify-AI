package com.hammad.curify

import com.hammad.data.repositories.AuthRepository
import com.hammad.data.repositories.PrescriptionRepository
import com.hammad.data.repositories.StorageRepository
import com.hammad.domain.repositories.AuthRepositoryContract
import com.hammad.domain.repositories.PrescriptionRepositoryContract
import com.hammad.domain.repositories.StorageRepositoryContract

/**
 * Minimal service locator to provide abstractions. Replace with a DI framework later (e.g., Hilt).
 */
object ServiceLocator {
    val authRepository: AuthRepositoryContract by lazy { AuthRepository() }
    val storageRepository: StorageRepositoryContract by lazy { StorageRepository() }
    val prescriptionRepository: PrescriptionRepositoryContract by lazy { PrescriptionRepository() }
}

