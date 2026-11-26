package com.hammad.curify.di

import com.hammad.data.repositories.MedicineRepository
import com.hammad.data.repositories.MyCartRepository
import com.hammad.data.repositories.PrescriptionRepository
import com.hammad.data.repositories.StorageRepository
import com.hammad.domain.repositories.MedicineRepositoryContract
import com.hammad.domain.repositories.MyCartRepositoryContract
import com.hammad.domain.repositories.PrescriptionRepositoryContract
import com.hammad.domain.repositories.StorageRepositoryContract
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMedicineRepository(
        impl: MedicineRepository
    ): MedicineRepositoryContract

    @Binds
    @Singleton
    abstract fun bindMyCartRepository(
        impl: MyCartRepository
    ): MyCartRepositoryContract

    @Binds
    @Singleton
    abstract fun bindPrescriptionRepository(
        impl: PrescriptionRepository
    ): PrescriptionRepositoryContract

    // ⭐ MISSING BINDING ADDED HERE
    @Binds
    @Singleton
    abstract fun bindStorageRepository(
        impl: StorageRepository
    ): StorageRepositoryContract
}
