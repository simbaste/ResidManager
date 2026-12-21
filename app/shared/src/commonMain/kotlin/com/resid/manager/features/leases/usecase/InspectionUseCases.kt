package com.resid.manager.features.leases.usecase

import com.resid.manager.dto.InspectionReportCreateRequest
import com.resid.manager.dto.InspectionReportDto
import com.resid.manager.dto.InspectionReportUpdateRequest
import com.resid.manager.repository.InspectionRepository

class InspectionUseCases(
    private val repository: InspectionRepository
) {
    suspend fun getInspections(token: String, leaseId: String): Result<List<InspectionReportDto>> {
        return repository.fetchInspectionsByLease(token, leaseId)
    }

    suspend fun getInspectionById(token: String, reportId: String): Result<InspectionReportDto> {
        return repository.fetchInspectionById(token, reportId)
    }

    suspend fun createInspection(token: String, request: InspectionReportCreateRequest): Result<InspectionReportDto> {
        return repository.createInspection(token, request)
    }

    suspend fun updateInspection(token: String, reportId: String, request: InspectionReportUpdateRequest): Result<InspectionReportDto> {
        return repository.updateInspection(token, reportId, request)
    }

    suspend fun deleteInspection(token: String, reportId: String): Result<Unit> {
        return repository.deleteInspection(token, reportId)
    }
}
