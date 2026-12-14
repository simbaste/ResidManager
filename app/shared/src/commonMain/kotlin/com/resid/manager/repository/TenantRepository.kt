package com.resid.manager.repository

import com.resid.manager.dto.ErrorResponse
import com.resid.manager.dto.GuarantorDto
import com.resid.manager.dto.TenantClaimRequest
import com.resid.manager.dto.TenantClaimResponse
import com.resid.manager.dto.TenantCodeResponse
import com.resid.manager.dto.TenantCreateRequest
import com.resid.manager.dto.TenantDto
import com.resid.manager.dto.TenantUpdateRequest
import com.resid.manager.network.ApiClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

interface TenantRepository {
    suspend fun fetchTenants(token: String, residenceId: String): Result<List<TenantDto>>
    suspend fun fetchTenantById(token: String, tenantId: String): Result<TenantDto>
    suspend fun createTenant(token: String, residenceId: String, request: TenantCreateRequest): Result<TenantDto>
    suspend fun updateTenant(token: String, tenantId: String, request: TenantUpdateRequest): Result<TenantDto>
    suspend fun deleteTenant(token: String, tenantId: String): Result<Unit>
    suspend fun generateCode(token: String, tenantId: String): Result<TenantCodeResponse>
    suspend fun claimTenant(token: String, code: String): Result<TenantClaimResponse>
    suspend fun fetchGuarantorsByTenant(token: String, tenantId: String): Result<List<GuarantorDto>>
}

class TenantRepositoryImpl(
    private val httpClient: HttpClient
) : TenantRepository {

    override suspend fun fetchTenants(token: String, residenceId: String): Result<List<TenantDto>> {
        return try {
            val response = httpClient.get("${ApiClient.BASE_URL}/api/residences/$residenceId/tenants") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorBody = response.body<ErrorResponse>()
                Result.failure(Exception(errorBody.message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la récupération des locataires : ${e.message}"))
        }
    }

    override suspend fun fetchTenantById(token: String, tenantId: String): Result<TenantDto> {
        return try {
            val response = httpClient.get("${ApiClient.BASE_URL}/api/tenants/$tenantId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorBody = response.body<ErrorResponse>()
                Result.failure(Exception(errorBody.message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la récupération de la fiche locataire : ${e.message}"))
        }
    }

    override suspend fun createTenant(token: String, residenceId: String, request: TenantCreateRequest): Result<TenantDto> {
        return try {
            val response = httpClient.post("${ApiClient.BASE_URL}/api/residences/$residenceId/tenants") {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer $token")
                setBody(request)
            }
            if (response.status == HttpStatusCode.Created || response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorBody = response.body<ErrorResponse>()
                Result.failure(Exception(errorBody.message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la création du locataire : ${e.message}"))
        }
    }

    override suspend fun updateTenant(token: String, tenantId: String, request: TenantUpdateRequest): Result<TenantDto> {
        return try {
            val response = httpClient.put("${ApiClient.BASE_URL}/api/tenants/$tenantId") {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer $token")
                setBody(request)
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorMsg = try {
                    response.body<ErrorResponse>().message
                } catch (_: Exception) {
                    response.body<String>().ifBlank { "Erreur HTTP ${response.status}" }
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la mise à jour du locataire : ${e.message}"))
        }
    }

    override suspend fun deleteTenant(token: String, tenantId: String): Result<Unit> {
        return try {
            val response = httpClient.delete("${ApiClient.BASE_URL}/api/tenants/$tenantId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            if (response.status == HttpStatusCode.OK || response.status == HttpStatusCode.NoContent) {
                Result.success(Unit)
            } else {
                val errorBody = response.body<ErrorResponse>()
                Result.failure(Exception(errorBody.message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la suppression du locataire : ${e.message}"))
        }
    }

    override suspend fun generateCode(token: String, tenantId: String): Result<TenantCodeResponse> {
        return try {
            val response = httpClient.post("${ApiClient.BASE_URL}/api/tenants/$tenantId/generate-code") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorBody = response.body<ErrorResponse>()
                Result.failure(Exception(errorBody.message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la génération du code d'association : ${e.message}"))
        }
    }

    override suspend fun claimTenant(token: String, code: String): Result<TenantClaimResponse> {
        return try {
            val request = TenantClaimRequest(code = code)
            val response = httpClient.post("${ApiClient.BASE_URL}/api/tenants/claim") {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer $token")
                setBody(request)
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorBody = response.body<ErrorResponse>()
                Result.failure(Exception(errorBody.message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de l'association du dossier locataire : ${e.message}"))
        }
    }

    override suspend fun fetchGuarantorsByTenant(token: String, tenantId: String): Result<List<GuarantorDto>> {
        return try {
            val response = httpClient.get("${ApiClient.BASE_URL}/api/tenants/$tenantId/guarantors") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            if (response.status == HttpStatusCode.OK) {
                Result.success(response.body())
            } else {
                val errorBody = response.body<ErrorResponse>()
                Result.failure(Exception(errorBody.message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la récupération des garants : ${e.message}"))
        }
    }
}
