package com.resid.manager.data

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable
import org.jetbrains.exposed.v1.core.java.javaUUID
import org.jetbrains.exposed.v1.dao.java.UUIDEntity
import org.jetbrains.exposed.v1.dao.java.UUIDEntityClass
import org.jetbrains.exposed.v1.javatime.date
import org.jetbrains.exposed.v1.javatime.datetime
import java.util.UUID

// =========================================================================
// SECTION 1: Exposed DSL Table Definitions
// =========================================================================

object Users : UUIDTable("users") {
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val firstName = varchar("first_name", 100)
    val lastName = varchar("last_name", 100)
    val birthDate = date("birth_date").nullable()
    val phone = varchar("phone", 20).nullable()
    val avatarUrl = text("avatar_url").nullable()
    val profession = varchar("profession", 150).nullable()
    val idType = varchar("id_type", 50).nullable()
    val idNumber = varchar("id_number", 100).nullable()
    val idDocumentUrl = text("id_document_url").nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object Currencies : UUIDTable("currencies") {
    val code = enumerationByName("code", 10, CurrencyCode::class)
    val symbol = enumerationByName("symbol", 10, CurrencySymbol::class)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object Residences : UUIDTable("residences") {
    val name = varchar("name", 255).uniqueIndex()
    val address = text("address")
    val photoUrl = text("photo_url").nullable()
    val currencyId = reference("currency_id", Currencies, onDelete = ReferenceOption.RESTRICT)
    val kWhPrice = double("kwh_price")
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object ResidencePhotos : UUIDTable("residence_photos") {
    val residenceId = reference("residence_id", Residences, onDelete = ReferenceOption.CASCADE)
    val url = text("url")
    val description = varchar("description", 255).default("")
    val sortOrder = integer("sort_order").default(0)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object ResidenceMembers : Table("residence_members") {
    val userId = reference("user_id", Users, onDelete = ReferenceOption.CASCADE)
    val residenceId = reference("residence_id", Residences, onDelete = ReferenceOption.CASCADE)
    val role = enumerationByName("role", ENUM_NAME_COLUMN_LENGTH, Role::class)
    val status = enumerationByName("status", ENUM_NAME_COLUMN_LENGTH, InvitationStatus::class)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
    override val primaryKey = PrimaryKey(userId, residenceId)
}

object ResidenceApplications: Table("residence_applications") {
    val userId = reference("user_id", Users, onDelete = ReferenceOption.CASCADE)
    val residenceId = reference("residence_id", Residences, onDelete = ReferenceOption.CASCADE)
    val role = enumerationByName("role", ENUM_NAME_COLUMN_LENGTH, Role::class)
    val status = enumerationByName("status", ENUM_NAME_COLUMN_LENGTH, ApplicationStatus::class)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
    override val primaryKey = PrimaryKey(userId, residenceId)
}

object ResidenceUnits : UUIDTable("residence_units") {
    val residenceId = reference("residence_id", Residences, onDelete = ReferenceOption.CASCADE)
    val name = varchar("name", 100)
    val floor = varchar("floor", 50)
    val type = varchar("type", 20) // Room, Studio, T2, etc.
    val nominalRent = double("nominal_rent")
    val serviceCharges = double("service_charges")
    val initialElectricityIndex = double("initial_electricity_index")
    val status = enumerationByName("status", ENUM_NAME_COLUMN_LENGTH, UnitStatus::class).default(UnitStatus.AVAILABLE)
    val photoUrl = text("photo_url").nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")

    init {
        uniqueIndex("uk_residence_units_residence_name", residenceId, name)
    }
}

object ResidenceUnitPhotos : UUIDTable("residence_unit_photos") {
    val residenceUnitId = reference("residence_unit_id", ResidenceUnits, onDelete = ReferenceOption.CASCADE)
    val url = text("url")
    val description = varchar("description", 255).default("")
    val sortOrder = integer("sort_order").default(0)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object Tenants : UUIDTable("tenants") {
    val residenceId = reference("residence_id", Residences, onDelete = ReferenceOption.CASCADE)
    val userId = reference("user_id", Users, onDelete = ReferenceOption.SET_NULL).nullable()
    val firstName = varchar("first_name", 100)
    val lastName = varchar("last_name", 100)
    val email = varchar("email", 255).nullable()
    val phone = varchar("phone", 50).nullable()
    val birthDate = date("birth_date").nullable()
    val profession = varchar("profession", 150).nullable()
    val idType = varchar("id_type", 50).nullable()
    val idNumber = varchar("id_number", 100).nullable()
    val idDocumentUrl = text("id_document_url").nullable()
    val invitationToken = varchar("invitation_token", 255).uniqueIndex().nullable()
    val invitedAt = datetime("invited_at").nullable()
    val invitationExpiresAt = datetime("invitation_expires_at").nullable()
    val linkedAt = datetime("linked_at").nullable()
    val notes = text("notes").nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")

    init {
        index("idx_tenants_residence_id", false, residenceId)
        index("idx_tenants_user_id", false, userId)
        index("idx_tenants_email", false, email)
    }
}

object Guarantors : UUIDTable("guarantors") {
    val tenantId = reference("tenant_id", Tenants, onDelete = ReferenceOption.CASCADE)
    val lastName = varchar("last_name", 100)
    val firstName = varchar("first_name", 100)
    val phone = varchar("phone", 50)
    val monthlySalary = double("monthly_salary").nullable()
    val relationship = varchar("relationship", 100).nullable()
    val jobTitle = varchar("job_title", 150).nullable()
    val employer = varchar("employer", 150).nullable()
    val payslipUrls = text("payslip_urls").nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object Leases : UUIDTable("leases") {
    val residenceUnitId = reference("residence_unit_id", ResidenceUnits, onDelete = ReferenceOption.RESTRICT)
    val tenantId = reference("tenant_id", Tenants, onDelete = ReferenceOption.RESTRICT).nullable()
    val guarantorId = reference("guarantor_id", Guarantors, onDelete = ReferenceOption.SET_NULL).nullable()
    val durationMonths = integer("duration_months").nullable()
    val paymentFrequencyDto = enumerationByName("payment_frequency", ENUM_NAME_COLUMN_LENGTH, PaymentFrequency::class).nullable()
    val depositAmount = double("deposit_amount").nullable()
    val depositStatusDto = enumerationByName("deposit_status", ENUM_NAME_COLUMN_LENGTH, DepositStatus::class).default(DepositStatus.PENDING).nullable()
    val status = enumerationByName("status", ENUM_NAME_COLUMN_LENGTH, LeaseStatus::class).default(LeaseStatus.DRAFT) // DRAFT, PENDING_PAYMENT, PARTIALLY_PAID, PENDING_SIGNATURE, ACTIVE, TERMINATED
    val startDate = date("start_date").nullable()
    val endDate = date("end_date").nullable()
    val advanceMonths = integer("advance_months").default(1).nullable()
    val advancePaymentAmount = double("advance_payment_amount").default(0.0).nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object ElectricityStatements : UUIDTable("electricity_statements") {
    val residenceUnitId = reference("residence_unit_id", ResidenceUnits, onDelete = ReferenceOption.CASCADE)
    val oldIndex = double("old_index")
    val newIndex = double("new_index")
    val kWhPriceApplied = double("kwh_price_applied")
    val amountDue = double("amount_due")
    val status = enumerationByName("status", ENUM_NAME_COLUMN_LENGTH, ElectricityStatus::class).default(ElectricityStatus.UNPAID)
    val statementDate = date("statement_date")
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object TicketCategories : UUIDTable("ticket_categories") {
    val residenceId = reference("residence_id", Residences, onDelete = ReferenceOption.CASCADE).nullable()
    val key = varchar("key", 50).uniqueIndex()
    val label = varchar("label", 100)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object Tickets : UUIDTable("tickets") {
    val residenceUnitId = reference("residence_unit_id", ResidenceUnits, onDelete = ReferenceOption.CASCADE)
    val creatorId = reference("creator_id", Users, onDelete = ReferenceOption.CASCADE)
    val categoryId = reference("category_id", TicketCategories, onDelete = ReferenceOption.RESTRICT)
    val title = varchar("title", 255)
    val description = text("description")
    val urgency = enumerationByName("urgency", ENUM_NAME_COLUMN_LENGTH, TicketUrgency::class)
    val status = enumerationByName("status", ENUM_NAME_COLUMN_LENGTH, TicketStatus::class).default(TicketStatus.OPEN)
    val interventionCost = double("intervention_cost").default(0.0)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object InspectionReports : UUIDTable("inspection_reports") {
    val leaseId = reference("lease_id", Leases, onDelete = ReferenceOption.CASCADE)
    val inspectorId = reference("inspector_id", Users, onDelete = ReferenceOption.RESTRICT)
    val type = enumerationByName("type", ENUM_NAME_COLUMN_LENGTH, InspectionType::class)
    val inspectionDate = date("inspection_date")
    val generalCondition = enumerationByName("general_condition", ENUM_NAME_COLUMN_LENGTH, ConditionRating::class).default(ConditionRating.GOOD)
    val electricityMeterIndex = double("electricity_meter_index").default(0.0)
    val waterMeterIndex = double("water_meter_index").nullable()
    val gasMeterIndex = double("gas_meter_index").nullable()
    val keysCount = integer("keys_count").default(1)
    val comments = text("comments").nullable()
    val photoUrls = text("photo_urls").nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")

    init {
        uniqueIndex("uk_inspection_reports_lease_type", leaseId, type)
    }
}

object InspectionReportItems : UUIDTable("inspection_report_items") {
    val inspectionReportId = reference("inspection_report_id", InspectionReports, onDelete = ReferenceOption.CASCADE)
    val category = enumerationByName("category", 30, InspectionItemCategory::class)
    val name = varchar("name", 255)
    val condition = enumerationByName("condition", ENUM_NAME_COLUMN_LENGTH, ConditionRating::class).default(ConditionRating.GOOD)
    val quantity = integer("quantity").default(1)
    val observations = text("observations").nullable()
    val photoUrls = text("photo_urls").nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object FinancialTransactions : UUIDTable("financial_transactions") {
    val residenceId = reference("residence_id", Residences, onDelete = ReferenceOption.CASCADE)
    val type = customEnumeration(
        name = "type",
        sql = "VARCHAR($ENUM_NAME_COLUMN_LENGTH)",
        fromDb = { value ->
            val str = (value as? String)?.trim()?.uppercase() ?: TransactionType.INCOME.name
            try { TransactionType.valueOf(str) } catch (_: Exception) { TransactionType.INCOME }
        },
        toDb = { it.name }
    )
    val category = customEnumeration(
        name = "category",
        sql = "VARCHAR($ENUM_NAME_COLUMN_LENGTH)",
        fromDb = { value ->
            val str = (value as? String)?.trim()?.replace(" ", "_")?.uppercase() ?: TransactionCategory.OTHER.name
            try { TransactionCategory.valueOf(str) } catch (_: Exception) { TransactionCategory.OTHER }
        },
        toDb = { it.name }
    )
    val amount = double("amount")
    val description = text("description")
    val relatedEntityType = customEnumeration(
        name = "related_entity_type",
        sql = "VARCHAR($ENUM_NAME_COLUMN_LENGTH)",
        fromDb = { value ->
            val str = (value as? String)?.trim()?.replace(" ", "_")?.uppercase() ?: ""
            try { EntityType.valueOf(str) } catch (_: Exception) { EntityType.BAIL }
        },
        toDb = { it.name }
    ).nullable()
    val relatedEntityId = javaUUID("related_entity_id").nullable()
    val transactionDate = date("transaction_date")
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object Equipments : UUIDTable("equipments") {
    val key = varchar("key", 50).uniqueIndex()
    val label = varchar("label", 100)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

object ResidenceUnitEquipments : Table("residence_unit_equipments") {
    val residenceUnitId = reference("residence_unit_id", ResidenceUnits, onDelete = ReferenceOption.CASCADE)
    val equipmentId = reference("equipment_id", Equipments, onDelete = ReferenceOption.CASCADE)
    override val primaryKey = PrimaryKey(residenceUnitId, equipmentId)
}


// =========================================================================
// SECTION 2: JetBrains Exposed DAO Entity Classes
// =========================================================================

class User(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<User>(Users)

    var email by Users.email
    var passwordHash by Users.passwordHash
    var firstName by Users.firstName
    var lastName by Users.lastName
    var birthDate by Users.birthDate
    var phone by Users.phone
    var avatarUrl by Users.avatarUrl
    var profession by Users.profession
    var idType by Users.idType
    var idNumber by Users.idNumber
    var idDocumentUrl by Users.idDocumentUrl
    var createdAt by Users.createdAt
    var updatedAt by Users.updatedAt
}

class CurrencyEntity(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<CurrencyEntity>(Currencies)

    var code by Currencies.code
    var symbol by Currencies.symbol
    var createdAt by Currencies.createdAt
    var updatedAt by Currencies.updatedAt
}

class Residence(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<Residence>(Residences)

    var name by Residences.name
    var address by Residences.address
    var photoUrl by Residences.photoUrl
    var currency by CurrencyEntity referencedOn Residences.currencyId
    var kWhPrice by Residences.kWhPrice
    var createdAt by Residences.createdAt
    var updatedAt by Residences.updatedAt

    val photos by ResidencePhoto referrersOn ResidencePhotos.residenceId
}

class ResidencePhoto(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<ResidencePhoto>(ResidencePhotos)

    var residence by Residence referencedOn ResidencePhotos.residenceId
    var url by ResidencePhotos.url
    var description by ResidencePhotos.description
    var sortOrder by ResidencePhotos.sortOrder
    var createdAt by ResidencePhotos.createdAt
    var updatedAt by ResidencePhotos.updatedAt
}

class ResidenceUnit(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<ResidenceUnit>(ResidenceUnits)

    var residence by Residence referencedOn ResidenceUnits.residenceId
    var name by ResidenceUnits.name
    var floor by ResidenceUnits.floor
    var type by ResidenceUnits.type
    var nominalRent by ResidenceUnits.nominalRent
    var serviceCharges by ResidenceUnits.serviceCharges
    var initialElectricityIndex by ResidenceUnits.initialElectricityIndex
    var status by ResidenceUnits.status
    var photoUrl by ResidenceUnits.photoUrl
    var createdAt by ResidenceUnits.createdAt
    var updatedAt by ResidenceUnits.updatedAt

    var equipments by Equipment via ResidenceUnitEquipments
    val photos by ResidenceUnitPhoto referrersOn ResidenceUnitPhotos.residenceUnitId
}

class ResidenceUnitPhoto(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<ResidenceUnitPhoto>(ResidenceUnitPhotos)

    var residenceUnit by ResidenceUnit referencedOn ResidenceUnitPhotos.residenceUnitId
    var url by ResidenceUnitPhotos.url
    var description by ResidenceUnitPhotos.description
    var sortOrder by ResidenceUnitPhotos.sortOrder
    var createdAt by ResidenceUnitPhotos.createdAt
    var updatedAt by ResidenceUnitPhotos.updatedAt
}

class Equipment(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<Equipment>(Equipments)

    var key by Equipments.key
    var label by Equipments.label
    var createdAt by Equipments.createdAt
    var updatedAt by Equipments.updatedAt
}

class Tenant(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<Tenant>(Tenants)

    var residence by Residence referencedOn Tenants.residenceId
    var user by User optionalReferencedOn Tenants.userId
    var firstName by Tenants.firstName
    var lastName by Tenants.lastName
    var email by Tenants.email
    var phone by Tenants.phone
    var birthDate by Tenants.birthDate
    var profession by Tenants.profession
    var idType by Tenants.idType
    var idNumber by Tenants.idNumber
    var idDocumentUrl by Tenants.idDocumentUrl
    var invitationToken by Tenants.invitationToken
    var invitedAt by Tenants.invitedAt
    var invitationExpiresAt by Tenants.invitationExpiresAt
    var linkedAt by Tenants.linkedAt
    var notes by Tenants.notes
    var createdAt by Tenants.createdAt
    var updatedAt by Tenants.updatedAt
}

class Guarantor(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<Guarantor>(Guarantors)

    var tenant by Tenant referencedOn Guarantors.tenantId
    var lastName by Guarantors.lastName
    var firstName by Guarantors.firstName
    var phone by Guarantors.phone
    var monthlySalary by Guarantors.monthlySalary
    var relationship by Guarantors.relationship
    var jobTitle by Guarantors.jobTitle
    var employer by Guarantors.employer
    var payslipUrls by Guarantors.payslipUrls
    var createdAt by Guarantors.createdAt
    var updatedAt by Guarantors.updatedAt
}

class Lease(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<Lease>(Leases)

    var residenceUnit by ResidenceUnit referencedOn Leases.residenceUnitId
    var tenant by Tenant optionalReferencedOn Leases.tenantId
    var guarantor by Guarantor optionalReferencedOn Leases.guarantorId
    var durationMonths by Leases.durationMonths
    var paymentFrequency by Leases.paymentFrequencyDto
    var depositAmount by Leases.depositAmount
    var depositStatus by Leases.depositStatusDto
    var status by Leases.status
    var startDate by Leases.startDate
    var endDate by Leases.endDate
    var advanceMonths by Leases.advanceMonths
    var advancePaymentAmount by Leases.advancePaymentAmount
    var createdAt by Leases.createdAt
    var updatedAt by Leases.updatedAt
}

class ElectricityStatement(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<ElectricityStatement>(ElectricityStatements)

    var residenceUnit by ResidenceUnit referencedOn ElectricityStatements.residenceUnitId
    var oldIndex by ElectricityStatements.oldIndex
    var newIndex by ElectricityStatements.newIndex
    var kWhPriceApplied by ElectricityStatements.kWhPriceApplied
    var amountDue by ElectricityStatements.amountDue
    var status by ElectricityStatements.status
    var statementDate by ElectricityStatements.statementDate
    var createdAt by ElectricityStatements.createdAt
    var updatedAt by ElectricityStatements.updatedAt
}

class TicketCategoryEntity(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<TicketCategoryEntity>(TicketCategories)

    var residence by Residence optionalReferencedOn TicketCategories.residenceId
    var key by TicketCategories.key
    var label by TicketCategories.label
    var createdAt by TicketCategories.createdAt
    var updatedAt by TicketCategories.updatedAt
}

class Ticket(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<Ticket>(Tickets)

    var residenceUnit by ResidenceUnit referencedOn Tickets.residenceUnitId
    var creator by User referencedOn Tickets.creatorId
    var category by TicketCategoryEntity referencedOn Tickets.categoryId
    var title by Tickets.title
    var description by Tickets.description
    var urgency by Tickets.urgency
    var status by Tickets.status
    var interventionCost by Tickets.interventionCost
    var createdAt by Tickets.createdAt
    var updatedAt by Tickets.updatedAt
}

class FinancialTransaction(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<FinancialTransaction>(FinancialTransactions)

    var residence by Residence referencedOn FinancialTransactions.residenceId
    var type by FinancialTransactions.type
    var category by FinancialTransactions.category
    var amount by FinancialTransactions.amount
    var description by FinancialTransactions.description
    var relatedEntityType by FinancialTransactions.relatedEntityType
    var relatedEntityId by FinancialTransactions.relatedEntityId
    var transactionDate by FinancialTransactions.transactionDate
    var createdAt by FinancialTransactions.createdAt
    var updatedAt by FinancialTransactions.updatedAt
}

class InspectionReport(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<InspectionReport>(InspectionReports)

    var lease by Lease referencedOn InspectionReports.leaseId
    var inspector by User referencedOn InspectionReports.inspectorId
    var type by InspectionReports.type
    var inspectionDate by InspectionReports.inspectionDate
    var generalCondition by InspectionReports.generalCondition
    var electricityMeterIndex by InspectionReports.electricityMeterIndex
    var waterMeterIndex by InspectionReports.waterMeterIndex
    var gasMeterIndex by InspectionReports.gasMeterIndex
    var keysCount by InspectionReports.keysCount
    var comments by InspectionReports.comments
    var photoUrls by InspectionReports.photoUrls
    var createdAt by InspectionReports.createdAt
    var updatedAt by InspectionReports.updatedAt
    val items by InspectionReportItem referrersOn InspectionReportItems.inspectionReportId
}

class InspectionReportItem(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<InspectionReportItem>(InspectionReportItems)

    var inspectionReport by InspectionReport referencedOn InspectionReportItems.inspectionReportId
    var category by InspectionReportItems.category
    var name by InspectionReportItems.name
    var condition by InspectionReportItems.condition
    var quantity by InspectionReportItems.quantity
    var observations by InspectionReportItems.observations
    var photoUrls by InspectionReportItems.photoUrls
    var createdAt by InspectionReportItems.createdAt
    var updatedAt by InspectionReportItems.updatedAt
}
