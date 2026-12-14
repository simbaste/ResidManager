package com.resid.manager.features.tenants.usecase

import com.resid.manager.dto.GuarantorDto
import com.resid.manager.dto.TenantClaimResponse
import com.resid.manager.dto.TenantCodeResponse
import com.resid.manager.dto.TenantCreateRequest
import com.resid.manager.dto.TenantDto
import com.resid.manager.dto.TenantUpdateRequest
import com.resid.manager.repository.TenantRepository

class FetchTenantsUseCase(private val tenantRepository: TenantRepository) {
    suspend operator fun invoke(token: String, residenceId: String): Result<List<TenantDto>> {
        return tenantRepository.fetchTenants(token, residenceId)
    }
}

class FetchTenantByIdUseCase(private val tenantRepository: TenantRepository) {
    suspend operator fun invoke(token: String, tenantId: String): Result<TenantDto> {
        return tenantRepository.fetchTenantById(token, tenantId)
    }
}

class CreateTenantUseCase(private val tenantRepository: TenantRepository) {
    suspend operator fun invoke(token: String, residenceId: String, request: TenantCreateRequest): Result<TenantDto> {
        return tenantRepository.createTenant(token, residenceId, request)
    }
}

class UpdateTenantUseCase(private val tenantRepository: TenantRepository) {
    suspend operator fun invoke(token: String, tenantId: String, request: TenantUpdateRequest): Result<TenantDto> {
        return tenantRepository.updateTenant(token, tenantId, request)
    }
}

class DeleteTenantUseCase(private val tenantRepository: TenantRepository) {
    suspend operator fun invoke(token: String, tenantId: String): Result<Unit> {
        return tenantRepository.deleteTenant(token, tenantId)
    }
}

class GenerateTenantCodeUseCase(private val tenantRepository: TenantRepository) {
    suspend operator fun invoke(token: String, tenantId: String): Result<TenantCodeResponse> {
        return tenantRepository.generateCode(token, tenantId)
    }
}

class ClaimTenantUseCase(private val tenantRepository: TenantRepository) {
    suspend operator fun invoke(token: String, code: String): Result<TenantClaimResponse> {
        return tenantRepository.claimTenant(token, code)
    }
}

class FetchTenantGuarantorsUseCase(private val tenantRepository: TenantRepository) {
    suspend operator fun invoke(token: String, tenantId: String): Result<List<GuarantorDto>> {
        return tenantRepository.fetchGuarantorsByTenant(token, tenantId)
    }
}
