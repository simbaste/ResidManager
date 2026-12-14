package com.resid.manager.service

import com.resid.manager.data.Currencies
import com.resid.manager.data.CurrencyEntity
import com.resid.manager.data.ElectricityStatement
import com.resid.manager.data.ElectricityStatements
import com.resid.manager.data.HttpError
import com.resid.manager.data.InvitationStatus
import com.resid.manager.data.Lease
import com.resid.manager.data.LeaseStatus
import com.resid.manager.data.Leases
import com.resid.manager.data.Residence
import com.resid.manager.data.ResidenceMembers
import com.resid.manager.data.ResidenceUnits
import com.resid.manager.data.Residences
import com.resid.manager.data.Role
import com.resid.manager.data.Tenant
import com.resid.manager.data.Tenants
import com.resid.manager.data.Users
import com.resid.manager.data.convert
import com.resid.manager.data.isAdmin
import com.resid.manager.data.isOwner
import com.resid.manager.dto.AssociatedResidenceItem
import com.resid.manager.dto.ElectricityStatementDto
import com.resid.manager.dto.InvitationStatusDto
import com.resid.manager.dto.MemberStatusUpdateRequest
import com.resid.manager.dto.ResidenceCreateRequest
import com.resid.manager.dto.ResidenceDirectoryDTO
import com.resid.manager.dto.ResidenceMemberSummaryDto
import com.resid.manager.dto.ResidenceSummaryItemDto
import com.resid.manager.dto.RoleDto
import io.ktor.http.HttpStatusCode
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

object ResidenceService {

    private fun checkResidenceAdmin(userId: UUID, residenceId: UUID): Boolean {
        return ResidenceMembers.select(ResidenceMembers.role)
            .where {
                (ResidenceMembers.userId eq userId) and
                (ResidenceMembers.residenceId eq residenceId) and
                (ResidenceMembers.status eq InvitationStatus.ACCEPTED)
            }.any { it[ResidenceMembers.role].isAdmin() }
    }

    private fun checkResidenceMember(userId: UUID, residenceId: UUID): Boolean {
        return ResidenceMembers.select(ResidenceMembers.role)
            .where {
                (ResidenceMembers.userId eq userId) and
                (ResidenceMembers.residenceId eq residenceId) and
                (ResidenceMembers.status eq InvitationStatus.ACCEPTED)
            }.any()
    }

    suspend fun isResidenceAdmin(userId: UUID, residenceId: UUID): Boolean = dbQuery {
        checkResidenceAdmin(userId, residenceId)
    }

    suspend fun isResidenceMember(userId: UUID, residenceId: UUID): Boolean = dbQuery {
        checkResidenceMember(userId, residenceId)
    }

    suspend fun isResidenceOwner(userId: UUID, residenceId: UUID): Boolean = dbQuery {
        ResidenceMembers.select(ResidenceMembers.role)
            .where {
                (ResidenceMembers.userId eq userId) and
                (ResidenceMembers.residenceId eq residenceId) and
                (ResidenceMembers.status eq InvitationStatus.ACCEPTED)
            }.any { it[ResidenceMembers.role].isOwner() }
    }

    suspend fun getDirectory(userId: UUID): ResidenceDirectoryDTO = dbQuery {
        // Query memberships for this user
        val memberships = (ResidenceMembers innerJoin Residences innerJoin Currencies)
            .select(
                Residences.id,
                Residences.name,
                Residences.address,
                Residences.photoUrl,
                Residences.kWhPrice,
                Currencies.code,
                Currencies.symbol,
                ResidenceMembers.role,
            )
            .where {
                (ResidenceMembers.userId eq userId) and
                (ResidenceMembers.status eq InvitationStatus.ACCEPTED)
            }
            .toList()

        val residenceIds = memberships.map { it[Residences.id].value }

        // Fetch unit counts for these residences in one query
        val unitCountsMap = if (residenceIds.isNotEmpty()) {
            ResidenceUnits
                .select(ResidenceUnits.residenceId, ResidenceUnits.id.count())
                .where { ResidenceUnits.residenceId inList residenceIds }
                .groupBy(ResidenceUnits.residenceId)
                .associate { it[ResidenceUnits.residenceId].value to it[ResidenceUnits.id.count()].toInt() }
        } else {
            emptyMap()
        }

        val ownedResidences = mutableListOf<ResidenceSummaryItemDto>()
        val associatedResidences = mutableListOf<AssociatedResidenceItem>()

        memberships.forEach { row ->
            val resId = row[Residences.id].value
            val role = row[ResidenceMembers.role]
            val totalUnits = unitCountsMap[resId] ?: 0

            if (role == Role.OWNER) {
                ownedResidences.add(
                    ResidenceSummaryItemDto(
                        id = resId.toString(),
                        name = row[Residences.name],
                        address = row[Residences.address],
                        photoUrl = row[Residences.photoUrl],
                        totalUnits = totalUnits,
                        currencyCode = row[Currencies.code].convert(),
                        currencySymbol = row[Currencies.symbol].convert(),
                        kWhPrice = row[Residences.kWhPrice]
                    )
                )
            } else {
                associatedResidences.add(
                    AssociatedResidenceItem(
                        id = resId.toString(),
                        name = row[Residences.name],
                        address = row[Residences.address],
                        photoUrl = row[Residences.photoUrl],
                        roleDto = role.convert(),
                        totalUnits = totalUnits,
                        currencySymbol = row[Currencies.symbol].convert(),
                        currencyCode = row[Currencies.code].convert(),
                        kWhPrice = row[Residences.kWhPrice]
                    )
                )
            }
        }

        ResidenceDirectoryDTO(
            ownedResidences = ownedResidences,
            associatedResidences = associatedResidences
        )
    }

    suspend fun getResidenceById(userId: UUID, residenceId: UUID): ResidenceSummaryItemDto = dbQuery {
        // Verify user is a member
        val isMember = ResidenceMembers.select(ResidenceMembers.role)
            .where {
                (ResidenceMembers.userId eq userId) and
                (ResidenceMembers.residenceId eq residenceId) and
                (ResidenceMembers.status eq InvitationStatus.ACCEPTED)
            }.count() > 0

        if (!isMember) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit : Vous n'êtes pas membre de cette résidence.")
        }

        val res = Residence.findById(residenceId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Résidence introuvable.")

        val totalUnits = ResidenceUnits.select(ResidenceUnits.id)
            .where { ResidenceUnits.residenceId eq residenceId }
            .count()
            .toInt()

        ResidenceSummaryItemDto(
            id = res.id.value.toString(),
            name = res.name,
            address = res.address,
            photoUrl = res.photoUrl,
            totalUnits = totalUnits,
            currencyCode = res.currency.code.convert(),
            currencySymbol = res.currency.symbol.convert()
        )
    }

    suspend fun createResidence(userId: UUID, request: ResidenceCreateRequest): ResidenceSummaryItemDto = dbQuery {
        val selectedCurrency = CurrencyEntity.find { Currencies.code eq request.currency.convert() }.firstOrNull()
            ?: throw HttpError(HttpStatusCode.BadRequest, "Devise non reconnue.")

        if (Residence.find { Residences.name eq request.name }.count() > 0) {
            throw HttpError(HttpStatusCode.Conflict, "Une résidence avec ce nom existe déjà.")
        }

        val now = LocalDateTime.now(Clock.systemUTC())
        val r = Residence.new {
            name = request.name
            address = request.address
            photoUrl = request.photoUrl
            currency = selectedCurrency
            kWhPrice = request.kWhPrice
            createdAt = now
            updatedAt = now
        }
        r.flush()

        ResidenceMembers.insert {
            it[ResidenceMembers.userId] = userId
            it[ResidenceMembers.residenceId] = r.id.value
            it[ResidenceMembers.role] = Role.OWNER
            it[ResidenceMembers.status] = InvitationStatus.ACCEPTED
            it[ResidenceMembers.createdAt] = now
            it[ResidenceMembers.updatedAt] = now
        }

        ResidenceSummaryItemDto(
            id = r.id.value.toString(),
            name = r.name,
            address = r.address,
            photoUrl = r.photoUrl,
            totalUnits = 0,
            currencyCode = r.currency.code.convert(),
            currencySymbol = r.currency.symbol.convert()
        )
    }

    suspend fun updateResidence(userId: UUID, residenceId: UUID, request: ResidenceCreateRequest): ResidenceSummaryItemDto = dbQuery {
        val dbResidence = Residence.findById(residenceId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Résidence introuvable.")

        if (!isResidenceAdmin(userId, residenceId)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit: Seuls les propriétaires et administrateurs peuvent modifier cette résidence.")
        }

        if (request.name.isBlank() || request.address.isBlank()) {
            throw HttpError(HttpStatusCode.BadRequest, "Veuillez remplir tous les champs obligatoires.")
        }
        if (request.kWhPrice < 0.0) {
            throw HttpError(HttpStatusCode.BadRequest, "Le prix du kWh doit être supérieur ou égal à 0.")
        }

        val selectedCurrency = CurrencyEntity.find { Currencies.code eq request.currency.convert() }.firstOrNull()
            ?: throw HttpError(HttpStatusCode.BadRequest, "Devise non reconnue.")

        dbResidence.name = request.name
        dbResidence.address = request.address
        if (request.photoUrl != null) {
            dbResidence.photoUrl = request.photoUrl
        }
        dbResidence.currency = selectedCurrency
        dbResidence.kWhPrice = request.kWhPrice
        dbResidence.updatedAt = LocalDateTime.now(Clock.systemUTC())
        dbResidence.flush()

        val totalUnits = ResidenceUnits.select(ResidenceUnits.id)
            .where { ResidenceUnits.residenceId eq residenceId }
            .count()
            .toInt()

        ResidenceSummaryItemDto(
            id = dbResidence.id.value.toString(),
            name = dbResidence.name,
            address = dbResidence.address,
            photoUrl = dbResidence.photoUrl,
            totalUnits = totalUnits,
            currencyCode = dbResidence.currency.code.convert(),
            currencySymbol = dbResidence.currency.symbol.convert(),
            kWhPrice = dbResidence.kWhPrice
        )
    }

    suspend fun updateResidenceCurrency(userId: UUID, residenceId: UUID, currencyCode: com.resid.manager.dto.CurrencyCodeDto) = dbQuery {
        val dbResidence = Residence.findById(residenceId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Résidence introuvable.")

        if (!isResidenceAdmin(userId, residenceId)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit: Seuls les propriétaires et administrateurs peuvent modifier cette résidence.")
        }

        val selectedCurrency = CurrencyEntity.find { Currencies.code eq currencyCode.convert() }.firstOrNull()
            ?: throw HttpError(HttpStatusCode.BadRequest, "Devise non reconnue.")

        dbResidence.currency = selectedCurrency
        dbResidence.updatedAt = LocalDateTime.now(Clock.systemUTC())
        dbResidence.flush()
    }

    suspend fun updateResidencePhoto(userId: UUID, residenceId: UUID, photoUrl: String): ResidenceSummaryItemDto = dbQuery {
        val dbResidence = Residence.findById(residenceId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Résidence introuvable.")

        if (!isResidenceAdmin(userId, residenceId)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit: Seuls les propriétaires et administrateurs peuvent modifier cette résidence.")
        }

        dbResidence.photoUrl = photoUrl
        dbResidence.updatedAt = LocalDateTime.now(Clock.systemUTC())
        dbResidence.flush()

        val totalUnits = ResidenceUnits.select(ResidenceUnits.id)
            .where { ResidenceUnits.residenceId eq residenceId }
            .count()
            .toInt()

        ResidenceSummaryItemDto(
            id = dbResidence.id.value.toString(),
            name = dbResidence.name,
            address = dbResidence.address,
            photoUrl = dbResidence.photoUrl,
            totalUnits = totalUnits,
            currencyCode = dbResidence.currency.code.convert(),
            currencySymbol = dbResidence.currency.symbol.convert(),
            kWhPrice = dbResidence.kWhPrice
        )
    }

    suspend fun getResidencePhotos(userId: UUID, residenceId: UUID): List<com.resid.manager.dto.ResidencePhotoDto> = dbQuery {
        if (!checkResidenceMember(userId, residenceId)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit.")
        }
        val photos = com.resid.manager.data.ResidencePhoto.find {
            com.resid.manager.data.ResidencePhotos.residenceId eq residenceId
        }.sortedBy { it.sortOrder }

        if (photos.isEmpty()) {
            val dbResidence = Residence.findById(residenceId)
            if (dbResidence?.photoUrl != null && dbResidence.photoUrl!!.isNotBlank()) {
                listOf(com.resid.manager.dto.ResidencePhotoDto(url = dbResidence.photoUrl!!, description = "Photo principale"))
            } else {
                emptyList()
            }
        } else {
            photos.map { com.resid.manager.dto.ResidencePhotoDto(url = it.url, description = it.description) }
        }
    }

    suspend fun updateResidencePhotos(
        userId: UUID,
        residenceId: UUID,
        newPhotos: List<com.resid.manager.dto.ResidencePhotoDto>
    ): List<com.resid.manager.dto.ResidencePhotoDto> {
        val (photosToDeleteUrls, newPhotosList) = dbQuery {
            val dbResidence = Residence.findById(residenceId)
                ?: throw HttpError(HttpStatusCode.NotFound, "Résidence introuvable.")

            if (!checkResidenceAdmin(userId, residenceId)) {
                throw HttpError(HttpStatusCode.Forbidden, "Accès interdit: Seuls les propriétaires et administrateurs peuvent modifier cette résidence.")
            }

            // Récupérer les photos existantes avec Exposed DSL direct
            val existingPhotos = com.resid.manager.data.ResidencePhotos.select(
                com.resid.manager.data.ResidencePhotos.id,
                com.resid.manager.data.ResidencePhotos.url
            ).where {
                com.resid.manager.data.ResidencePhotos.residenceId eq residenceId
            }.map {
                it[com.resid.manager.data.ResidencePhotos.id].value to it[com.resid.manager.data.ResidencePhotos.url]
            }

            val newUrls = newPhotos.map { it.url }.toSet()
            val photosToDelete = existingPhotos.filter { it.second !in newUrls }
            val deleteUrls = photosToDelete.map { it.second }

            // Supprimer les photos retirées
            if (photosToDelete.isNotEmpty()) {
                val deleteIds = photosToDelete.map { it.first }
                com.resid.manager.data.ResidencePhotos.deleteWhere {
                    com.resid.manager.data.ResidencePhotos.id inList deleteIds
                }
            }

            // Mettre à jour ou insérer chaque photo via Exposed DSL explicite
            val now = LocalDateTime.now(Clock.systemUTC())
            newPhotos.forEachIndexed { index, photoDto ->
                val existing = existingPhotos.find { it.second == photoDto.url }
                if (existing != null) {
                    com.resid.manager.data.ResidencePhotos.update({ com.resid.manager.data.ResidencePhotos.id eq existing.first }) {
                        it[description] = photoDto.description
                        it[sortOrder] = index
                        it[updatedAt] = now
                    }
                } else {
                    com.resid.manager.data.ResidencePhotos.insert {
                        it[id] = UUID.randomUUID()
                        it[com.resid.manager.data.ResidencePhotos.residenceId] = residenceId
                        it[url] = photoDto.url
                        it[description] = photoDto.description
                        it[sortOrder] = index
                        it[createdAt] = now
                        it[updatedAt] = now
                    }
                }
            }

            dbResidence.photoUrl = newPhotos.firstOrNull()?.url
            dbResidence.updatedAt = now
            dbResidence.flush()

            Pair(deleteUrls, newPhotos)
        }

        // Nettoyage Cloudflare R2 hors de la transaction DB
        val r2Service = com.resid.manager.storage.R2StorageService()
        photosToDeleteUrls.forEach { url ->
            try {
                r2Service.deleteFileByUrl(url)
            } catch (e: Exception) {
                println("Avertissement suppression R2 pour $url: ${e.message}")
            }
        }

        return newPhotosList
    }

    suspend fun deleteResidence(userId: UUID, residenceId: UUID) = dbQuery {
        Residence.findById(residenceId)
            ?: throw HttpError(HttpStatusCode.NotFound, "Résidence introuvable.")

        if (!isResidenceOwner(userId, residenceId)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit: Seuls les propriétaires de cette résidence (OWNER) peuvent la supprimer.")
        }

        Residences.deleteWhere { id eq residenceId }
    }

    suspend fun searchResidences(searchName: String): List<ResidenceSummaryItemDto> = dbQuery {
        val query = if (searchName.isNotBlank()) {
            Residences.select(Residences.id, Residences.name, Residences.address, Residences.photoUrl, Residences.currencyId, Residences.kWhPrice)
                .where { Residences.name.lowerCase() like "%${searchName.lowercase()}%" }
        } else {
            Residences.selectAll()
        }

        val matchedRows = query.toList()
        val residenceIds = matchedRows.map { it[Residences.id].value }

        val unitCountsMap = if (residenceIds.isNotEmpty()) {
            ResidenceUnits
                .select(ResidenceUnits.residenceId, ResidenceUnits.id.count())
                .where { ResidenceUnits.residenceId inList residenceIds }
                .groupBy(ResidenceUnits.residenceId)
                .associate { it[ResidenceUnits.residenceId].value to it[ResidenceUnits.id.count()].toInt() }
        } else {
            emptyMap()
        }

        matchedRows.map { row ->
            val resId = row[Residences.id].value
            val currency = CurrencyEntity[row[Residences.currencyId]]
            ResidenceSummaryItemDto(
                id = resId.toString(),
                name = row[Residences.name],
                address = row[Residences.address],
                photoUrl = row[Residences.photoUrl],
                totalUnits = unitCountsMap[resId] ?: 0,
                currencyCode = currency.code.convert(),
                currencySymbol = currency.symbol.convert(),
                kWhPrice = row[Residences.kWhPrice]
            )
        }
    }

    suspend fun exportElectricityPdf(residenceId: UUID, statementIdsParam: String?): Pair<ByteArray, String> = dbQuery {
        val dbResidence = Residence.findById(residenceId)
            ?: throw HttpError(HttpStatusCode.BadRequest, "Résidence introuvable.")

        val statementsToPrint = if (!statementIdsParam.isNullOrBlank()) {
            val uuids = statementIdsParam.split(",").mapNotNull {
                try { UUID.fromString(it.trim()) } catch (_: Exception) { null }
            }
            ElectricityStatement.find { ElectricityStatements.id inList uuids }.toList()
        } else {
            (ElectricityStatements innerJoin ResidenceUnits)
                .select(ElectricityStatements.columns)
                .where { ResidenceUnits.residenceId eq residenceId }
                .orderBy(ElectricityStatements.statementDate to SortOrder.DESC)
                .limit(4)
                .let { ElectricityStatement.wrapRows(it).toList() }
        }.map {
            val log = it.residenceUnit
            val activeLease = Lease.find {
                (Leases.residenceUnitId eq log.id) and (Leases.status eq LeaseStatus.SIGNED_ACTIVE)
            }.firstOrNull() ?: Lease.find {
                Leases.residenceUnitId eq log.id
            }.firstOrNull()

            val tenantName = activeLease?.tenant?.let { tenant ->
                "${tenant.firstName} ${tenant.lastName}".trim()
            }

            val dto = ElectricityStatementDto(
                id = it.id.value.toString(),
                unitId = it.residenceUnit.id.value.toString(),
                previousIndex = it.oldIndex,
                newIndex = it.newIndex,
                kWhPriceApplied = it.kWhPriceApplied,
                amountDue = it.amountDue,
                statementDate = it.statementDate.toString(),
                status = it.status.convert(),
                createdAt = it.createdAt.toString(),
                updatedAt = it.updatedAt.toString()
            )
            ElectricityReceiptItem(
                statement = dto,
                logementName = log.name,
                tenantName = tenantName
            )
        }

        val currencyCode = dbResidence.currency.code.name
        val pdfBytes = PdfService.generateEcoPrintPdf(statementsToPrint, dbResidence.name, currencyCode)
        pdfBytes to dbResidence.name
    }

    suspend fun getResidenceMembers(
        userId: UUID,
        residenceId: UUID
    ): List<ResidenceMemberSummaryDto> = dbQuery {
        val isMember = ResidenceMembers
            .select(ResidenceMembers.userId)
            .where {
                (ResidenceMembers.userId eq userId) and
                (ResidenceMembers.residenceId eq residenceId) and
                (ResidenceMembers.status eq InvitationStatus.ACCEPTED)
            }
            .count() > 0

        if (!isMember) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit : vous ne faites pas partie de cette résidence.")
        }

        val nonTenantMembers = (Users innerJoin ResidenceMembers)
            .select(
                Users.id,
                Users.firstName,
                Users.lastName,
                Users.email,
                Users.phone,
                ResidenceMembers.role,
                ResidenceMembers.status
            )
            .where { (ResidenceMembers.residenceId eq residenceId) and (ResidenceMembers.role neq Role.TENANT) }
            .map { row ->
                ResidenceMemberSummaryDto(
                    userId = row[Users.id].value.toString(),
                    firstName = row[Users.firstName],
                    lastName = row[Users.lastName],
                    email = row[Users.email],
                    phone = row[Users.phone],
                    roleDto = row[ResidenceMembers.role].convert(),
                    status = row[ResidenceMembers.status].convert(),
                    tenantId = null,
                    isLinked = true,
                    invitationToken = null
                )
            }

        val residenceTenants = Tenant.find { Tenants.residenceId eq residenceId }.map { t ->
            ResidenceMemberSummaryDto(
                userId = t.user?.id?.value?.toString() ?: t.id.value.toString(),
                firstName = t.firstName,
                lastName = t.lastName,
                email = t.email ?: "",
                phone = t.phone,
                roleDto = RoleDto.TENANT,
                status = if (t.user != null) InvitationStatusDto.ACCEPTED else InvitationStatusDto.INVITED,
                tenantId = t.id.value.toString(),
                isLinked = t.user != null,
                invitationToken = t.invitationToken
            )
        }

        nonTenantMembers + residenceTenants
    }

    suspend fun adminUpdateMemberStatus(
        requesterId: UUID,
        residenceId: UUID,
        targetUserId: UUID,
        request: MemberStatusUpdateRequest
    ) = dbQuery {
        if (!isResidenceAdmin(requesterId, residenceId)) {
            throw HttpError(HttpStatusCode.Forbidden, "Accès interdit: Seuls les propriétaires et administrateurs peuvent accepter/modifier les membres.")
        }

        val targetRole = request.role
        val updated = ResidenceMembers.update({
            (ResidenceMembers.userId eq targetUserId) and
            (ResidenceMembers.residenceId eq residenceId)
        }) {
            it[status] = InvitationStatus.valueOf(request.status)
            if (targetRole != null) {
                it[role] = Role.valueOf(targetRole)
            }
            it[updatedAt] = LocalDateTime.now(Clock.systemUTC())
        }

        if (updated == 0) throw HttpError(HttpStatusCode.NotFound, "Membre introuvable.")
    }
}
