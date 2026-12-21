package com.resid.manager.repository

import com.resid.manager.dto.InspectionReportCreateRequest
import com.resid.manager.dto.InspectionReportDto
import com.resid.manager.dto.InspectionReportUpdateRequest
import com.resid.manager.network.ApiClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

interface InspectionRepository {
    suspend fun fetchInspectionsByLease(token: String, leaseId: String): Result<List<InspectionReportDto>>
    suspend fun fetchInspectionById(token: String, reportId: String): Result<InspectionReportDto>
    suspend fun createInspection(token: String, request: InspectionReportCreateRequest): Result<InspectionReportDto>
    suspend fun updateInspection(token: String, reportId: String, request: InspectionReportUpdateRequest): Result<InspectionReportDto>
    suspend fun deleteInspection(token: String, reportId: String): Result<Unit>
}

class InspectionRepositoryImpl(
    private val httpClient: HttpClient
) : InspectionRepository {

    override suspend fun fetchInspectionsByLease(token: String, leaseId: String): Result<List<InspectionReportDto>> {
        return try {
            val response = httpClient.get("${ApiClient.BASE_URL}/api/inspections") {
                header(HttpHeaders.Authorization, "Bearer $token")
                parameter("leaseId", leaseId)
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorMsg = ApiClient.parseErrorMessage(response, "Erreur lors de la récupération des états des lieux.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur de récupération des états des lieux : ${e.message}"))
        }
    }

    override suspend fun fetchInspectionById(token: String, reportId: String): Result<InspectionReportDto> {
        return try {
            val response = httpClient.get("${ApiClient.BASE_URL}/api/inspections/$reportId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorMsg = ApiClient.parseErrorMessage(response, "État des lieux introuvable.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la récupération de l'état des lieux : ${e.message}"))
        }
    }

    override suspend fun createInspection(token: String, request: InspectionReportCreateRequest): Result<InspectionReportDto> {
        return try {
            val response = httpClient.post("${ApiClient.BASE_URL}/api/inspections") {
                header(HttpHeaders.Authorization, "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            if (response.status == HttpStatusCode.Created || response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorMsg = ApiClient.parseErrorMessage(response, "Erreur lors de la création de l'état des lieux.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur de création de l'état des lieux : ${e.message}"))
        }
    }

    override suspend fun updateInspection(
        token: String,
        reportId: String,
        request: InspectionReportUpdateRequest
    ): Result<InspectionReportDto> {
        return try {
            val response = httpClient.put("${ApiClient.BASE_URL}/api/inspections/$reportId") {
                header(HttpHeaders.Authorization, "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorMsg = ApiClient.parseErrorMessage(response, "Erreur lors de la mise à jour de l'état des lieux.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur de mise à jour de l'état des lieux : ${e.message}"))
        }
    }

    override suspend fun deleteInspection(token: String, reportId: String): Result<Unit> {
        return try {
            val response = httpClient.delete("${ApiClient.BASE_URL}/api/inspections/$reportId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(Unit)
            } else {
                val errorMsg = ApiClient.parseErrorMessage(response, "Erreur lors de la suppression de l'état des lieux.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur de suppression de l'état des lieux : ${e.message}"))
        }
    }
}
