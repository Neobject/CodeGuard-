// Файл: GetVulnerabilitiesUseCase.kt та ServiceLocator.kt
package com.codeguard.domain

import com.codeguard.data.VulnerabilityRepository
import com.codeguard.data.VulnerabilityRepositoryImpl

class GetVulnerabilitiesUseCase(private val repository: VulnerabilityRepository) {
    suspend fun execute() = repository.getVulnerabilities()
}

object ServiceLocator {
    fun provideRepository(): VulnerabilityRepository = VulnerabilityRepositoryImpl()
    fun provideUseCase(): GetVulnerabilitiesUseCase = GetVulnerabilitiesUseCase(provideRepository())
}