package com.resid.manager.service

import com.resid.manager.data.HttpError
import com.resid.manager.data.InvitationStatus
import com.resid.manager.data.Residence
import com.resid.manager.data.ResidenceMembers
import com.resid.manager.data.Role
import com.resid.manager.data.Tenant
import com.resid.manager.data.Tenants
import com.resid.manager.data.User
import com.resid.manager.dto.TenantClaimResponse
import com.resid.manager.dto.TenantCodeResponse
import com.resid.manager.dto.TenantCreateRequest
import com.resid.manager.dto.TenantDto
import com.resid.manager.dto.TenantUpdateRequest
import io.ktor.http.HttpStatusCode
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import java.security.SecureRandom
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

object TenantService {

    private val secureRandom = SecureRandom()
    private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // Sans 0, 1, I, O pour lisibilité

    fun generateReadableCode(): String {
        fun randomSegment(length: Int) = (1..length)
            .map { CODE_ALPHABET[secureRandom.nextInt(CODE_ALPHABET.length)] }
            .joinToString("")
        return "${randomSegment(4)}-${randomSegment(4)}"
    }

    suspend fun getTenantsByResidence(
        requesterId: UUID,
        residenceId: UUID
    ): List<TenantDto> = dbQuery {
        if (!InvitationService.isResidenceAdmin(requesterId, residenceId)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit : Seuls les gestionnaires peuvent lister les locataires.")
        }
        Tenant.find { Tenants.residenceId eq residenceId }
            .orderBy(Tenants.createdAt to SortOrder.DESC)
            .map { it.toTenantDto() }
    }

    suspend fun getTenantById(
        requesterId: UUID,
        tenantId: UUID
    ): TenantDto = dbQuery {
        val tenant = Tenant.findById(tenantId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Fiche locataire introuvable.")

        val isManager = InvitationService.isResidenceAdmin(requesterId, tenant.residence.id.value)
        val isLinkedUser = tenant.user?.id?.value == requesterId

        if (!isManager && !isLinkedUser) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit.")
        }
        tenant.toTenantDto()
    }

    suspend fun createTenant(
        requesterId: UUID,
        residenceId: UUID,
        request: TenantCreateRequest
    ): TenantDto = dbQuery {
        if (!InvitationService.isResidenceAdmin(requesterId, residenceId)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit : Seuls les gestionnaires peuvent créer une fiche locataire.")
        }
        val residence = Residence.findById(residenceId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Résidence introuvable.")

        val now = LocalDateTime.now(Clock.systemUTC())
        val generatedCode = generateReadableCode()
        val expiresAt = now.plusDays(30)

        val newTenant = Tenant.new {
            this.residence = residence
            this.user = null
            this.firstName = request.firstName.trim()
            this.lastName = request.lastName.trim()
            this.email = request.email?.trim()?.lowercase()?.ifBlank { null }
            this.phone = request.phone?.trim()?.ifBlank { null }
            this.birthDate = request.birthDate?.ifBlank { null }?.let { LocalDate.parse(it) }
            this.profession = request.profession?.trim()?.ifBlank { null }
            this.idType = request.idType?.trim()?.ifBlank { null }
            this.idNumber = request.idNumber?.trim()?.ifBlank { null }
            this.idDocumentUrl = request.idDocumentUrl?.trim()?.ifBlank { null }
            this.invitationToken = generatedCode
            this.invitedAt = now
            this.invitationExpiresAt = expiresAt
            this.linkedAt = null
            this.notes = request.notes?.trim()?.ifBlank { null }
            this.createdAt = now
            this.updatedAt = now
        }
        newTenant.toTenantDto()
    }

    suspend fun updateTenant(
        requesterId: UUID,
        tenantId: UUID,
        request: TenantUpdateRequest
    ): TenantDto = dbQuery {
        val tenant = Tenant.findById(tenantId)
            ?: Tenant.find { Tenants.userId eq tenantId }.firstOrNull()
            ?: throw HttpError(HttpStatusCode.NotFound, "Fiche locataire introuvable.")

        if (!InvitationService.isResidenceAdmin(requesterId, tenant.residence.id.value)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit : Seuls les gestionnaires peuvent modifier la fiche locataire.")
        }

        val now = LocalDateTime.now(Clock.systemUTC())
        request.firstName?.let { tenant.firstName = it.trim() }
        request.lastName?.let { tenant.lastName = it.trim() }
        request.email?.let { tenant.email = it.trim().lowercase().ifBlank { null } }
        request.phone?.let { tenant.phone = it.trim().ifBlank { null } }
        request.birthDate?.let { tenant.birthDate = it.ifBlank { null }?.let { d -> LocalDate.parse(d) } }
        request.profession?.let { tenant.profession = it.trim().ifBlank { null } }
        request.idType?.let { tenant.idType = it.trim().ifBlank { null } }
        request.idNumber?.let { tenant.idNumber = it.trim().ifBlank { null } }
        request.idDocumentUrl?.let { tenant.idDocumentUrl = it.trim().ifBlank { null } }
        request.notes?.let { tenant.notes = it.trim().ifBlank { null } }
        tenant.updatedAt = now
        tenant.toTenantDto()
    }

    suspend fun generateOrRefreshCode(
        requesterId: UUID,
        tenantId: UUID
    ): TenantCodeResponse = dbQuery {
        val tenant = Tenant.findById(tenantId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Fiche locataire introuvable.")

        if (!InvitationService.isResidenceAdmin(requesterId, tenant.residence.id.value)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit.")
        }

        if (tenant.user != null) {
            throw HttpError(HttpStatusCode.Conflict, "Cette fiche locataire est déjà associée à un compte utilisateur.")
        }

        val now = LocalDateTime.now(Clock.systemUTC())
        val code = generateReadableCode()
        val expiresAt = now.plusDays(30)

        tenant.invitationToken = code
        tenant.invitedAt = now
        tenant.invitationExpiresAt = expiresAt
        tenant.updatedAt = now

        TenantCodeResponse(
            tenantId = tenant.id.value.toString(),
            invitationToken = code,
            invitationExpiresAt = expiresAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        )
    }

    suspend fun claimTenant(
        currentUserUuid: UUID,
        rawCode: String
    ): TenantClaimResponse = dbQuery {
        val cleanCode = rawCode.trim().uppercase()
        if (cleanCode.isBlank()) {
            throw HttpError(HttpStatusCode.BadRequest, "Code d'association invalide ou vide.")
        }

        val tenant = Tenant.find { Tenants.invitationToken eq cleanCode }.firstOrNull()
            ?: throw HttpError(HttpStatusCode.NotFound, "Code d'association invalide ou introuvable.")

        if (tenant.user != null) {
            throw HttpError(HttpStatusCode.Conflict, "Ce dossier locataire est déjà associé à un compte utilisateur.")
        }

        val now = LocalDateTime.now(Clock.systemUTC())
        if (tenant.invitationExpiresAt != null && tenant.invitationExpiresAt!!.isBefore(now)) {
            throw HttpError(HttpStatusCode.BadRequest, "Ce code d'association a expiré. Demandez un nouveau code à votre bailleur.")
        }

        val currentUser = User.findById(currentUserUuid)
            ?: throw HttpError(HttpStatusCode.NotFound, "Compte utilisateur introuvable.")

        // Association
        tenant.user = currentUser
        tenant.linkedAt = now
        tenant.invitationToken = null
        tenant.invitationExpiresAt = null
        tenant.updatedAt = now

        // Ajout dans residence_members en tant que TENANT (idempotent)
        ResidenceMembers.insertIgnore {
            it[userId] = currentUserUuid
            it[residenceId] = tenant.residence.id.value
            it[role] = Role.TENANT
            it[status] = InvitationStatus.ACCEPTED
            it[createdAt] = now
            it[updatedAt] = now
        }

        TenantClaimResponse(
            tenant = tenant.toTenantDto(),
            message = "Votre dossier locataire a été associé avec succès à votre compte."
        )
    }

    suspend fun deleteTenant(
        requesterId: UUID,
        tenantId: UUID
    ): Unit = dbQuery {
        val tenant = Tenant.findById(tenantId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Fiche locataire introuvable.")

        if (!InvitationService.isResidenceAdmin(requesterId, tenant.residence.id.value)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit.")
        }

        tenant.delete()
    }
}

fun Tenant.toTenantDto(): TenantDto {
    val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    return TenantDto(
        id = this.id.value.toString(),
        residenceId = this.residence.id.value.toString(),
        userId = this.user?.id?.value?.toString(),
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        phone = this.phone,
        birthDate = this.birthDate?.toString(),
        profession = this.profession,
        idType = this.idType,
        idNumber = this.idNumber,
        idDocumentUrl = this.idDocumentUrl,
        invitationToken = this.invitationToken,
        invitedAt = this.invitedAt?.format(formatter),
        invitationExpiresAt = this.invitationExpiresAt?.format(formatter),
        linkedAt = this.linkedAt?.format(formatter),
        isLinked = this.user != null,
        notes = this.notes,
        createdAt = this.createdAt.format(formatter),
        updatedAt = this.updatedAt.format(formatter)
    )
}
