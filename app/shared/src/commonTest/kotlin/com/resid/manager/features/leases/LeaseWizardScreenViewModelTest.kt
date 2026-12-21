package com.resid.manager.features.leases

import com.resid.manager.SessionData
import com.resid.manager.SessionStorage
import com.resid.manager.dto.GuarantorDto
import com.resid.manager.dto.LeaseCreateRequest
import com.resid.manager.dto.LeaseDraftStepUpdateRequest
import com.resid.manager.dto.LeaseDto
import com.resid.manager.dto.LeaseStatusDto
import com.resid.manager.dto.ResidencePhotoDto
import com.resid.manager.dto.ResidenceUnitCreateRequest
import com.resid.manager.dto.ResidenceUnitDto
import com.resid.manager.dto.TenantClaimResponse
import com.resid.manager.dto.TenantCodeResponse
import com.resid.manager.dto.TenantCreateRequest
import com.resid.manager.dto.TenantDto
import com.resid.manager.dto.TenantUpdateRequest
import com.resid.manager.dto.UnitStatusDto
import com.resid.manager.features.leases.mvi.LeaseWizardIntent
import com.resid.manager.features.leases.mvi.WizardStepStatus
import com.resid.manager.features.leases.ui.components.wizard.WizardStep
import com.resid.manager.features.leases.usecase.FetchTenantGuarantorsUseCase
import com.resid.manager.features.leases.usecase.FinalizeLeaseUseCase
import com.resid.manager.features.leases.usecase.GetAvailableUnitsUseCase
import com.resid.manager.features.leases.usecase.InitLeaseDraftUseCase
import com.resid.manager.features.leases.usecase.LoadLeaseDraftUseCase
import com.resid.manager.features.leases.usecase.SaveLeaseStepUseCase
import com.resid.manager.repository.LeaseRepository
import com.resid.manager.repository.ResidenceUnitRepository
import com.resid.manager.repository.StorageRepository
import com.resid.manager.repository.TenantRepository
import com.resid.manager.usecase.FetchTenantsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LeaseWizardScreenViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val fakeUnit = ResidenceUnitDto(
        id = "unit-1",
        name = "Appartement 1",
        floor = "1",
        type = "T2",
        nominalRent = 250000.0,
        serviceCharges = 25000.0,
        initialElectricityIndex = 0.0,
        status = UnitStatusDto.AVAILABLE,
        residenceId = "res-1"
    )

    private val fakeLease = LeaseDto(
        id = "lease-1",
        residenceUnitId = "unit-1",
        tenantId = null,
        startDate = null,
        endDate = null,
        depositAmount = null,
        monthlyRentAtSign = 250000.0,
        status = LeaseStatusDto.DRAFT,
        createdAt = "2025-01-01T00:00:00",
        updatedAt = "2025-01-01T00:00:00"
    )

    private class FakeSessionStorage : SessionStorage {
        var selectedResidenceId: String? = "res-1"

        override fun saveSession(
            token: String,
            refreshToken: String?,
            fName: String,
            lName: String,
            avatarUrl: String?,
            email: String?,
            userId: String?,
            phone: String?
        ) {}

        override fun loadSession(): SessionData = SessionData(
            token = "fake-token",
            refreshToken = null,
            firstName = "Admin",
            lastName = "User",
            email = "admin@test.com",
            userId = "admin-1"
        )

        override fun updateTokens(token: String, refreshToken: String?) {}
        override fun updateAvatarUrl(avatarUrl: String?) {}
        override fun clearSession() {}
        override fun saveLastSelectedResidenceId(residenceId: String) { selectedResidenceId = residenceId }
        override fun loadLastSelectedResidenceId(): String? = selectedResidenceId
        override fun saveResidenceConsulted(residenceId: String, timestamp: Long) {}
        override fun loadResidenceConsultedTimestamps(): Map<String, Long> = emptyMap()
    }

    private class FakeUnitRepository(private val units: List<ResidenceUnitDto>) : ResidenceUnitRepository {
        override suspend fun fetchResidenceUnits(token: String, residenceId: String): Result<List<ResidenceUnitDto>> = Result.success(units)
        override suspend fun createResidenceUnit(token: String, residenceId: String, request: ResidenceUnitCreateRequest): Result<ResidenceUnitDto> = TODO()
        override suspend fun deleteResidenceUnit(token: String, residenceId: String, residenceUnitId: String): Result<Unit> = TODO()
        override suspend fun updateResidenceUnit(token: String, residenceId: String, residenceUnitId: String, request: ResidenceUnitCreateRequest): Result<ResidenceUnitDto> = TODO()
        override suspend fun fetchUnitPhotos(token: String, residenceId: String, unitId: String): Result<List<ResidencePhotoDto>> = TODO()
        override suspend fun updateUnitPhotos(token: String, residenceId: String, unitId: String, photos: List<ResidencePhotoDto>): Result<List<ResidencePhotoDto>> = TODO()
    }

    private class FakeStorageRepository : StorageRepository {
        var lastUploadedBytes: ByteArray? = null
        var lastMimeType: String? = null
        var returnUrl: String = "https://media.residmanager.com/users/documents/test-doc.pdf"

        override suspend fun uploadAvatarToR2(bytes: ByteArray, mimeType: String, extension: String): Result<String> = Result.success(returnUrl)
        override suspend fun uploadResidencePhotoToR2(residenceId: String, bytes: ByteArray, mimeType: String, extension: String, token: String): Result<String> = Result.success(returnUrl)
        override suspend fun uploadUnitPhotoToR2(residenceId: String, unitId: String, bytes: ByteArray, mimeType: String, extension: String, token: String): Result<String> = Result.success(returnUrl)
        override suspend fun uploadDocumentToR2(bytes: ByteArray, mimeType: String, extension: String, token: String): Result<String> {
            lastUploadedBytes = bytes
            lastMimeType = mimeType
            return Result.success(returnUrl)
        }
    }

    private class FakeTenantRepository : TenantRepository {
        override suspend fun fetchTenants(token: String, residenceId: String): Result<List<TenantDto>> = Result.success(emptyList())
        override suspend fun fetchTenantById(token: String, tenantId: String): Result<TenantDto> = TODO()
        override suspend fun createTenant(token: String, residenceId: String, request: TenantCreateRequest): Result<TenantDto> = TODO()
        override suspend fun updateTenant(token: String, tenantId: String, request: TenantUpdateRequest): Result<TenantDto> = TODO()
        override suspend fun deleteTenant(token: String, tenantId: String): Result<Unit> = TODO()
        override suspend fun generateCode(token: String, tenantId: String): Result<TenantCodeResponse> = TODO()
        override suspend fun claimTenant(token: String, code: String): Result<TenantClaimResponse> = TODO()
        override suspend fun fetchGuarantorsByTenant(token: String, tenantId: String): Result<List<GuarantorDto>> = Result.success(emptyList())
    }

    private class FakeLeaseRepository(
        var lease: LeaseDto
    ) : LeaseRepository {
        override suspend fun fetchLeases(token: String, residenceId: String): Result<List<LeaseDto>> = Result.success(listOf(lease))
        override suspend fun createLease(token: String, residenceUnitId: String, request: LeaseCreateRequest): Result<LeaseDto> = TODO()
        override suspend fun recordLeasePayment(token: String, leaseId: String, amount: Double, category: String): Result<LeaseDto> = TODO()
        override suspend fun updateLeaseStatus(token: String, leaseId: String, status: LeaseStatusDto): Result<LeaseDto> = TODO()
        override suspend fun fetchGuarantorsByTenant(token: String, tenantId: String): Result<List<GuarantorDto>> = Result.success(emptyList())
        override suspend fun initDraft(token: String, residenceUnitId: String): Result<LeaseDto> {
            lease = lease.copy(residenceUnitId = residenceUnitId)
            return Result.success(lease)
        }
        override suspend fun updateDraftStep(token: String, leaseId: String, request: LeaseDraftStepUpdateRequest): Result<LeaseDto> {
            var updated = lease
            if (request.residenceUnitId != null) updated = updated.copy(residenceUnitId = request.residenceUnitId)
            if (request.tenantId != null) updated = updated.copy(tenantId = request.tenantId)
            if (request.depositAmount != null) updated = updated.copy(depositAmount = request.depositAmount)
            if (request.startDate != null) updated = updated.copy(startDate = request.startDate)
            if (request.endDate != null) updated = updated.copy(endDate = request.endDate)
            lease = updated
            return Result.success(updated)
        }
        override suspend fun finalizeDraft(token: String, leaseId: String): Result<LeaseDto> {
            lease = lease.copy(status = LeaseStatusDto.SIGNED_ACTIVE)
            return Result.success(lease)
        }
        override suspend fun fetchLeaseById(token: String, residenceId: String, leaseId: String): Result<LeaseDto> = Result.success(lease)
        override suspend fun deleteLease(token: String, leaseId: String): Result<Unit> = TODO()
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testOnlySelectedUnitDoesNotMarkFinancialsAsCompleted() = runTest {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val sessionStorage = FakeSessionStorage()
        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            sessionStorage = sessionStorage
        )

        viewModel.onIntent(
            LeaseWizardIntent.Initialize(
                initialResidenceUnitId = "unit-1",
                residenceId = "res-1"
            )
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value

        // UNIT step should be COMPLETED
        assertEquals(WizardStepStatus.COMPLETED, state.stepStatuses[WizardStep.UNIT])
        assertTrue(WizardStep.UNIT in state.savedSteps)

        // FINANCIALS step must NOT be COMPLETED
        assertEquals(WizardStepStatus.UPCOMING, state.stepStatuses[WizardStep.FINANCIALS])
        assertFalse(WizardStep.FINANCIALS in state.savedSteps)

        // TENANT step must NOT be COMPLETED
        assertEquals(WizardStepStatus.UPCOMING, state.stepStatuses[WizardStep.TENANT])
        assertFalse(WizardStep.TENANT in state.savedSteps)

        // User cannot sign yet
        assertFalse(state.canSign)
    }

    @Test
    fun testSubmittingFinancialsMarksItCompleted() = runTest {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val sessionStorage = FakeSessionStorage()
        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            sessionStorage = sessionStorage
        )

        viewModel.onIntent(
            LeaseWizardIntent.Initialize(
                initialResidenceUnitId = "unit-1",
                residenceId = "res-1"
            )
        )
        advanceUntilIdle()

        // Submit Tenant
        viewModel.onIntent(
            LeaseWizardIntent.SelectTenant(
                TenantDto(
                    id = "tenant-1",
                    residenceId = "res-1",
                    firstName = "John",
                    lastName = "Doe",
                    email = "tenant@test.com",
                    createdAt = "2025-01-01T00:00:00",
                    updatedAt = "2025-01-01T00:00:00"
                )
            )
        )
        viewModel.onIntent(LeaseWizardIntent.SubmitTenantStep)
        advanceUntilIdle()

        assertTrue(WizardStep.TENANT in viewModel.uiState.value.savedSteps)
        assertEquals(WizardStepStatus.COMPLETED, viewModel.uiState.value.stepStatuses[WizardStep.TENANT])
        assertFalse(WizardStep.FINANCIALS in viewModel.uiState.value.savedSteps)
        assertEquals(WizardStepStatus.UPCOMING, viewModel.uiState.value.stepStatuses[WizardStep.FINANCIALS])

        // Submit Financials
        viewModel.onIntent(LeaseWizardIntent.SetDepositAmount("500000.0"))
        viewModel.onIntent(LeaseWizardIntent.SubmitFinancialsStep)
        advanceUntilIdle()

        assertTrue(WizardStep.FINANCIALS in viewModel.uiState.value.savedSteps)
        assertEquals(WizardStepStatus.COMPLETED, viewModel.uiState.value.stepStatuses[WizardStep.FINANCIALS])
    }

    @Test
    fun testFinancialsCannotBeSubmittedIfAdvancePaymentExceedsTotal() = runTest {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val sessionStorage = FakeSessionStorage()
        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            sessionStorage = sessionStorage
        )

        viewModel.onIntent(
            LeaseWizardIntent.Initialize(
                initialResidenceUnitId = "unit-1",
                residenceId = "res-1"
            )
        )
        advanceUntilIdle()

        // Set excessive advance payment amount
        viewModel.onIntent(LeaseWizardIntent.SetDepositAmount("100000.0"))
        viewModel.onIntent(LeaseWizardIntent.SetAdvancePaymentAmount("9999999.0"))
        viewModel.onIntent(LeaseWizardIntent.SubmitFinancialsStep)
        advanceUntilIdle()

        assertFalse(WizardStep.FINANCIALS in viewModel.uiState.value.savedSteps)
        assertEquals(
            true,
            viewModel.uiState.value.errorMessage?.contains("ne peut pas excéder le total requis")
        )
    }

    @Test
    fun testClickingOpenStepCollapsesIt() = runTest {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val sessionStorage = FakeSessionStorage()
        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            sessionStorage = sessionStorage
        )

        viewModel.onIntent(
            LeaseWizardIntent.Initialize(
                initialResidenceUnitId = "unit-1",
                residenceId = "res-1"
            )
        )
        advanceUntilIdle()

        // Initially, UNIT is open
        assertEquals(WizardStep.UNIT, viewModel.uiState.value.currentStep)

        // Clicking UNIT collapses it so no steps are open
        viewModel.onIntent(LeaseWizardIntent.SetExpandedStep(WizardStep.UNIT))
        assertEquals(null, viewModel.uiState.value.currentStep)

        // Clicking UNIT again re-opens it
        viewModel.onIntent(LeaseWizardIntent.SetExpandedStep(WizardStep.UNIT))
        assertEquals(WizardStep.UNIT, viewModel.uiState.value.currentStep)
    }

    @Test
    fun testInlineTenantAdditionalInfoFieldsUpdateState() = runTest {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val sessionStorage = FakeSessionStorage()
        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            sessionStorage = sessionStorage
        )

        viewModel.onIntent(LeaseWizardIntent.ToggleInlineTenant(true))
        viewModel.onIntent(LeaseWizardIntent.SetInlineProfession("Ingénieur Logiciel"))
        viewModel.onIntent(LeaseWizardIntent.SetInlineIdType("Passeport"))
        viewModel.onIntent(LeaseWizardIntent.SetInlineIdNumber("A12345678"))

        val state = viewModel.uiState.value
        assertEquals("Ingénieur Logiciel", state.inlineProfession)
        assertEquals("Passeport", state.inlineIdType)
        assertEquals("A12345678", state.inlineIdNumber)
    }

    @Test
    fun testInlineTenantIdDocumentUploadAndRemoval() = runTest {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val sessionStorage = FakeSessionStorage()
        val fakeStorage = FakeStorageRepository()
        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            storageRepository = fakeStorage,
            sessionStorage = sessionStorage
        )

        val docBytes = "%PDF-1.4 test document content".encodeToByteArray()
        viewModel.onIntent(
            LeaseWizardIntent.UploadInlineIdDocument(
                bytes = docBytes,
                fileName = "passeport.pdf",
                mimeType = "application/pdf"
            )
        )
        testScheduler.advanceUntilIdle()

        val stateAfterUpload = viewModel.uiState.value
        assertEquals("https://media.residmanager.com/users/documents/test-doc.pdf", stateAfterUpload.inlineIdDocumentUrl)
        assertEquals("passeport.pdf", stateAfterUpload.inlineIdDocumentName)
        assertEquals(false, stateAfterUpload.isUploadingIdDocument)

        // Test removal
        viewModel.onIntent(LeaseWizardIntent.RemoveInlineIdDocument)
        val stateAfterRemoval = viewModel.uiState.value
        assertEquals(null, stateAfterRemoval.inlineIdDocumentUrl)
        assertEquals(null, stateAfterRemoval.inlineIdDocumentName)
    }

    @Test
    fun testGuarantorMultiplePayslipsUploadAndRemoval() = runTest {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val sessionStorage = FakeSessionStorage()
        val fakeStorage = FakeStorageRepository()
        fakeStorage.returnUrl = "https://media.residmanager.com/users/documents/payslip-1.pdf"

        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            storageRepository = fakeStorage,
            sessionStorage = sessionStorage
        )

        // Upload first payslip
        val pdf1 = "%PDF-1.4 Payslip Jan".encodeToByteArray()
        viewModel.onIntent(
            LeaseWizardIntent.UploadGuarantorPayslip(
                bytes = pdf1,
                fileName = "bulletin_janvier.pdf",
                mimeType = "application/pdf"
            )
        )
        testScheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.guarantorPayslips.size)
        assertEquals("bulletin_janvier.pdf", viewModel.uiState.value.guarantorPayslips[0].name)
        assertEquals("https://media.residmanager.com/users/documents/payslip-1.pdf", viewModel.uiState.value.guarantorPayslips[0].url)

        // Upload second payslip
        fakeStorage.returnUrl = "https://media.residmanager.com/users/documents/payslip-2.pdf"
        val pdf2 = "%PDF-1.4 Payslip Feb".encodeToByteArray()
        viewModel.onIntent(
            LeaseWizardIntent.UploadGuarantorPayslip(
                bytes = pdf2,
                fileName = "bulletin_fevrier.pdf",
                mimeType = "application/pdf"
            )
        )
        testScheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.guarantorPayslips.size)
        assertEquals("bulletin_fevrier.pdf", viewModel.uiState.value.guarantorPayslips[1].name)
        assertEquals("https://media.residmanager.com/users/documents/payslip-2.pdf", viewModel.uiState.value.guarantorPayslips[1].url)

        // Remove first payslip
        viewModel.onIntent(LeaseWizardIntent.RemoveGuarantorPayslip("https://media.residmanager.com/users/documents/payslip-1.pdf"))
        val stateAfterRemoval = viewModel.uiState.value
        assertEquals(1, stateAfterRemoval.guarantorPayslips.size)
        assertEquals("bulletin_fevrier.pdf", stateAfterRemoval.guarantorPayslips[0].name)
        assertEquals("https://media.residmanager.com/users/documents/payslip-2.pdf", stateAfterRemoval.guarantorPayslips[0].url)
    }

    @Test
    fun testInventoryCreationModePrePopulatesDefaultRooms() = runTest(testDispatcher) {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            sessionStorage = FakeSessionStorage()
        )

        viewModel.onIntent(LeaseWizardIntent.Initialize(isClosureMode = false))
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isClosureMode)
        assertEquals(com.resid.manager.features.leases.mvi.InventoryTab.ENTRY, state.selectedInventoryTab)
        assertEquals(2, state.rooms.size)
        assertEquals("Salon / Séjour", state.rooms[0].name)
        assertEquals("Cuisine", state.rooms[1].name)
    }

    @Test
    fun testInventoryPrefillExitFromEntryAndDegradationCount() = runTest(testDispatcher) {
        val fakeRepo = FakeLeaseRepository(fakeLease)
        val viewModel = LeaseWizardScreenViewModel(
            fetchTenantsUseCase = FetchTenantsUseCase(FakeTenantRepository()),
            fetchTenantGuarantorsUseCase = FetchTenantGuarantorsUseCase(fakeRepo),
            getAvailableUnitsUseCase = GetAvailableUnitsUseCase(FakeUnitRepository(listOf(fakeUnit))),
            initLeaseDraftUseCase = InitLeaseDraftUseCase(fakeRepo),
            saveLeaseStepUseCase = SaveLeaseStepUseCase(fakeRepo),
            finalizeLeaseUseCase = FinalizeLeaseUseCase(fakeRepo),
            loadLeaseDraftUseCase = LoadLeaseDraftUseCase(fakeRepo),
            sessionStorage = FakeSessionStorage()
        )

        viewModel.onIntent(LeaseWizardIntent.Initialize(isClosureMode = true))
        testScheduler.advanceUntilIdle()

        // Add a room
        viewModel.onIntent(
            LeaseWizardIntent.AddRoom("Salon / Séjour", com.resid.manager.features.leases.mvi.InventoryRoomType.LIVING_ROOM)
        )
        val roomId = viewModel.uiState.value.rooms[0].id
        val itemId = viewModel.uiState.value.rooms[0].items[0].id

        // Set entry condition to GOOD
        viewModel.onIntent(LeaseWizardIntent.SwitchInventoryTab(com.resid.manager.features.leases.mvi.InventoryTab.ENTRY))
        viewModel.onIntent(LeaseWizardIntent.SetItemCondition(roomId, itemId, com.resid.manager.features.leases.mvi.InventoryCondition.GOOD))

        // Switch to EXIT tab and prefill
        viewModel.onIntent(LeaseWizardIntent.SwitchInventoryTab(com.resid.manager.features.leases.mvi.InventoryTab.EXIT))
        viewModel.onIntent(LeaseWizardIntent.PrefillExitFromEntry)

        assertEquals(com.resid.manager.features.leases.mvi.InventoryCondition.GOOD, viewModel.uiState.value.rooms[0].items[0].exitCondition)
        assertEquals(0, viewModel.uiState.value.degradationCount)

        // Now set exit condition to DEGRADED
        viewModel.onIntent(LeaseWizardIntent.SetItemCondition(roomId, itemId, com.resid.manager.features.leases.mvi.InventoryCondition.DEGRADED))
        assertEquals(1, viewModel.uiState.value.degradationCount)
    }
}

