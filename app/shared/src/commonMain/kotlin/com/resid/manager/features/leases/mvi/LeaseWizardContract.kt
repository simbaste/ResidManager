package com.resid.manager.features.leases.mvi

import com.resid.manager.dto.AppCurrency
import com.resid.manager.dto.GuarantorDto
import com.resid.manager.dto.LeaseDto
import com.resid.manager.dto.ResidenceUnitDto
import com.resid.manager.features.leases.ui.components.wizard.WizardStep

enum class WizardStepStatus {
    COMPLETED,
    SKIPPED,
    ACTIVE,
    UPCOMING,
    LOCKED
}

enum class InventoryCondition(val label: String, val rank: Int) {
    NEW("Neuf", 1),
    GOOD("Bon état", 2),
    WORN("Usé", 3),
    DEGRADED("Dégradé", 4);

    fun toRatingDto(): com.resid.manager.dto.ConditionRatingDto = when (this) {
        NEW -> com.resid.manager.dto.ConditionRatingDto.NEW
        GOOD -> com.resid.manager.dto.ConditionRatingDto.GOOD
        WORN -> com.resid.manager.dto.ConditionRatingDto.FAIR
        DEGRADED -> com.resid.manager.dto.ConditionRatingDto.POOR
    }

    companion object {
        fun fromRatingDto(dto: com.resid.manager.dto.ConditionRatingDto?): InventoryCondition = when (dto) {
            com.resid.manager.dto.ConditionRatingDto.NEW, com.resid.manager.dto.ConditionRatingDto.EXCELLENT -> NEW
            com.resid.manager.dto.ConditionRatingDto.GOOD -> GOOD
            com.resid.manager.dto.ConditionRatingDto.FAIR -> WORN
            com.resid.manager.dto.ConditionRatingDto.POOR,
            com.resid.manager.dto.ConditionRatingDto.BROKEN,
            com.resid.manager.dto.ConditionRatingDto.MISSING,
            null -> DEGRADED
        }
    }
}

enum class InventoryRoomType(
    val label: String,
    val iconName: String,
    val defaultItems: List<String>
) {
    LIVING_ROOM(
        label = "Salon / Séjour",
        iconName = "weekend",
        defaultItems = listOf("Sols & Plinthes", "Murs & Peintures", "Plafond & Éclairage", "Portes & Fenêtres")
    ),
    KITCHEN(
        label = "Cuisine",
        iconName = "kitchen",
        defaultItems = listOf("Sols & Plinthes", "Murs & Peintures", "Plafond & Éclairage", "Portes & Fenêtres", "Évier & Robinetterie", "Placards & Plan de travail")
    ),
    BEDROOM(
        label = "Chambre",
        iconName = "bed",
        defaultItems = listOf("Sols & Plinthes", "Murs & Peintures", "Plafond & Éclairage", "Portes & Fenêtres")
    ),
    BATHROOM(
        label = "Salle de bain",
        iconName = "bathtub",
        defaultItems = listOf("Sols & Plinthes", "Murs & Peintures", "Plafond & Éclairage", "Portes & Fenêtres", "Lavabo & Miroir", "Douche / Baignoire")
    ),
    WC(
        label = "WC",
        iconName = "wc",
        defaultItems = listOf("Sols & Plinthes", "Murs & Peintures", "Plafond & Éclairage", "Portes & Fenêtres", "Cuvette & Chasse d'eau")
    ),
    BALCONY(
        label = "Balcon / Terrasse",
        iconName = "deck",
        defaultItems = listOf("Sol & Évacuation", "Garde-corps & Murs", "Éclairage extérieur")
    ),
    CORRIDOR(
        label = "Entrée / Couloir",
        iconName = "door_front",
        defaultItems = listOf("Porte d'entrée & Serrure", "Sols & Plinthes", "Murs & Peintures", "Plafond & Éclairage")
    ),
    GARAGE(
        label = "Garage / Cave",
        iconName = "garage",
        defaultItems = listOf("Porte / Rideau", "Sol & Murs", "Éclairage & Prises")
    ),
    CUSTOM(
        label = "Pièce personnalisée",
        iconName = "meeting_room",
        defaultItems = listOf("Sols & Plinthes", "Murs & Peintures", "Plafond & Éclairage", "Portes & Fenêtres")
    )
}

data class InventoryAttachment(
    val id: String = "",
    val name: String,
    val url: String,
    val isPdf: Boolean = false
)

data class UiInventoryItem(
    val id: String,
    val name: String,
    val entryCondition: InventoryCondition? = null,
    val exitCondition: InventoryCondition? = null,
    val entryObservations: String = "",
    val exitObservations: String = "",
    val entryAttachments: List<InventoryAttachment> = emptyList(),
    val exitAttachments: List<InventoryAttachment> = emptyList(),
    val isObservationExpanded: Boolean = false
) {
    val isDegraded: Boolean
        get() = entryCondition != null && exitCondition != null && exitCondition.rank > entryCondition.rank
}

data class UiInventoryRoom(
    val id: String,
    val name: String,
    val roomType: InventoryRoomType,
    val items: List<UiInventoryItem> = emptyList(),
    val isExpanded: Boolean = true
) {
    val evaluatedCountEntry: Int get() = items.count { it.entryCondition != null }
    val evaluatedCountExit: Int get() = items.count { it.exitCondition != null }
    val photosCountEntry: Int get() = items.sumOf { it.entryAttachments.size }
    val photosCountExit: Int get() = items.sumOf { it.exitAttachments.size }
}

enum class InventoryTab(val title: String) {
    ENTRY("État des lieux d'entrée"),
    EXIT("État des lieux de sortie")
}

data class AttachedDocument(
    val url: String,
    val name: String
)

data class LeaseWizardUiState(
    val currentStep: WizardStep? = WizardStep.UNIT,
    val stepStatuses: Map<WizardStep, WizardStepStatus> = WizardStep.entries.associateWith { step ->
        if (step == WizardStep.UNIT) WizardStepStatus.ACTIVE else WizardStepStatus.LOCKED
    },
    val savedSteps: Set<WizardStep> = emptySet(),
    val completionPercentage: Int = 0,

    // Residence context & Units
    val residenceId: String? = null,
    val currencySymbol: String = AppCurrency.DEFAULT.symbol,
    val availableUnits: List<ResidenceUnitDto> = emptyList(),
    val draftLeaseId: String? = null,
    val leaseStatus: com.resid.manager.dto.LeaseStatusDto? = null,

    // Step 1: UNIT
    val draftResidenceUnitId: String = "",
    val selectedUnit: ResidenceUnitDto? = null,

    // Step 2: TENANT
    val isInlineTenant: Boolean = false,
    val draftTenantId: String? = null,
    val draftTenantName: String = "",
    val draftTenantEmail: String = "",
    val draftTenantPhone: String = "",
    val inlineFirstName: String = "",
    val inlineLastName: String = "",
    val inlineEmail: String = "",
    val inlinePhone: String = "",
    val inlineProfession: String = "",
    val inlineIdType: String = "Carte d'identité",
    val inlineIdNumber: String = "",
    val inlineIdDocumentUrl: String? = null,
    val inlineIdDocumentName: String? = null,
    val isUploadingIdDocument: Boolean = false,
    val tenantQuery: String = "",
    val availableTenants: List<com.resid.manager.dto.TenantDto> = emptyList(),
    val filteredTenants: List<com.resid.manager.dto.TenantDto> = emptyList(),
    val isSearchingTenants: Boolean = false,
    val isUpdatingTenant: Boolean = false,
    val updateTenantErrorMessage: String? = null,
    val inlineFirstNameError: String? = null,
    val inlineLastNameError: String? = null,
    val inlineEmailError: String? = null,

    // Step 3: GUARANTOR
    val existingGuarantors: List<GuarantorDto> = emptyList(),
    val selectedGuarantorId: String? = null,
    val isReusingGuarantor: Boolean = false,
    val guarantorLastName: String = "",
    val guarantorFirstName: String = "",
    val guarantorPhone: String = "",
    val guarantorMonthlySalary: String = "",
    val guarantorRelationship: String = "",
    val guarantorJobTitle: String = "",
    val guarantorEmployer: String = "",
    val guarantorPayslips: List<AttachedDocument> = emptyList(),
    val isUploadingGuarantorPayslip: Boolean = false,
    val isGuarantorSkipped: Boolean = false,
    val guarantorLastNameError: String? = null,
    val guarantorFirstNameError: String? = null,
    val guarantorPhoneError: String? = null,

    // Step 4: FINANCIALS
    val draftDepositAmount: String = "0.0",
    val draftPaymentFrequency: String = "MONTHLY",
    val draftAdvanceMonths: String = "1",
    val draftAdvancePaymentAmount: String = "0.0",
    val draftPaymentMethod: String = "CASH",
    val totalMonthlyRentAndCharges: Double = 0.0,

    // Step 5: TIMELINE
    val draftStartDate: String = "",
    val draftEndDate: String = "",
    val computedDurationMonths: Int = -1,

    // Step 6: INVENTORY
    val isInventorySkipped: Boolean = false,
    val isClosureMode: Boolean = false,
    val selectedInventoryTab: InventoryTab = InventoryTab.ENTRY,
    val hasEntryInventory: Boolean = false,
    val entrySignedDate: String? = null,
    val rooms: List<UiInventoryRoom> = emptyList(),
    val isUploadingInventoryAttachment: Boolean = false,
    val entryInspectionReportId: String? = null,
    val exitInspectionReportId: String? = null,

    // Step 7: SIGNATURE
    val canSign: Boolean = false,

    // Global loading & errors
    val isLoading: Boolean = false,
    val isSavingStep: Boolean = false,
    val errorMessage: String? = null
) {
    val degradationCount: Int
        get() = rooms.sumOf { room ->
            room.items.count { it.isDegraded }
        }

    val totalItemsCount: Int
        get() = rooms.sumOf { it.items.size }

    val evaluatedItemsCount: Int
        get() = if (selectedInventoryTab == InventoryTab.ENTRY) {
            rooms.sumOf { it.evaluatedCountEntry }
        } else {
            rooms.sumOf { it.evaluatedCountExit }
        }

    val isInventoryComplete: Boolean
        get() = totalItemsCount > 0 && evaluatedItemsCount == totalItemsCount
}

sealed interface LeaseWizardIntent {
    data class Initialize(
        val initialResidenceUnitId: String? = null,
        val draftLeaseId: String? = null,
        val residenceId: String? = null,
        val currencySymbol: String? = null,
        val isClosureMode: Boolean = false
    ) : LeaseWizardIntent

    data class SetExpandedStep(val step: WizardStep) : LeaseWizardIntent

    // Step 1: Unit Intents
    data class SelectUnit(val unitId: String) : LeaseWizardIntent
    data object SubmitUnitStep : LeaseWizardIntent

    // Step 2: Tenant Intents
    data class SetTenantQuery(val query: String) : LeaseWizardIntent
    data class SelectTenant(val tenant: com.resid.manager.dto.TenantDto) : LeaseWizardIntent
    data class ToggleInlineTenant(val isInline: Boolean) : LeaseWizardIntent
    data class SetInlineFirstName(val value: String) : LeaseWizardIntent
    data class SetInlineLastName(val value: String) : LeaseWizardIntent
    data class SetInlineEmail(val value: String) : LeaseWizardIntent
    data class SetInlinePhone(val value: String) : LeaseWizardIntent
    data class SetInlineProfession(val value: String) : LeaseWizardIntent
    data class SetInlineIdType(val value: String) : LeaseWizardIntent
    data class SetInlineIdNumber(val value: String) : LeaseWizardIntent
    data class UploadInlineIdDocument(val bytes: ByteArray, val fileName: String, val mimeType: String) : LeaseWizardIntent {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false
            other as UploadInlineIdDocument
            return fileName == other.fileName && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
        }

        override fun hashCode(): Int {
            var result = bytes.contentHashCode()
            result = 31 * result + fileName.hashCode()
            result = 31 * result + mimeType.hashCode()
            return result
        }
    }
    data object RemoveInlineIdDocument : LeaseWizardIntent
    data object SubmitTenantStep : LeaseWizardIntent

    // Step 3: Guarantor Intents
    data class SelectExistingGuarantor(val guarantor: GuarantorDto?) : LeaseWizardIntent
    data class ToggleReuseGuarantor(val reuse: Boolean) : LeaseWizardIntent
    data class SetGuarantorLastName(val value: String) : LeaseWizardIntent
    data class SetGuarantorFirstName(val value: String) : LeaseWizardIntent
    data class SetGuarantorPhone(val value: String) : LeaseWizardIntent
    data class SetGuarantorMonthlySalary(val value: String) : LeaseWizardIntent
    data class SetGuarantorRelationship(val value: String) : LeaseWizardIntent
    data class SetGuarantorJobTitle(val value: String) : LeaseWizardIntent
    data class SetGuarantorEmployer(val value: String) : LeaseWizardIntent
    data class UploadGuarantorPayslip(val bytes: ByteArray, val fileName: String, val mimeType: String) : LeaseWizardIntent {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false
            other as UploadGuarantorPayslip
            return fileName == other.fileName && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
        }

        override fun hashCode(): Int {
            var result = bytes.contentHashCode()
            result = 31 * result + fileName.hashCode()
            result = 31 * result + mimeType.hashCode()
            return result
        }
    }
    data class RemoveGuarantorPayslip(val url: String) : LeaseWizardIntent
    data object SkipGuarantorStep : LeaseWizardIntent
    data object SubmitGuarantorStep : LeaseWizardIntent

    // Step 4: Financials Intents
    data class SetDepositAmount(val value: String) : LeaseWizardIntent
    data class SetPaymentFrequency(val value: String) : LeaseWizardIntent
    data class SetAdvanceMonths(val value: String) : LeaseWizardIntent
    data class SetAdvancePaymentAmount(val value: String) : LeaseWizardIntent
    data class SetPaymentMethod(val value: String) : LeaseWizardIntent
    data object SubmitFinancialsStep : LeaseWizardIntent

    // Step 5: Timeline Intents
    data class SetStartDate(val value: String) : LeaseWizardIntent
    data class SetEndDate(val value: String) : LeaseWizardIntent
    data class SetDateRange(val startDate: String, val endDate: String) : LeaseWizardIntent
    data object SubmitTimelineStep : LeaseWizardIntent

    // Step 6: Inventory Intents
    data class SwitchInventoryTab(val tab: InventoryTab) : LeaseWizardIntent
    data class AddRoom(val name: String, val roomType: InventoryRoomType) : LeaseWizardIntent
    data class RemoveRoom(val roomId: String) : LeaseWizardIntent
    data class ToggleRoomExpanded(val roomId: String) : LeaseWizardIntent
    data class AddItemToRoom(val roomId: String, val itemName: String) : LeaseWizardIntent
    data class RemoveItemFromRoom(val roomId: String, val itemId: String) : LeaseWizardIntent
    data class SetItemCondition(val roomId: String, val itemId: String, val condition: InventoryCondition) : LeaseWizardIntent
    data class SetItemObservation(val roomId: String, val itemId: String, val text: String) : LeaseWizardIntent
    data class ToggleItemObservation(val roomId: String, val itemId: String) : LeaseWizardIntent
    data class MarkRoomAllGood(val roomId: String) : LeaseWizardIntent
    data object PrefillExitFromEntry : LeaseWizardIntent
    data class UploadInventoryAttachment(val roomId: String, val itemId: String, val bytes: ByteArray, val fileName: String, val mimeType: String) : LeaseWizardIntent {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false
            other as UploadInventoryAttachment
            return roomId == other.roomId && itemId == other.itemId && fileName == other.fileName && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
        }

        override fun hashCode(): Int {
            var result = roomId.hashCode()
            result = 31 * result + itemId.hashCode()
            result = 31 * result + fileName.hashCode()
            result = 31 * result + mimeType.hashCode()
            result = 31 * result + bytes.contentHashCode()
            return result
        }
    }
    data class RemoveInventoryAttachment(val roomId: String, val itemId: String, val attachmentId: String) : LeaseWizardIntent
    data object SkipInventoryStep : LeaseWizardIntent
    data object SaveInventoryDraft : LeaseWizardIntent
    data object SubmitInventoryStep : LeaseWizardIntent
    data object FinalizeLeaseClosure : LeaseWizardIntent

    // Step 7: Signature Intents
    data object FinalizeSignature : LeaseWizardIntent

    data object DismissError : LeaseWizardIntent

    // Tenant Edit Intents
    data class SubmitUpdateTenant(val tenantId: String, val request: com.resid.manager.dto.TenantUpdateRequest) : LeaseWizardIntent
    data object ClearTenantEditStatus : LeaseWizardIntent
}

sealed interface LeaseWizardEffect {
    data object NavigateBack : LeaseWizardEffect
    data class LeaseFinalizedSuccess(val lease: LeaseDto) : LeaseWizardEffect
    data class ShowToast(val message: String) : LeaseWizardEffect
    data object TenantUpdatedSuccess : LeaseWizardEffect
}
