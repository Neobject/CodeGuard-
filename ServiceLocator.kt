package com.lessons.codeguard.di

import com.lessons.codeguard.data.VulnerabilityRepository
import com.lessons.codeguard.data.VulnerabilityRepositoryImpl
import com.lessons.codeguard.domain.GetVulnerabilitiesUseCase

interface ServiceLocator {
    fun provideRepository(): VulnerabilityRepository
    fun provideGetVulnerabilitiesUseCase(): GetVulnerabilitiesUseCase
}

object ServiceLocatorImpl : ServiceLocator {
    override fun provideRepository(): VulnerabilityRepository {
        return VulnerabilityRepositoryImpl()
    }

    override fun provideGetVulnerabilitiesUseCase(): GetVulnerabilitiesUseCase {
        return GetVulnerabilitiesUseCase(provideRepository())
    }
}