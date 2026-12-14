package com.resid.manager.dto

import kotlinx.serialization.Serializable

@Serializable
data class TenantDto(
    val id: String,
    val residenceId: String,
    val userId: String? = null,
    val firstName: String,
    val lastName: String,
    val email: String? = null,
    val phone: String? = null,
    val birthDate: String? = null,
    val profession: String? = null,
    val idType: String? = null,
    val idNumber: String? = null,
    val idDocumentUrl: String? = null,
    val invitationToken: String? = null,
    val invitedAt: String? = null,
    val invitationExpiresAt: String? = null,
    val linkedAt: String? = null,
    val isLinked: Boolean = userId != null,
    val notes: String? = null,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class TenantCreateRequest(
    val firstName: String,
    val lastName: String,
    val email: String? = null,
    val phone: String? = null,
    val birthDate: String? = null,
    val profession: String? = null,
    val idType: String? = null,
    val idNumber: String? = null,
    val idDocumentUrl: String? = null,
    val notes: String? = null
)

@Serializable
data class TenantUpdateRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val birthDate: String? = null,
    val profession: String? = null,
    val idType: String? = null,
    val idNumber: String? = null,
    val idDocumentUrl: String? = null,
    val notes: String? = null
)

@Serializable
data class TenantCodeResponse(
    val tenantId: String,
    val invitationToken: String,
    val invitationExpiresAt: String
)

@Serializable
data class TenantClaimRequest(
    val code: String
)

@Serializable
data class TenantClaimResponse(
    val tenant: TenantDto,
    val message: String
)
