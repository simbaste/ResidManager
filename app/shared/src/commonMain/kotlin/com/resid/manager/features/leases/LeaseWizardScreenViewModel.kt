package com.resid.manager.features.leases

import androidx.lifecycle.viewModelScope
import com.resid.manager.SessionStorage
import com.resid.manager.base.MviViewModel
import com.resid.manager.dto.GuarantorDto
import com.resid.manager.dto.InlineTenantCreateRequest
import com.resid.manager.dto.InspectionItemCategoryDto
import com.resid.manager.dto.InspectionReportCreateRequest
import com.resid.manager.dto.InspectionReportItemDto
import com.resid.manager.dto.InspectionReportUpdateRequest
import com.resid.manager.dto.InspectionTypeDto
import com.resid.manager.dto.LeaseDraftStepUpdateRequest
import com.resid.manager.dto.LeaseStatusDto
import com.resid.manager.features.leases.mvi.InventoryAttachment
import com.resid.manager.features.leases.mvi.InventoryCondition
import com.resid.manager.features.leases.mvi.InventoryRoomType
import com.resid.manager.features.leases.mvi.InventoryTab
import com.resid.manager.features.leases.mvi.LeaseWizardEffect
import com.resid.manager.features.leases.mvi.LeaseWizardIntent
import com.resid.manager.features.leases.mvi.LeaseWizardUiState
import com.resid.manager.features.leases.mvi.UiInventoryItem
import com.resid.manager.features.leases.mvi.UiInventoryRoom
import com.resid.manager.features.leases.mvi.WizardStepStatus
import com.resid.manager.features.leases.ui.components.wizard.WizardStep
import com.resid.manager.features.leases.usecase.FetchTenantGuarantorsUseCase
import com.resid.manager.features.leases.usecase.FinalizeLeaseUseCase
import com.resid.manager.features.leases.usecase.GetAvailableUnitsUseCase
import com.resid.manager.features.leases.usecase.InitLeaseDraftUseCase
import com.resid.manager.features.leases.usecase.InspectionUseCases
import com.resid.manager.features.leases.usecase.LoadLeaseDraftUseCase
import com.resid.manager.features.leases.usecase.SaveLeaseStepUseCase
import com.resid.manager.features.leases.usecase.UpdateLeaseStatusUseCase
import com.resid.manager.features.units.usecase.FetchUnitsUseCase
import com.resid.manager.usecase.FetchTenantsUseCase
import com.resid.manager.usecase.UpdateTenantUseCase
import kotlinx.coroutines.launch
import kotlin.time.Clock

class LeaseWizardScreenViewModel(
    private val fetchTenantsUseCase: FetchTenantsUseCase,
    private val fetchTenantGuarantorsUseCase: FetchTenantGuarantorsUseCase,
    private val getAvailableUnitsUseCase: GetAvailableUnitsUseCase,
    private val initLeaseDraftUseCase: InitLeaseDraftUseCase,
    private val saveLeaseStepUseCase: SaveLeaseStepUseCase,
    private val finalizeLeaseUseCase: FinalizeLeaseUseCase,
    private val loadLeaseDraftUseCase: LoadLeaseDraftUseCase,
    private val fetchUnitsUseCase: FetchUnitsUseCase? = null,
    private val updateTenantUseCase: UpdateTenantUseCase? = null,
    private val storageRepository: com.resid.manager.repository.StorageRepository? = null,
    private val inspectionUseCases: InspectionUseCases? = null,
    private val updateLeaseStatusUseCase: UpdateLeaseStatusUseCase? = null,
    private val sessionStorage: SessionStorage? = null
) : MviViewModel<LeaseWizardUiState, LeaseWizardIntent, LeaseWizardEffect>(LeaseWizardUiState()) {

    override fun onIntent(intent: LeaseWizardIntent) {
        when (intent) {
            is LeaseWizardIntent.Initialize -> handleInitialize(intent)
            is LeaseWizardIntent.SetExpandedStep -> handleSetExpandedStep(intent.step)

            // Step 1: Unit
            is LeaseWizardIntent.SelectUnit -> handleSelectUnit(intent.unitId)
            is LeaseWizardIntent.SubmitUnitStep -> submitUnitStep()

            // Step 2: Tenant
            is LeaseWizardIntent.SetTenantQuery -> handleTenantQuery(intent.query)
            is LeaseWizardIntent.SelectTenant -> handleSelectTenant(intent)
            is LeaseWizardIntent.ToggleInlineTenant -> updateState {
                it.copy(
                    isInlineTenant = intent.isInline,
                    draftTenantId = if (intent.isInline) null else it.draftTenantId,
                    inlineFirstNameError = null,
                    inlineLastNameError = null,
                    inlineEmailError = null
                )
            }
            is LeaseWizardIntent.SetInlineFirstName -> updateState {
                it.copy(inlineFirstName = intent.value, inlineFirstNameError = null)
            }
            is LeaseWizardIntent.SetInlineLastName -> updateState {
                it.copy(inlineLastName = intent.value, inlineLastNameError = null)
            }
            is LeaseWizardIntent.SetInlineEmail -> updateState {
                it.copy(inlineEmail = intent.value, inlineEmailError = null)
            }
            is LeaseWizardIntent.SetInlinePhone -> updateState { it.copy(inlinePhone = intent.value) }
            is LeaseWizardIntent.SetInlineProfession -> updateState { it.copy(inlineProfession = intent.value) }
            is LeaseWizardIntent.SetInlineIdType -> updateState { it.copy(inlineIdType = intent.value) }
            is LeaseWizardIntent.SetInlineIdNumber -> updateState { it.copy(inlineIdNumber = intent.value) }
            is LeaseWizardIntent.UploadInlineIdDocument -> handleUploadInlineIdDocument(intent)
            is LeaseWizardIntent.RemoveInlineIdDocument -> updateState {
                it.copy(inlineIdDocumentUrl = null, inlineIdDocumentName = null)
            }
            is LeaseWizardIntent.SubmitTenantStep -> submitTenantStep()

            // Step 3: Guarantor
            is LeaseWizardIntent.SelectExistingGuarantor -> handleSelectExistingGuarantor(intent.guarantor)
            is LeaseWizardIntent.ToggleReuseGuarantor -> handleToggleReuseGuarantor(intent.reuse)
            is LeaseWizardIntent.SetGuarantorLastName -> updateState {
                it.copy(guarantorLastName = intent.value, guarantorLastNameError = null)
            }
            is LeaseWizardIntent.SetGuarantorFirstName -> updateState {
                it.copy(guarantorFirstName = intent.value, guarantorFirstNameError = null)
            }
            is LeaseWizardIntent.SetGuarantorPhone -> updateState {
                it.copy(guarantorPhone = intent.value, guarantorPhoneError = null)
            }
            is LeaseWizardIntent.SetGuarantorMonthlySalary -> updateState { it.copy(guarantorMonthlySalary = intent.value) }
            is LeaseWizardIntent.SetGuarantorRelationship -> updateState { it.copy(guarantorRelationship = intent.value) }
            is LeaseWizardIntent.SetGuarantorJobTitle -> updateState { it.copy(guarantorJobTitle = intent.value) }
            is LeaseWizardIntent.SetGuarantorEmployer -> updateState { it.copy(guarantorEmployer = intent.value) }
            is LeaseWizardIntent.UploadGuarantorPayslip -> handleUploadGuarantorPayslip(intent)
            is LeaseWizardIntent.RemoveGuarantorPayslip -> updateState {
                it.copy(guarantorPayslips = it.guarantorPayslips.filterNot { doc -> doc.url == intent.url })
            }
            is LeaseWizardIntent.SkipGuarantorStep -> skipGuarantorStep()
            is LeaseWizardIntent.SubmitGuarantorStep -> submitGuarantorStep()

            // Step 4: Financials
            is LeaseWizardIntent.SetDepositAmount -> updateState { it.copy(draftDepositAmount = intent.value) }
            is LeaseWizardIntent.SetPaymentFrequency -> updateState { it.copy(draftPaymentFrequency = intent.value) }
            is LeaseWizardIntent.SetAdvanceMonths -> updateState { it.copy(draftAdvanceMonths = intent.value) }
            is LeaseWizardIntent.SetAdvancePaymentAmount -> updateState { it.copy(draftAdvancePaymentAmount = intent.value) }
            is LeaseWizardIntent.SetPaymentMethod -> updateState { it.copy(draftPaymentMethod = intent.value) }
            is LeaseWizardIntent.SubmitFinancialsStep -> submitFinancialsStep()

            // Step 5: Timeline
            is LeaseWizardIntent.SetStartDate -> updateTimeline(startDate = intent.value)
            is LeaseWizardIntent.SetEndDate -> updateTimeline(endDate = intent.value)
            is LeaseWizardIntent.SetDateRange -> updateTimeline(startDate = intent.startDate, endDate = intent.endDate)
            is LeaseWizardIntent.SubmitTimelineStep -> submitTimelineStep()

            // Step 6: Inventory
            is LeaseWizardIntent.SwitchInventoryTab -> updateState { it.copy(selectedInventoryTab = intent.tab) }
            is LeaseWizardIntent.AddRoom -> handleAddRoom(intent.name, intent.roomType)
            is LeaseWizardIntent.RemoveRoom -> handleRemoveRoom(intent.roomId)
            is LeaseWizardIntent.ToggleRoomExpanded -> handleToggleRoomExpanded(intent.roomId)
            is LeaseWizardIntent.AddItemToRoom -> handleAddItemToRoom(intent.roomId, intent.itemName)
            is LeaseWizardIntent.RemoveItemFromRoom -> handleRemoveItemFromRoom(intent.roomId, intent.itemId)
            is LeaseWizardIntent.SetItemCondition -> handleSetItemCondition(intent.roomId, intent.itemId, intent.condition)
            is LeaseWizardIntent.SetItemObservation -> handleSetItemObservation(intent.roomId, intent.itemId, intent.text)
            is LeaseWizardIntent.ToggleItemObservation -> handleToggleItemObservation(intent.roomId, intent.itemId)
            is LeaseWizardIntent.MarkRoomAllGood -> handleMarkRoomAllGood(intent.roomId)
            is LeaseWizardIntent.PrefillExitFromEntry -> handlePrefillExitFromEntry()
            is LeaseWizardIntent.UploadInventoryAttachment -> handleUploadInventoryAttachment(intent)
            is LeaseWizardIntent.RemoveInventoryAttachment -> handleRemoveInventoryAttachment(intent.roomId, intent.itemId, intent.attachmentId)
            is LeaseWizardIntent.SkipInventoryStep -> skipInventoryStep()
            is LeaseWizardIntent.SaveInventoryDraft -> handleSaveInventoryDraft()
            is LeaseWizardIntent.SubmitInventoryStep -> handleSubmitInventoryStep()
            is LeaseWizardIntent.FinalizeLeaseClosure -> handleFinalizeLeaseClosure()

            // Step 7: Signature
            is LeaseWizardIntent.FinalizeSignature -> finalizeSignature()

            is LeaseWizardIntent.DismissError -> updateState { it.copy(errorMessage = null) }

            // Tenant Edit
            is LeaseWizardIntent.SubmitUpdateTenant -> handleSubmitUpdateTenant(intent.tenantId, intent.request)
            is LeaseWizardIntent.ClearTenantEditStatus -> updateState {
                it.copy(isUpdatingTenant = false, updateTenantErrorMessage = null)
            }
        }
    }

    private fun handleSetExpandedStep(step: WizardStep) {
        if (uiState.value.currentStep == step) {
            updateState { it.copy(currentStep = null) }
            return
        }
        if (!isStepAccessible(step)) {
            updateState { it.copy(errorMessage = "Veuillez d'abord choisir et valider le logement (Étape 1).") }
            return
        }
        updateState { it.copy(currentStep = step) }
    }

    private fun handleInitialize(intent: LeaseWizardIntent.Initialize) {
        val residenceId = intent.residenceId ?: sessionStorage?.loadLastSelectedResidenceId()
        val initUnitId = intent.initialResidenceUnitId ?: uiState.value.draftResidenceUnitId

        val defaultInitialRooms: List<UiInventoryRoom> = if (intent.isClosureMode) {
            emptyList()
        } else {
            listOf(
                createDefaultRoom("Salon / Séjour", InventoryRoomType.LIVING_ROOM),
                createDefaultRoom("Cuisine", InventoryRoomType.KITCHEN)
            )
        }

        updateState {
            it.copy(
                residenceId = residenceId,
                currencySymbol = intent.currencySymbol ?: it.currencySymbol,
                draftResidenceUnitId = initUnitId,
                draftLeaseId = intent.draftLeaseId ?: it.draftLeaseId,
                isClosureMode = intent.isClosureMode,
                selectedInventoryTab = if (intent.isClosureMode) InventoryTab.EXIT else InventoryTab.ENTRY,
                currentStep = if (intent.isClosureMode) WizardStep.INVENTORY else it.currentStep,
                rooms = if (it.rooms.isEmpty()) defaultInitialRooms else it.rooms
            )
        }

        val session = sessionStorage?.loadSession() ?: return
        if (residenceId != null) {
            viewModelScope.launch {
                updateState { it.copy(isLoading = true, errorMessage = null) }
                fetchTenantsUseCase(session.token, residenceId).onSuccess { tenants ->
                    updateState { s ->
                        s.copy(
                            availableTenants = tenants,
                            filteredTenants = tenants
                        )
                    }
                }
                getAvailableUnitsUseCase(session.token, residenceId)
                    .onSuccess { units ->
                        val initialUnit = units.firstOrNull { u -> u.id == initUnitId }
                        val defaultDeposit = initialUnit?.nominalRent ?: 0.0
                        updateState { s ->
                            val resolvedUnit = initialUnit ?: s.selectedUnit
                            val finalRentAndCharges = if (resolvedUnit != null) resolvedUnit.nominalRent + resolvedUnit.serviceCharges else s.totalMonthlyRentAndCharges
                            s.copy(
                                isLoading = false,
                                availableUnits = units,
                                selectedUnit = resolvedUnit,
                                draftDepositAmount = if (s.draftDepositAmount == "0.0" && defaultDeposit > 0.0) defaultDeposit.toString() else s.draftDepositAmount,
                                totalMonthlyRentAndCharges = finalRentAndCharges
                            )
                        }

                        // If opened with pre-selected unit and no draft exists yet, initialize draft on backend
                        if (intent.draftLeaseId == null && initUnitId.isNotBlank()) {
                            initLeaseDraftUseCase(session.token, initUnitId)
                                .onSuccess { lease ->
                                    if (lease.tenantId != null || lease.startDate != null || lease.status != LeaseStatusDto.DRAFT) {
                                        // An existing ongoing lease was returned by backend, load full draft state
                                        loadExistingDraft(session.token, residenceId, lease.id)
                                    } else {
                                        updateState { s ->
                                            val updated = s.copy(
                                                draftLeaseId = lease.id,
                                                savedSteps = s.savedSteps + WizardStep.UNIT
                                            )
                                            recalculateCompletionAndStatuses(updated, completed = WizardStep.UNIT)
                                        }
                                    }
                                }
                                .onFailure { err ->
                                    updateState { it.copy(errorMessage = err.message) }
                                }
                        }
                    }
                    .onFailure { error ->
                        updateState { it.copy(isLoading = false, errorMessage = error.message) }
                    }
            }
        }

        if (intent.draftLeaseId != null && residenceId != null) {
            loadExistingDraft(session.token, residenceId, intent.draftLeaseId)
        }
    }

    private fun loadExistingDraft(token: String, residenceId: String, draftLeaseId: String) {
        viewModelScope.launch {
            updateState { it.copy(isLoading = true, errorMessage = null) }
            loadLeaseDraftUseCase(token, residenceId, draftLeaseId)
                .onSuccess { lease ->
                    val tenantUser = lease.tenant
                    val tenantFullName = tenantUser?.let { "${it.firstName ?: ""} ${it.lastName ?: ""}".trim() } ?: ""
                    val tenantEmail = tenantUser?.email ?: ""
                    val tenantPhone = tenantUser?.phone ?: ""

                    // Also populate guarantor if present
                    val existingG = lease.guarantor

                    val duration = if (!lease.startDate.isNullOrBlank() && !lease.endDate.isNullOrBlank()) {
                        calculateDurationMonths(lease.startDate, lease.endDate)
                    } else -1

                    updateState { state ->
                        val unit = state.availableUnits.firstOrNull { it.id == lease.residenceUnitId } ?: state.selectedUnit
                        val rentAndCharges = unit?.let { u -> u.nominalRent + u.serviceCharges } ?: state.totalMonthlyRentAndCharges

                        val restoredSavedSteps = buildSet {
                            if (lease.residenceUnitId.isNotBlank()) add(WizardStep.UNIT)
                            if (lease.tenantId != null) add(WizardStep.TENANT)
                            if (lease.guarantor != null) add(WizardStep.GUARANTOR)
                            if (lease.depositAmount != null) add(WizardStep.FINANCIALS)
                            if (!lease.startDate.isNullOrBlank() && !lease.endDate.isNullOrBlank()) add(WizardStep.TIMELINE)
                            if (lease.status == LeaseStatusDto.SIGNED_ACTIVE) add(WizardStep.SIGNATURE)
                        }

                        val updated = state.copy(
                            isLoading = false,
                            draftLeaseId = lease.id,
                            savedSteps = restoredSavedSteps,
                            leaseStatus = lease.status,
                            draftTenantId = lease.tenantId,
                            draftTenantName = tenantFullName,
                            draftTenantEmail = tenantEmail,
                            draftTenantPhone = tenantPhone,
                            tenantQuery = tenantFullName,
                            isInlineTenant = false,
                            draftResidenceUnitId = lease.residenceUnitId,
                            selectedUnit = unit,
                            draftDepositAmount = (lease.depositAmount ?: (unit?.nominalRent ?: 0.0)).toString(),
                            draftPaymentFrequency = lease.paymentFrequencyDto?.name ?: "MONTHLY",
                            draftAdvanceMonths = (lease.advanceMonths ?: 1).toString(),
                            draftStartDate = lease.startDate ?: "",
                            draftEndDate = lease.endDate ?: "",
                            computedDurationMonths = duration,
                            totalMonthlyRentAndCharges = rentAndCharges,
                            // Guarantor state
                            selectedGuarantorId = existingG?.id,
                            isReusingGuarantor = existingG != null,
                            guarantorLastName = existingG?.lastName ?: state.guarantorLastName,
                            guarantorFirstName = existingG?.firstName ?: state.guarantorFirstName,
                            guarantorPhone = existingG?.phone ?: state.guarantorPhone,
                            guarantorMonthlySalary = existingG?.monthlySalary?.toString() ?: state.guarantorMonthlySalary,
                            guarantorRelationship = existingG?.relationship ?: state.guarantorRelationship,
                            guarantorJobTitle = existingG?.jobTitle ?: state.guarantorJobTitle,
                            guarantorEmployer = existingG?.employer ?: state.guarantorEmployer
                        )
                        val withCalculations = recalculateCompletionAndStatuses(updated)
                        // In closure mode, step is always INVENTORY; otherwise smart resume
                        val smartStep = if (state.isClosureMode) WizardStep.INVENTORY else determineInitialStep(withCalculations)
                        withCalculations.copy(
                            currentStep = smartStep,
                            entrySignedDate = lease.updatedAt.substringBefore("T")
                        )
                    }

                    // Load inspection reports for this lease
                    inspectionUseCases?.getInspections(token, lease.id)?.onSuccess { reports ->
                        val entryReport = reports.firstOrNull { it.type == InspectionTypeDto.MOVE_IN }
                        val exitReport = reports.firstOrNull { it.type == InspectionTypeDto.MOVE_OUT }

                        if (entryReport != null) {
                            val parsedRooms = parseInspectionItemsToRooms(entryReport.items, exitReport?.items)
                            updateState { s ->
                                s.copy(
                                    hasEntryInventory = true,
                                    entryInspectionReportId = entryReport.id,
                                    exitInspectionReportId = exitReport?.id,
                                    rooms = if (parsedRooms.isNotEmpty()) parsedRooms else s.rooms
                                )
                            }
                        } else {
                            updateState { s ->
                                s.copy(
                                    hasEntryInventory = false,
                                    exitInspectionReportId = exitReport?.id
                                )
                            }
                        }
                    }

                    // Fallback to fetch unit details if it was not in availableUnits
                    if (lease.residenceUnitId.isNotBlank() && uiState.value.selectedUnit == null) {
                        fetchUnitsUseCase?.invoke(token, residenceId)?.onSuccess { allUnits ->
                            val resolvedUnit = allUnits.firstOrNull { it.id == lease.residenceUnitId }
                            if (resolvedUnit != null) {
                                val rentAndCharges = resolvedUnit.nominalRent + resolvedUnit.serviceCharges
                                updateState { s ->
                                    val deposit = if (s.draftDepositAmount == "0.0") resolvedUnit.nominalRent.toString() else s.draftDepositAmount
                                    s.copy(
                                        selectedUnit = resolvedUnit,
                                        draftDepositAmount = deposit,
                                        totalMonthlyRentAndCharges = rentAndCharges
                                    )
                                }
                            }
                        }
                    }

                    // If tenant exists, also fetch potential guarantors list for selection
                    if (lease.tenantId != null) {
                        fetchTenantGuarantorsUseCase(token, lease.tenantId)
                            .onSuccess { guarantors ->
                                updateState { s ->
                                    val firstG = guarantors.firstOrNull()
                                    val currentGId = s.selectedGuarantorId ?: firstG?.id
                                    val activeG = guarantors.firstOrNull { it.id == currentGId } ?: firstG
                                    s.copy(
                                        existingGuarantors = guarantors,
                                        selectedGuarantorId = currentGId,
                                        isReusingGuarantor = s.isReusingGuarantor || (guarantors.isNotEmpty() && s.guarantorLastName.isBlank()),
                                        guarantorLastName = if (s.guarantorLastName.isBlank()) (activeG?.lastName ?: "") else s.guarantorLastName,
                                        guarantorFirstName = if (s.guarantorFirstName.isBlank()) (activeG?.firstName ?: "") else s.guarantorFirstName,
                                        guarantorPhone = if (s.guarantorPhone.isBlank()) (activeG?.phone ?: "") else s.guarantorPhone,
                                        guarantorMonthlySalary = if (s.guarantorMonthlySalary.isBlank()) (activeG?.monthlySalary?.toString() ?: "") else s.guarantorMonthlySalary,
                                        guarantorRelationship = if (s.guarantorRelationship.isBlank()) (activeG?.relationship ?: "") else s.guarantorRelationship,
                                        guarantorJobTitle = if (s.guarantorJobTitle.isBlank()) (activeG?.jobTitle ?: "") else s.guarantorJobTitle,
                                        guarantorEmployer = if (s.guarantorEmployer.isBlank()) (activeG?.employer ?: "") else s.guarantorEmployer
                                    ).let { recalculated ->
                                        recalculateCompletionAndStatuses(recalculated)
                                    }
                                }
                            }
                    }
                }
                .onFailure { error ->
                    updateState { it.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    private fun determineInitialStep(state: LeaseWizardUiState): WizardStep {
        // If lease is already signed, open SIGNATURE or INVENTORY
        if (state.leaseStatus == LeaseStatusDto.SIGNED_ACTIVE) {
            return WizardStep.INVENTORY
        }
        val isUnitSaved = WizardStep.UNIT in state.savedSteps && state.draftResidenceUnitId.isNotBlank() && state.draftLeaseId != null
        if (!isUnitSaved) return WizardStep.UNIT

        val isTenantSaved = WizardStep.TENANT in state.savedSteps
        if (!isTenantSaved) return WizardStep.TENANT

        val isFinancialsSaved = WizardStep.FINANCIALS in state.savedSteps
        if (!isFinancialsSaved) return WizardStep.FINANCIALS

        val isTimelineSaved = WizardStep.TIMELINE in state.savedSteps
        if (!isTimelineSaved) return WizardStep.TIMELINE

        return WizardStep.SIGNATURE
    }

    fun isStepAccessible(step: WizardStep): Boolean {
        // Step 1 (UNIT) is always accessible
        if (step == WizardStep.UNIT) return true
        // Steps 2 to 7 are strictly locked until UNIT is selected and saved on backend (draftLeaseId != null)
        val state = uiState.value
        return state.draftLeaseId != null && state.draftResidenceUnitId.isNotBlank()
    }

    fun isStepEditable(step: WizardStep, leaseStatus: LeaseStatusDto?): Boolean {
        if (!isStepAccessible(step)) return false

        if (leaseStatus == null || leaseStatus == LeaseStatusDto.DRAFT ||
            leaseStatus == LeaseStatusDto.PENDING_PAYMENT ||
            leaseStatus == LeaseStatusDto.DOWN_PAYMENT_PAID ||
            leaseStatus == LeaseStatusDto.PARTIALLY_PAID ||
            leaseStatus == LeaseStatusDto.PENDING_SIGNATURE) {
            // Unsigned lease: Steps 1 to 6 are editable. Step 7 (SIGNATURE) is dynamic
            return step != WizardStep.SIGNATURE
        }

        if (leaseStatus == LeaseStatusDto.SIGNED_ACTIVE) {
            // Already signed lease: UNIT, TENANT, FINANCIALS, TIMELINE are strictly locked.
            // INVENTORY is editable.
            // GUARANTOR is editable only if no guarantor was previously attached.
            return when (step) {
                WizardStep.UNIT, WizardStep.TENANT, WizardStep.FINANCIALS, WizardStep.TIMELINE, WizardStep.SIGNATURE -> false
                WizardStep.INVENTORY -> true
                WizardStep.GUARANTOR -> uiState.value.existingGuarantors.isEmpty() && uiState.value.selectedGuarantorId == null
            }
        }

        return false
    }

    private fun handleTenantQuery(query: String) {
        val trimmed = query.trim()
        updateState { state ->
            val filtered = if (trimmed.isBlank()) {
                state.availableTenants
            } else {
                state.availableTenants.filter { t ->
                    t.firstName.contains(trimmed, ignoreCase = true) ||
                    t.lastName.contains(trimmed, ignoreCase = true) ||
                    (t.email?.contains(trimmed, ignoreCase = true) == true) ||
                    (t.phone?.contains(trimmed, ignoreCase = true) == true)
                }
            }
            state.copy(
                tenantQuery = query,
                filteredTenants = filtered
            )
        }
    }

    private fun handleSelectTenant(intent: LeaseWizardIntent.SelectTenant) {
        val tenant = intent.tenant
        val fullName = "${tenant.firstName} ${tenant.lastName}".trim()
        updateState {
            it.copy(
                draftTenantId = tenant.id,
                draftTenantName = fullName,
                draftTenantEmail = tenant.email ?: "",
                draftTenantPhone = tenant.phone ?: "",
                tenantQuery = fullName
            )
        }

        val session = sessionStorage?.loadSession() ?: return
        viewModelScope.launch {
            fetchTenantGuarantorsUseCase(session.token, tenant.id)
                .onSuccess { guarantors ->
                    updateState { state ->
                        val firstG = guarantors.firstOrNull()
                        state.copy(
                            existingGuarantors = guarantors,
                            selectedGuarantorId = firstG?.id,
                            isReusingGuarantor = guarantors.isNotEmpty(),
                            guarantorLastName = firstG?.lastName ?: "",
                            guarantorFirstName = firstG?.firstName ?: "",
                            guarantorPhone = firstG?.phone ?: "",
                            guarantorMonthlySalary = firstG?.monthlySalary?.toString() ?: "",
                            guarantorRelationship = firstG?.relationship ?: "",
                            guarantorJobTitle = firstG?.jobTitle ?: "",
                            guarantorEmployer = firstG?.employer ?: ""
                        )
                    }
                }
        }
    }

    private fun handleSubmitUpdateTenant(tenantId: String, request: com.resid.manager.dto.TenantUpdateRequest) {
        val uc = updateTenantUseCase ?: return
        val session = sessionStorage?.loadSession() ?: return
        viewModelScope.launch {
            updateState { it.copy(isUpdatingTenant = true, updateTenantErrorMessage = null) }
            uc(session.token, tenantId, request)
                .onSuccess { updated ->
                    val fullName = "${updated.firstName} ${updated.lastName}".trim()
                    updateState { s ->
                        val updatedAvailable = s.availableTenants.map { if (it.id == updated.id) updated else it }
                        val updatedFiltered = s.filteredTenants.map { if (it.id == updated.id) updated else it }
                        s.copy(
                            isUpdatingTenant = false,
                            updateTenantErrorMessage = null,
                            availableTenants = updatedAvailable,
                            filteredTenants = updatedFiltered,
                            draftTenantName = if (s.draftTenantId == updated.id) fullName else s.draftTenantName,
                            draftTenantEmail = if (s.draftTenantId == updated.id) (updated.email ?: "") else s.draftTenantEmail,
                            draftTenantPhone = if (s.draftTenantId == updated.id) (updated.phone ?: "") else s.draftTenantPhone,
                            tenantQuery = if (s.draftTenantId == updated.id) fullName else s.tenantQuery
                        )
                    }
                    emitEffect(LeaseWizardEffect.TenantUpdatedSuccess)
                }
                .onFailure { error ->
                    updateState {
                        it.copy(
                            isUpdatingTenant = false,
                            updateTenantErrorMessage = error.message ?: "Erreur lors de la mise à jour du locataire."
                        )
                    }
                }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return email.isNotBlank() && emailRegex.matches(email)
    }

    private fun handleUploadInlineIdDocument(intent: LeaseWizardIntent.UploadInlineIdDocument) {
        val storage = storageRepository ?: run {
            updateState { it.copy(errorMessage = "Service de stockage non disponible.") }
            return
        }

        viewModelScope.launch {
            updateState { it.copy(isUploadingIdDocument = true) }
            val detected = com.resid.manager.util.ImageFormatDetector.detect(intent.bytes)
            val effectiveMime = if (intent.mimeType.isNotBlank() && intent.mimeType != "application/octet-stream") {
                intent.mimeType
            } else {
                detected.mimeType
            }
            val effectiveExt = if (intent.fileName.contains(".")) {
                intent.fileName.substringAfterLast(".").lowercase()
            } else {
                detected.extension
            }

            val token = sessionStorage?.loadSession()?.token ?: ""
            val uploadResult = storage.uploadDocumentToR2(
                bytes = intent.bytes,
                mimeType = effectiveMime,
                extension = effectiveExt,
                token = token
            )

            uploadResult.onSuccess { publicUrl ->
                updateState {
                    it.copy(
                        inlineIdDocumentUrl = publicUrl,
                        inlineIdDocumentName = intent.fileName,
                        isUploadingIdDocument = false
                    )
                }
            }.onFailure { error ->
                updateState {
                    it.copy(
                        isUploadingIdDocument = false,
                        errorMessage = error.message ?: "Échec du téléchargement du justificatif d'identité."
                    )
                }
            }
        }
    }

    private fun submitTenantStep() {
        val state = uiState.value
        if (state.isInlineTenant) {
            var hasError = false
            var firstNameErr: String? = null
            var lastNameErr: String? = null
            var emailErr: String? = null

            if (state.inlineFirstName.isBlank()) {
                firstNameErr = "Le prénom est obligatoire."
                hasError = true
            }
            if (state.inlineLastName.isBlank()) {
                lastNameErr = "Le nom est obligatoire."
                hasError = true
            }
            if (state.inlineEmail.isBlank()) {
                emailErr = "L'adresse email est obligatoire."
                hasError = true
            } else if (!isValidEmail(state.inlineEmail.trim())) {
                emailErr = "Format d'adresse email invalide."
                hasError = true
            }

            if (hasError) {
                updateState {
                    it.copy(
                        inlineFirstNameError = firstNameErr,
                        inlineLastNameError = lastNameErr,
                        inlineEmailError = emailErr,
                        errorMessage = "Veuillez corriger les erreurs du formulaire."
                    )
                }
                return
            }

            val inlineReq = InlineTenantCreateRequest(
                firstName = state.inlineFirstName.trim(),
                lastName = state.inlineLastName.trim(),
                email = state.inlineEmail.trim(),
                phone = state.inlinePhone.trim().ifBlank { null },
                profession = state.inlineProfession.trim().ifBlank { null },
                idType = state.inlineIdType.trim().ifBlank { null },
                idNumber = state.inlineIdNumber.trim().ifBlank { null },
                idDocumentUrl = state.inlineIdDocumentUrl
            )
            val payload = LeaseDraftStepUpdateRequest(
                step = "TENANT",
                inlineTenant = inlineReq
            )
            saveStep(payload, nextStep = WizardStep.GUARANTOR, completedStep = WizardStep.TENANT)
        } else {
            if (state.draftTenantId == null) {
                updateState { it.copy(errorMessage = "Veuillez sélectionner un locataire existant.") }
                return
            }
            val payload = LeaseDraftStepUpdateRequest(
                step = "TENANT",
                tenantId = state.draftTenantId
            )
            saveStep(payload, nextStep = WizardStep.GUARANTOR, completedStep = WizardStep.TENANT)
        }
    }

    private fun handleSelectExistingGuarantor(guarantor: GuarantorDto?) {
        if (guarantor != null) {
            updateState {
                it.copy(
                    selectedGuarantorId = guarantor.id,
                    guarantorLastName = guarantor.lastName,
                    guarantorFirstName = guarantor.firstName,
                    guarantorPhone = guarantor.phone,
                    guarantorMonthlySalary = guarantor.monthlySalary?.toString() ?: "",
                    guarantorRelationship = guarantor.relationship ?: "",
                    guarantorJobTitle = guarantor.jobTitle ?: "",
                    guarantorEmployer = guarantor.employer ?: "",
                    guarantorPayslips = guarantor.payslipUrls.map { url ->
                        com.resid.manager.features.leases.mvi.AttachedDocument(
                            url = url,
                            name = url.substringAfterLast("/")
                        )
                    }
                )
            }
        } else {
            updateState { it.copy(selectedGuarantorId = null, guarantorPayslips = emptyList()) }
        }
    }

    private fun handleUploadGuarantorPayslip(intent: LeaseWizardIntent.UploadGuarantorPayslip) {
        val storage = storageRepository ?: run {
            updateState { it.copy(errorMessage = "Service de stockage non disponible.") }
            return
        }

        viewModelScope.launch {
            updateState { it.copy(isUploadingGuarantorPayslip = true) }
            val detected = com.resid.manager.util.ImageFormatDetector.detect(intent.bytes)
            val effectiveMime = if (intent.mimeType.isNotBlank() && intent.mimeType != "application/octet-stream") {
                intent.mimeType
            } else {
                detected.mimeType
            }
            val effectiveExt = if (intent.fileName.contains(".")) {
                intent.fileName.substringAfterLast(".").lowercase()
            } else {
                detected.extension
            }

            val token = sessionStorage?.loadSession()?.token ?: ""
            val uploadResult = storage.uploadDocumentToR2(
                bytes = intent.bytes,
                mimeType = effectiveMime,
                extension = effectiveExt,
                token = token
            )

            uploadResult.onSuccess { publicUrl ->
                val newDoc = com.resid.manager.features.leases.mvi.AttachedDocument(
                    url = publicUrl,
                    name = intent.fileName
                )
                updateState {
                    it.copy(
                        guarantorPayslips = it.guarantorPayslips + newDoc,
                        isUploadingGuarantorPayslip = false
                    )
                }
            }.onFailure { error ->
                updateState {
                    it.copy(
                        isUploadingGuarantorPayslip = false,
                        errorMessage = error.message ?: "Échec du téléchargement de la fiche de paie."
                    )
                }
            }
        }
    }

    private fun handleToggleReuseGuarantor(reuse: Boolean) {
        updateState {
            it.copy(
                isReusingGuarantor = reuse,
                selectedGuarantorId = if (!reuse) null else it.selectedGuarantorId,
                guarantorLastName = if (!reuse) "" else it.guarantorLastName,
                guarantorFirstName = if (!reuse) "" else it.guarantorFirstName,
                guarantorPhone = if (!reuse) "" else it.guarantorPhone,
                guarantorMonthlySalary = if (!reuse) "" else it.guarantorMonthlySalary,
                guarantorRelationship = if (!reuse) "" else it.guarantorRelationship,
                guarantorJobTitle = if (!reuse) "" else it.guarantorJobTitle,
                guarantorEmployer = if (!reuse) "" else it.guarantorEmployer
            )
        }
    }

    private fun skipGuarantorStep() {
        val payload = LeaseDraftStepUpdateRequest(
            step = "GUARANTOR",
            guarantorId = null,
            guarantor = null
        )
        updateState { it.copy(isGuarantorSkipped = true) }
        saveStep(payload, nextStep = WizardStep.FINANCIALS, completedStep = WizardStep.GUARANTOR, markSkipped = true)
    }

    private fun submitGuarantorStep() {
        val state = uiState.value
        if (state.isReusingGuarantor && state.selectedGuarantorId != null) {
            val payload = LeaseDraftStepUpdateRequest(step = "GUARANTOR", guarantorId = state.selectedGuarantorId)
            updateState { it.copy(isGuarantorSkipped = false) }
            saveStep(payload, nextStep = WizardStep.FINANCIALS, completedStep = WizardStep.GUARANTOR)
        } else {
            var hasError = false
            var lNameErr: String? = null
            var fNameErr: String? = null
            var phoneErr: String? = null

            if (state.guarantorLastName.isBlank()) {
                lNameErr = "Le nom du garant est obligatoire."
                hasError = true
            }
            if (state.guarantorFirstName.isBlank()) {
                fNameErr = "Le prénom du garant est obligatoire."
                hasError = true
            }
            if (state.guarantorPhone.isBlank()) {
                phoneErr = "Le téléphone du garant est obligatoire."
                hasError = true
            }

            if (hasError) {
                updateState {
                    it.copy(
                        guarantorLastNameError = lNameErr,
                        guarantorFirstNameError = fNameErr,
                        guarantorPhoneError = phoneErr,
                        errorMessage = "Veuillez renseigner tous les champs obligatoires du garant."
                    )
                }
                return
            }

            val g = GuarantorDto(
                lastName = state.guarantorLastName.trim(),
                firstName = state.guarantorFirstName.trim(),
                phone = state.guarantorPhone.trim(),
                monthlySalary = state.guarantorMonthlySalary.toDoubleOrNull(),
                relationship = state.guarantorRelationship.trim().ifBlank { null },
                jobTitle = state.guarantorJobTitle.trim().ifBlank { null },
                employer = state.guarantorEmployer.trim().ifBlank { null },
                payslipUrls = state.guarantorPayslips.map { it.url }
            )
            val payload = LeaseDraftStepUpdateRequest(step = "GUARANTOR", guarantor = g)
            updateState { it.copy(isGuarantorSkipped = false) }
            saveStep(payload, nextStep = WizardStep.FINANCIALS, completedStep = WizardStep.GUARANTOR)
        }
    }

    private fun handleSelectUnit(unitId: String) {
        val unit = uiState.value.availableUnits.firstOrNull { it.id == unitId }
        val rentAndCharges = (unit?.nominalRent ?: 0.0) + (unit?.serviceCharges ?: 0.0)
        val defaultDeposit = unit?.nominalRent ?: 0.0
        updateState {
            it.copy(
                draftResidenceUnitId = unitId,
                selectedUnit = unit,
                draftDepositAmount = defaultDeposit.toString(),
                totalMonthlyRentAndCharges = rentAndCharges
            )
        }
    }

    private fun submitUnitStep() {
        val state = uiState.value
        if (state.draftResidenceUnitId.isBlank()) {
            updateState { it.copy(errorMessage = "Veuillez sélectionner un logement.") }
            return
        }

        val session = sessionStorage?.loadSession()
        if (session == null) {
            updateState { it.copy(errorMessage = "Session expirée. Veuillez vous reconnecter.") }
            return
        }

        // If draft is not yet initialized on backend, initialize it
        if (state.draftLeaseId == null) {
            viewModelScope.launch {
                updateState { it.copy(isSavingStep = true, errorMessage = null) }
                initLeaseDraftUseCase(session.token, state.draftResidenceUnitId)
                    .onSuccess { lease ->
                        updateState { s ->
                            val updated = s.copy(
                                isSavingStep = false,
                                draftLeaseId = lease.id,
                                savedSteps = s.savedSteps + WizardStep.UNIT,
                                currentStep = WizardStep.TENANT
                            )
                            recalculateCompletionAndStatuses(updated, completed = WizardStep.UNIT)
                        }
                    }
                    .onFailure { error ->
                        updateState { it.copy(isSavingStep = false, errorMessage = error.message) }
                    }
            }
        } else {
            // Update residence unit on existing draft
            val payload = LeaseDraftStepUpdateRequest(
                step = "UNIT",
                residenceUnitId = state.draftResidenceUnitId
            )
            saveStep(payload, nextStep = WizardStep.TENANT, completedStep = WizardStep.UNIT)
        }
    }

    private fun submitFinancialsStep() {
        val state = uiState.value
        val depositVal = state.draftDepositAmount.toDoubleOrNull()
        if (depositVal == null || depositVal < 0.0) {
            updateState { it.copy(errorMessage = "Le montant de la caution doit être supérieur ou égal à 0.") }
            return
        }

        val advanceVal = state.draftAdvancePaymentAmount.toDoubleOrNull()
        if (advanceVal == null || advanceVal < 0.0) {
            updateState { it.copy(errorMessage = "Le montant de l'acompte doit être supérieur ou égal à 0.") }
            return
        }

        val unit = state.selectedUnit
        if (unit != null) {
            val months = if (state.draftPaymentFrequency == "ANNUAL") (state.draftAdvanceMonths.toIntOrNull() ?: 12) else 1
            val firstRent = months * (unit.nominalRent + unit.serviceCharges)
            val totalRequiredToPay = depositVal + firstRent
            if (advanceVal > totalRequiredToPay) {
                updateState { it.copy(errorMessage = "Le montant de l'acompte ($advanceVal) ne peut pas excéder le total requis ($totalRequiredToPay).") }
                return
            }
        }

        val payload = LeaseDraftStepUpdateRequest(
            step = "FINANCIALS",
            depositAmount = depositVal,
            paymentFrequency = state.draftPaymentFrequency,
            advanceMonths = if (state.draftPaymentFrequency == "ANNUAL") (state.draftAdvanceMonths.toIntOrNull() ?: 12) else 1,
            advancePaymentAmount = advanceVal
        )
        saveStep(payload, nextStep = WizardStep.TIMELINE, completedStep = WizardStep.FINANCIALS)
    }

    private fun updateTimeline(startDate: String = uiState.value.draftStartDate, endDate: String = uiState.value.draftEndDate) {
        val duration = calculateDurationMonths(startDate, endDate)
        updateState {
            it.copy(
                draftStartDate = startDate,
                draftEndDate = endDate,
                computedDurationMonths = duration
            )
        }
    }

    private fun submitTimelineStep() {
        val state = uiState.value
        if (state.draftStartDate.isBlank() || state.draftEndDate.isBlank()) {
            updateState { it.copy(errorMessage = "Veuillez sélectionner la date de début et la date de fin du bail.") }
            return
        }

        val duration = calculateDurationMonths(state.draftStartDate, state.draftEndDate)
        if (duration <= 0) {
            updateState { it.copy(errorMessage = "La date de fin doit être postérieure à la date de début.") }
            return
        }

        val payload = LeaseDraftStepUpdateRequest(
            step = "TIMELINE",
            startDate = state.draftStartDate,
            endDate = state.draftEndDate
        )
        saveStep(payload, nextStep = WizardStep.INVENTORY, completedStep = WizardStep.TIMELINE)
    }

    private fun skipInventoryStep() {
        updateState { s ->
            val updated = s.copy(
                isInventorySkipped = true,
                currentStep = WizardStep.SIGNATURE
            )
            recalculateCompletionAndStatuses(updated, completed = WizardStep.INVENTORY, isSkipped = true)
        }
    }

    private fun finalizeSignature() {
        val state = uiState.value
        val leaseId = state.draftLeaseId ?: return
        if (!state.canSign) {
            updateState { it.copy(errorMessage = "Toutes les étapes obligatoires doivent être complétées.") }
            return
        }

        val session = sessionStorage?.loadSession() ?: return
        viewModelScope.launch {
            updateState { it.copy(isSavingStep = true, errorMessage = null) }
            finalizeLeaseUseCase(session.token, leaseId)
                .onSuccess { finalized ->
                    updateState { s ->
                        val updated = s.copy(
                            isSavingStep = false,
                            leaseStatus = finalized.status,
                            savedSteps = s.savedSteps + WizardStep.SIGNATURE
                        )
                        recalculateCompletionAndStatuses(updated, completed = WizardStep.SIGNATURE)
                    }
                    emitEffect(LeaseWizardEffect.LeaseFinalizedSuccess(finalized))
                }
                .onFailure { error ->
                    updateState { it.copy(isSavingStep = false, errorMessage = error.message) }
                }
        }
    }

    private fun saveStep(
        payload: LeaseDraftStepUpdateRequest,
        nextStep: WizardStep,
        completedStep: WizardStep,
        markSkipped: Boolean = false
    ) {
        val session = sessionStorage?.loadSession()
        val draftId = uiState.value.draftLeaseId

        if (session == null) {
            updateState { it.copy(errorMessage = "Session expirée. Veuillez vous reconnecter.") }
            return
        }

        if (draftId == null) {
            updateState { it.copy(errorMessage = "Le contrat de bail brouillon n'a pas encore été initialisé (Logement requis).") }
            return
        }

        viewModelScope.launch {
            updateState { it.copy(isSavingStep = true, errorMessage = null) }
            saveLeaseStepUseCase(session.token, draftId, payload)
                .onSuccess { updatedLease ->
                    val tenantUser = updatedLease.tenant
                    val tenantFullName = tenantUser?.let { "${it.firstName ?: ""} ${it.lastName ?: ""}".trim() }
                    val tenantEmail = tenantUser?.email
                    val tenantPhone = tenantUser?.phone

                    updateState { s ->
                        val updatedSavedSteps = if (markSkipped) s.savedSteps else s.savedSteps + completedStep
                        val updated = s.copy(
                            isSavingStep = false,
                            currentStep = nextStep,
                            savedSteps = updatedSavedSteps,
                            draftTenantId = updatedLease.tenantId ?: s.draftTenantId,
                            draftTenantName = tenantFullName ?: s.draftTenantName,
                            draftTenantEmail = tenantEmail ?: s.draftTenantEmail,
                            draftTenantPhone = tenantPhone ?: s.draftTenantPhone,
                            tenantQuery = tenantFullName ?: s.tenantQuery
                        )
                        recalculateCompletionAndStatuses(updated, completed = completedStep, isSkipped = markSkipped)
                    }
                }
                .onFailure { error ->
                    updateState { it.copy(isSavingStep = false, errorMessage = error.message) }
                }
        }
    }

    private fun recalculateCompletionAndStatuses(
        state: LeaseWizardUiState,
        completed: WizardStep? = null,
        isSkipped: Boolean = false
    ): LeaseWizardUiState {
        val newStatuses = state.stepStatuses.toMutableMap()
        if (completed != null) {
            newStatuses[completed] = if (isSkipped) WizardStepStatus.SKIPPED else WizardStepStatus.COMPLETED
        }

        val isUnitSaved = WizardStep.UNIT in state.savedSteps && state.draftLeaseId != null && state.draftResidenceUnitId.isNotBlank()
        val isTenantSaved = WizardStep.TENANT in state.savedSteps
        val isFinancialsSaved = WizardStep.FINANCIALS in state.savedSteps
        val isTimelineSaved = WizardStep.TIMELINE in state.savedSteps
        
        // If unit is not saved yet, steps 2 to 7 are locked
        WizardStep.entries.forEach { step ->
            if (step != WizardStep.UNIT) {
                if (!isUnitSaved) {
                    newStatuses[step] = WizardStepStatus.LOCKED
                } else if (newStatuses[step] == WizardStepStatus.LOCKED) {
                    newStatuses[step] = WizardStepStatus.UPCOMING
                }
            }
        }

        // UNIT: Marked COMPLETED if saved
        if (isUnitSaved && newStatuses[WizardStep.UNIT] != WizardStepStatus.SKIPPED) {
            newStatuses[WizardStep.UNIT] = WizardStepStatus.COMPLETED
        }

        // TENANT: Marked COMPLETED if saved on backend
        if (isTenantSaved && newStatuses[WizardStep.TENANT] != WizardStepStatus.SKIPPED) {
            newStatuses[WizardStep.TENANT] = WizardStepStatus.COMPLETED
        } else if (!isTenantSaved && newStatuses[WizardStep.TENANT] == WizardStepStatus.COMPLETED) {
            newStatuses[WizardStep.TENANT] = WizardStepStatus.UPCOMING
        }
        
        // GUARANTOR (Optional):
        // If saved on backend, mark COMPLETED.
        // If explicitly skipped or later steps are saved, mark as SKIPPED so it never blocks.
        val isGuarantorSaved = WizardStep.GUARANTOR in state.savedSteps
        val laterStepsSaved = isFinancialsSaved || isTimelineSaved
        if (isGuarantorSaved) {
            if (newStatuses[WizardStep.GUARANTOR] != WizardStepStatus.SKIPPED) {
                newStatuses[WizardStep.GUARANTOR] = WizardStepStatus.COMPLETED
            }
        } else if (state.isGuarantorSkipped || laterStepsSaved) {
            newStatuses[WizardStep.GUARANTOR] = WizardStepStatus.SKIPPED
        } else if (newStatuses[WizardStep.GUARANTOR] == WizardStepStatus.COMPLETED) {
            newStatuses[WizardStep.GUARANTOR] = WizardStepStatus.UPCOMING
        }

        // FINANCIALS: Marked COMPLETED only if saved on backend
        if (isFinancialsSaved && newStatuses[WizardStep.FINANCIALS] != WizardStepStatus.SKIPPED) {
            newStatuses[WizardStep.FINANCIALS] = WizardStepStatus.COMPLETED
        } else if (!isFinancialsSaved && newStatuses[WizardStep.FINANCIALS] == WizardStepStatus.COMPLETED) {
            newStatuses[WizardStep.FINANCIALS] = WizardStepStatus.UPCOMING
        }

        // TIMELINE: Marked COMPLETED only if saved on backend
        if (isTimelineSaved && newStatuses[WizardStep.TIMELINE] != WizardStepStatus.SKIPPED) {
            newStatuses[WizardStep.TIMELINE] = WizardStepStatus.COMPLETED
        } else if (!isTimelineSaved && newStatuses[WizardStep.TIMELINE] == WizardStepStatus.COMPLETED) {
            newStatuses[WizardStep.TIMELINE] = WizardStepStatus.UPCOMING
        }

        // INVENTORY (Optional): If timeline is saved, mark inventory as SKIPPED unless already completed
        if (isTimelineSaved && newStatuses[WizardStep.INVENTORY] != WizardStepStatus.COMPLETED) {
            newStatuses[WizardStep.INVENTORY] = WizardStepStatus.SKIPPED
        }

        // Dynamic Lock on SIGNATURE: Only unlock if all required steps are saved on backend
        val isAlreadySigned = state.leaseStatus == LeaseStatusDto.SIGNED_ACTIVE
        val canSign = !isAlreadySigned && isUnitSaved && isTenantSaved && isFinancialsSaved && isTimelineSaved

        newStatuses[WizardStep.SIGNATURE] = when {
            isAlreadySigned -> WizardStepStatus.COMPLETED
            canSign -> WizardStepStatus.ACTIVE
            else -> WizardStepStatus.LOCKED
        }

        val completedCount = newStatuses.values.count { it == WizardStepStatus.COMPLETED || it == WizardStepStatus.SKIPPED }
        val percentage = ((completedCount.toDouble() / WizardStep.entries.size) * 100).toInt()

        return state.copy(
            stepStatuses = newStatuses,
            completionPercentage = percentage,
            canSign = canSign
        )
    }

    private fun calculateDurationMonths(startDate: String, endDate: String): Int {
        return try {
            val startParts = startDate.split("-")
            val endParts = endDate.split("-")
            val startYear = startParts[0].toInt()
            val startMonth = startParts[1].toInt()
            val endYear = endParts[0].toInt()
            val endMonth = endParts[1].toInt()
            val totalMonths = (endYear - startYear) * 12 + (endMonth - startMonth)
            if (totalMonths > 0) totalMonths else -1
        } catch (_: Exception) {
            -1
        }
    }

    private fun parseInspectionItemsToRooms(
        entryItems: List<InspectionReportItemDto>,
        exitItems: List<InspectionReportItemDto>?
    ): List<UiInventoryRoom> {
        val groupedByRoom = entryItems.groupBy { item ->
            if (item.name.contains("—")) item.name.substringBefore("—").trim() else "Pièce principale"
        }

        return groupedByRoom.entries.mapIndexed { roomIndex, (roomName, itemsInRoom) ->
            val detectedType = when {
                roomName.contains("Salon", ignoreCase = true) -> InventoryRoomType.LIVING_ROOM
                roomName.contains("Cuisine", ignoreCase = true) -> InventoryRoomType.KITCHEN
                roomName.contains("Chambre", ignoreCase = true) -> InventoryRoomType.BEDROOM
                roomName.contains("Bain", ignoreCase = true) -> InventoryRoomType.BATHROOM
                roomName.contains("WC", ignoreCase = true) -> InventoryRoomType.WC
                roomName.contains("Balcon", ignoreCase = true) || roomName.contains("Terrasse", ignoreCase = true) -> InventoryRoomType.BALCONY
                roomName.contains("Entrée", ignoreCase = true) || roomName.contains("Couloir", ignoreCase = true) -> InventoryRoomType.CORRIDOR
                roomName.contains("Garage", ignoreCase = true) || roomName.contains("Cave", ignoreCase = true) -> InventoryRoomType.GARAGE
                else -> InventoryRoomType.CUSTOM
            }

            val uiItems = itemsInRoom.mapIndexed { itemIndex, entryItem ->
                val pureItemName = if (entryItem.name.contains("—")) entryItem.name.substringAfter("—").trim() else entryItem.name
                val exitItem = exitItems?.firstOrNull { it.name == entryItem.name }

                val entryAttachments = entryItem.photoUrls.mapIndexed { idx, url ->
                    InventoryAttachment(
                        id = "entry_att_${roomIndex}_${itemIndex}_$idx",
                        name = "Photo entrée ${idx + 1}",
                        url = url
                    )
                }

                val exitAttachments = exitItem?.photoUrls?.mapIndexed { idx, url ->
                    InventoryAttachment(
                        id = "exit_att_${roomIndex}_${itemIndex}_$idx",
                        name = "Photo sortie ${idx + 1}",
                        url = url
                    )
                } ?: emptyList()

                val entryCond = InventoryCondition.fromRatingDto(entryItem.condition)
                val exitCond = exitItem?.let { InventoryCondition.fromRatingDto(it.condition) }

                UiInventoryItem(
                    id = "item_${roomIndex}_$itemIndex",
                    name = pureItemName,
                    entryCondition = entryCond,
                    exitCondition = exitCond,
                    entryObservations = entryItem.observations ?: "",
                    exitObservations = exitItem?.observations ?: "",
                    entryAttachments = entryAttachments,
                    exitAttachments = exitAttachments,
                    isObservationExpanded = exitCond != null && entryCond.rank < exitCond.rank
                )
            }

            UiInventoryRoom(
                id = "room_$roomIndex",
                name = roomName,
                roomType = detectedType,
                items = uiItems,
                isExpanded = roomIndex == 0
            )
        }
    }

    private fun createDefaultRoom(name: String, roomType: InventoryRoomType): UiInventoryRoom {
        val items = roomType.defaultItems.mapIndexed { index, itemName ->
            UiInventoryItem(
                id = "${roomType.name.lowercase()}_item_$index",
                name = itemName
            )
        }
        return UiInventoryRoom(
            id = "room_${roomType.name.lowercase()}_${kotlin.random.Random.nextInt(1000, 9999)}",
            name = name,
            roomType = roomType,
            items = items,
            isExpanded = true
        )
    }

    private fun handleAddRoom(name: String, roomType: InventoryRoomType) {
        val newRoom = createDefaultRoom(name, roomType)
        updateState { s ->
            s.copy(rooms = s.rooms + newRoom)
        }
    }

    private fun handleRemoveRoom(roomId: String) {
        updateState { s ->
            s.copy(rooms = s.rooms.filterNot { it.id == roomId })
        }
    }

    private fun handleToggleRoomExpanded(roomId: String) {
        updateState { s ->
            val updated = s.rooms.map { r ->
                if (r.id == roomId) r.copy(isExpanded = !r.isExpanded) else r
            }
            s.copy(rooms = updated)
        }
    }

    private fun handleAddItemToRoom(roomId: String, itemName: String) {
        if (itemName.isBlank()) return
        updateState { s ->
            val updated = s.rooms.map { r ->
                if (r.id == roomId) {
                    val newItem = UiInventoryItem(
                        id = "${roomId}_custom_${kotlin.random.Random.nextInt(1000, 9999)}",
                        name = itemName.trim()
                    )
                    r.copy(items = r.items + newItem)
                } else r
            }
            s.copy(rooms = updated)
        }
    }

    private fun handleRemoveItemFromRoom(roomId: String, itemId: String) {
        updateState { s ->
            val updated = s.rooms.map { r ->
                if (r.id == roomId) {
                    r.copy(items = r.items.filterNot { it.id == itemId })
                } else r
            }
            s.copy(rooms = updated)
        }
    }

    private fun handleSetItemCondition(roomId: String, itemId: String, condition: InventoryCondition) {
        updateState { s ->
            val isExit = s.selectedInventoryTab == InventoryTab.EXIT
            val updated = s.rooms.map { r ->
                if (r.id == roomId) {
                    val newItems = r.items.map { item ->
                        if (item.id == itemId) {
                            if (isExit) {
                                val willBeDegraded = item.entryCondition != null && condition.rank > item.entryCondition.rank
                                item.copy(
                                    exitCondition = condition,
                                    isObservationExpanded = item.isObservationExpanded || willBeDegraded || condition == InventoryCondition.DEGRADED
                                )
                            } else {
                                item.copy(
                                    entryCondition = condition,
                                    isObservationExpanded = item.isObservationExpanded || condition == InventoryCondition.DEGRADED
                                )
                            }
                        } else item
                    }
                    r.copy(items = newItems)
                } else r
            }
            s.copy(rooms = updated)
        }
    }

    private fun handleSetItemObservation(roomId: String, itemId: String, text: String) {
        updateState { s ->
            val isExit = s.selectedInventoryTab == InventoryTab.EXIT
            val updated = s.rooms.map { r ->
                if (r.id == roomId) {
                    val newItems = r.items.map { item ->
                        if (item.id == itemId) {
                            if (isExit) item.copy(exitObservations = text) else item.copy(entryObservations = text)
                        } else item
                    }
                    r.copy(items = newItems)
                } else r
            }
            s.copy(rooms = updated)
        }
    }

    private fun handleToggleItemObservation(roomId: String, itemId: String) {
        updateState { s ->
            val updated = s.rooms.map { r ->
                if (r.id == roomId) {
                    val newItems = r.items.map { item ->
                        if (item.id == itemId) {
                            item.copy(isObservationExpanded = !item.isObservationExpanded)
                        } else item
                    }
                    r.copy(items = newItems)
                } else r
            }
            s.copy(rooms = updated)
        }
    }

    private fun handleMarkRoomAllGood(roomId: String) {
        updateState { s ->
            val isExit = s.selectedInventoryTab == InventoryTab.EXIT
            val updated = s.rooms.map { r ->
                if (r.id == roomId) {
                    val newItems = r.items.map { item ->
                        if (isExit) {
                            item.copy(exitCondition = InventoryCondition.GOOD)
                        } else {
                            item.copy(entryCondition = InventoryCondition.GOOD)
                        }
                    }
                    r.copy(items = newItems)
                } else r
            }
            s.copy(rooms = updated)
        }
    }

    private fun handlePrefillExitFromEntry() {
        updateState { s ->
            val updated = s.rooms.map { r ->
                val newItems = r.items.map { item ->
                    item.copy(
                        exitCondition = item.entryCondition ?: InventoryCondition.GOOD,
                        exitObservations = item.entryObservations
                    )
                }
                r.copy(items = newItems)
            }
            s.copy(rooms = updated)
        }
    }

    private fun handleUploadInventoryAttachment(intent: LeaseWizardIntent.UploadInventoryAttachment) {
        val session = sessionStorage?.loadSession() ?: return
        val storage = storageRepository ?: return

        viewModelScope.launch {
            updateState { it.copy(isUploadingInventoryAttachment = true, errorMessage = null) }
            val extension = intent.fileName.substringAfterLast(".", "jpg")
            val uploadResult = storage.uploadDocumentToR2(
                bytes = intent.bytes,
                mimeType = intent.mimeType,
                extension = extension,
                token = session.token
            )
            uploadResult.onSuccess { publicUrl ->
                val attachment = InventoryAttachment(
                    id = "att_${kotlin.random.Random.nextInt(1000, 9999)}",
                    name = intent.fileName,
                    url = publicUrl,
                    isPdf = intent.mimeType.contains("pdf", ignoreCase = true) || extension.equals("pdf", ignoreCase = true)
                )
                updateState { s ->
                    val isExit = s.selectedInventoryTab == InventoryTab.EXIT
                    val updated = s.rooms.map { r ->
                        if (r.id == intent.roomId) {
                            val newItems = r.items.map { item ->
                                if (item.id == intent.itemId) {
                                    if (isExit) {
                                        item.copy(
                                            exitAttachments = item.exitAttachments + attachment,
                                            isObservationExpanded = true
                                        )
                                    } else {
                                        item.copy(
                                            entryAttachments = item.entryAttachments + attachment,
                                            isObservationExpanded = true
                                        )
                                    }
                                } else item
                            }
                            r.copy(items = newItems)
                        } else r
                    }
                    s.copy(isUploadingInventoryAttachment = false, rooms = updated)
                }
            }.onFailure { err ->
                updateState { it.copy(isUploadingInventoryAttachment = false, errorMessage = err.message) }
            }
        }
    }

    private fun handleRemoveInventoryAttachment(roomId: String, itemId: String, attachmentId: String) {
        updateState { s ->
            val isExit = s.selectedInventoryTab == InventoryTab.EXIT
            val updated = s.rooms.map { r ->
                if (r.id == roomId) {
                    val newItems = r.items.map { item ->
                        if (item.id == itemId) {
                            if (isExit) {
                                item.copy(exitAttachments = item.exitAttachments.filterNot { it.id == attachmentId })
                            } else {
                                item.copy(entryAttachments = item.entryAttachments.filterNot { it.id == attachmentId })
                            }
                        } else item
                    }
                    r.copy(items = newItems)
                } else r
            }
            s.copy(rooms = updated)
        }
    }

    private fun handleSaveInventoryDraft() {
        val state = uiState.value
        val leaseId = state.draftLeaseId ?: return
        val session = sessionStorage?.loadSession() ?: return
        val inspections = inspectionUseCases ?: return

        viewModelScope.launch {
            updateState { it.copy(isSavingStep = true, errorMessage = null) }
            val isExit = state.selectedInventoryTab == InventoryTab.EXIT
            val type = if (isExit) InspectionTypeDto.MOVE_OUT else InspectionTypeDto.MOVE_IN
            val reportId = if (isExit) state.exitInspectionReportId else state.entryInspectionReportId

            val reportItems = state.rooms.flatMap { room ->
                val category = when (room.roomType) {
                    InventoryRoomType.LIVING_ROOM -> InspectionItemCategoryDto.ROOM_LIVING_ROOM
                    InventoryRoomType.KITCHEN -> InspectionItemCategoryDto.ROOM_KITCHEN
                    InventoryRoomType.BEDROOM -> InspectionItemCategoryDto.ROOM_BEDROOM
                    InventoryRoomType.BATHROOM -> InspectionItemCategoryDto.ROOM_BATHROOM
                    InventoryRoomType.WC -> InspectionItemCategoryDto.ROOM_BATHROOM
                    InventoryRoomType.BALCONY -> InspectionItemCategoryDto.ROOM_BALCONY
                    InventoryRoomType.CORRIDOR ->InspectionItemCategoryDto.ROOM_CORRIDOR
                    else -> InspectionItemCategoryDto.OTHER
                }
                room.items.map { item ->
                    val cond = if (isExit) item.exitCondition ?: InventoryCondition.GOOD else item.entryCondition ?: InventoryCondition.GOOD
                    val obs = if (isExit) item.exitObservations else item.entryObservations
                    val photos = if (isExit) item.exitAttachments.map { it.url } else item.entryAttachments.map { it.url }
                    InspectionReportItemDto(
                        category = category,
                        name = "${room.name} — ${item.name}",
                        condition = cond.toRatingDto(),
                        observations = obs.ifBlank { null },
                        photoUrls = photos
                    )
                }
            }

            if (reportId != null) {
                val updateReq = InspectionReportUpdateRequest(
                    items = reportItems
                )
                inspections.updateInspection(session.token, reportId, updateReq)
                    .onSuccess {
                        updateState { s -> s.copy(isSavingStep = false) }
                        emitEffect(LeaseWizardEffect.ShowToast("État des lieux enregistré en brouillon."))
                    }
                    .onFailure { err ->
                        updateState { s -> s.copy(isSavingStep = false, errorMessage = err.message) }
                    }
            } else {
                val createReq = InspectionReportCreateRequest(
                    leaseId = leaseId,
                    type = type,
                    inspectionDate = Clock.System.now().toString().substringBefore("T"),
                    electricityMeterIndex = 0.0,
                    items = reportItems
                )
                inspections.createInspection(session.token, createReq)
                    .onSuccess { created ->
                        updateState { s ->
                            if (isExit) s.copy(isSavingStep = false, exitInspectionReportId = created.id)
                            else s.copy(isSavingStep = false, entryInspectionReportId = created.id)
                        }
                        emitEffect(LeaseWizardEffect.ShowToast("État des lieux enregistré en brouillon."))
                    }
                    .onFailure { err ->
                        updateState { s -> s.copy(isSavingStep = false, errorMessage = err.message) }
                    }
            }
        }
    }

    private fun handleSubmitInventoryStep() {
        val state = uiState.value
        val leaseId = state.draftLeaseId ?: return
        val session = sessionStorage?.loadSession() ?: return
        val inspections = inspectionUseCases

        viewModelScope.launch {
            updateState { it.copy(isSavingStep = true, errorMessage = null) }
            val reportItems = state.rooms.flatMap { room ->
                val category = when (room.roomType) {
                    InventoryRoomType.LIVING_ROOM -> InspectionItemCategoryDto.ROOM_LIVING_ROOM
                    InventoryRoomType.KITCHEN -> InspectionItemCategoryDto.ROOM_KITCHEN
                    InventoryRoomType.BEDROOM -> InspectionItemCategoryDto.ROOM_BEDROOM
                    InventoryRoomType.BATHROOM -> InspectionItemCategoryDto.ROOM_BATHROOM
                    InventoryRoomType.WC -> InspectionItemCategoryDto.ROOM_BATHROOM
                    InventoryRoomType.BALCONY -> InspectionItemCategoryDto.ROOM_BALCONY
                    InventoryRoomType.CORRIDOR -> InspectionItemCategoryDto.ROOM_CORRIDOR
                    else -> InspectionItemCategoryDto.OTHER
                }
                room.items.map { item ->
                    val cond = item.entryCondition ?: InventoryCondition.GOOD
                    InspectionReportItemDto(
                        category = category,
                        name = "${room.name} — ${item.name}",
                        condition = cond.toRatingDto(),
                        observations = item.entryObservations.ifBlank { null },
                        photoUrls = item.entryAttachments.map { it.url }
                    )
                }
            }

            if (inspections != null && reportItems.isNotEmpty()) {
                val createReq = InspectionReportCreateRequest(
                    leaseId = leaseId,
                    type = InspectionTypeDto.MOVE_IN,
                    inspectionDate = Clock.System.now().toString().substringBefore("T"),
                    electricityMeterIndex = 0.0,
                    items = reportItems
                )
                inspections.createInspection(session.token, createReq)
            }

            updateState { s ->
                val updated = s.copy(
                    isSavingStep = false,
                    hasEntryInventory = true,
                    currentStep = WizardStep.SIGNATURE,
                    savedSteps = s.savedSteps + WizardStep.INVENTORY
                )
                recalculateCompletionAndStatuses(updated, completed = WizardStep.INVENTORY)
            }
        }
    }

    private fun handleFinalizeLeaseClosure() {
        val state = uiState.value
        val leaseId = state.draftLeaseId ?: return
        val session = sessionStorage?.loadSession() ?: return
        val inspections = inspectionUseCases
        val updateStatus = updateLeaseStatusUseCase

        viewModelScope.launch {
            updateState { it.copy(isSavingStep = true, errorMessage = null) }

            if (inspections != null && state.rooms.isNotEmpty()) {
                val reportItems = state.rooms.flatMap { room ->
                    val category = when (room.roomType) {
                        InventoryRoomType.LIVING_ROOM -> InspectionItemCategoryDto.ROOM_LIVING_ROOM
                        InventoryRoomType.KITCHEN -> InspectionItemCategoryDto.ROOM_KITCHEN
                        InventoryRoomType.BEDROOM -> InspectionItemCategoryDto.ROOM_BEDROOM
                        InventoryRoomType.BATHROOM -> InspectionItemCategoryDto.ROOM_BATHROOM
                        InventoryRoomType.WC -> InspectionItemCategoryDto.ROOM_BATHROOM
                        InventoryRoomType.BALCONY -> InspectionItemCategoryDto.ROOM_BALCONY
                        InventoryRoomType.CORRIDOR -> InspectionItemCategoryDto.ROOM_CORRIDOR
                        else -> InspectionItemCategoryDto.OTHER
                    }
                    room.items.map { item ->
                        val cond = item.exitCondition ?: InventoryCondition.GOOD
                        InspectionReportItemDto(
                            category = category,
                            name = "${room.name} — ${item.name}",
                            condition = cond.toRatingDto(),
                            observations = item.exitObservations.ifBlank { null },
                            photoUrls = item.exitAttachments.map { it.url }
                        )
                    }
                }
                val createReq = InspectionReportCreateRequest(
                    leaseId = leaseId,
                    type = InspectionTypeDto.MOVE_OUT,
                    inspectionDate = Clock.System.now().toString().substringBefore("T"),
                    electricityMeterIndex = 0.0,
                    items = reportItems
                )
                inspections.createInspection(session.token, createReq)
            }

            if (updateStatus != null) {
                updateStatus(session.token, leaseId, LeaseStatusDto.TERMINATED)
                    .onSuccess { finalized ->
                        updateState { s ->
                            s.copy(
                                isSavingStep = false,
                                leaseStatus = LeaseStatusDto.TERMINATED
                            )
                        }
                        emitEffect(LeaseWizardEffect.LeaseFinalizedSuccess(finalized))
                    }
                    .onFailure { err ->
                        updateState { s -> s.copy(isSavingStep = false, errorMessage = err.message) }
                    }
            } else {
                updateState { s -> s.copy(isSavingStep = false) }
                emitEffect(LeaseWizardEffect.NavigateBack)
            }
        }
    }
}
