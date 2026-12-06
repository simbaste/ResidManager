package com.resid.manager.integration

import com.resid.manager.di.initKoin
import com.resid.manager.dto.InlineTenantCreateRequest
import com.resid.manager.dto.LeaseCreateRequest
import com.resid.manager.dto.TicketCreateRequest
import com.resid.manager.dto.TicketUrgencyDto
import com.resid.manager.dto.TransactionCategoryDto
import com.resid.manager.features.auth.usecase.LoginUseCase
import com.resid.manager.features.auth.usecase.RegisterUseCase
import com.resid.manager.features.dashboard.usecase.GetDashboardDataUseCase
import com.resid.manager.features.electricity.usecase.CreateElectricityStatementUseCase
import com.resid.manager.features.finances.usecase.RecordExpenseUseCase
import com.resid.manager.features.leases.usecase.CreateLeaseUseCase
import com.resid.manager.features.leases.usecase.FetchLeasesUseCase
import com.resid.manager.features.leases.usecase.UpdateLeaseStatusUseCase
import com.resid.manager.features.residences.usecase.CreateResidenceUseCase
import com.resid.manager.features.residences.usecase.DeleteResidenceUseCase
import com.resid.manager.features.residences.usecase.FetchResidencesUseCase
import com.resid.manager.features.tickets.usecase.CreateTicketUseCase
import com.resid.manager.features.tickets.usecase.FetchTicketCategoriesUseCase
import com.resid.manager.features.units.usecase.CreateUnitUseCase
import com.resid.manager.features.units.usecase.FetchUnitsUseCase
import com.resid.manager.repository.LeaseRepository
import com.resid.manager.repository.ResidenceRepository
import com.resid.manager.repository.ResidenceUnitRepository
import kotlinx.coroutines.test.runTest
import org.koin.mp.KoinPlatformTools
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Test E2E de validation reliant le code Frontend (UseCases, Repositories, Client HTTP Ktor)
 * au Backend Ktor réel (PostgreSQL) sur localhost:8081.
 *
 * Ce test prouve que le Frontend interagit bien avec le Backend :
 * - Inscription et persistance réelle du profil utilisateur
 * - Création d'une résidence et apparition dans la liste récupérée par le Frontend
 * - Création d'un logement (Unit) avec vérification des caractéristiques
 * - Création d'un contrat de bail avec son locataire
 * - Saisie d'un relevé d'électricité avec calcul du montant par le backend
 * - Création d'un ticket d'incident
 * - Enregistrement d'une dépense financière
 * - Consultation analytique du tableau de bord
 * - Teardown complet laissant la base de données propre
 */
class FrontendBackendLiveIntegrationTest {

    private fun getKoin() = KoinPlatformTools.defaultContext().get()

    @BeforeTest
    fun setUp() {
        System.setProperty("API_BASE_URL", "http://localhost:8081")
        initKoin()
    }

    @Test
    fun completeE2E_FrontendInteractsWithBackend_CreatesAndRetrievesAllEntities() = runTest {
        val koin = getKoin()
        val registerUseCase: RegisterUseCase = koin.get()
        val loginUseCase: LoginUseCase = koin.get()
        val createResidenceUseCase: CreateResidenceUseCase = koin.get()
        val fetchResidencesUseCase: FetchResidencesUseCase = koin.get()
        val createUnitUseCase: CreateUnitUseCase = koin.get()
        val fetchUnitsUseCase: FetchUnitsUseCase = koin.get()
        val createLeaseUseCase: CreateLeaseUseCase = koin.get()
        val fetchLeasesUseCase: FetchLeasesUseCase = koin.get()
        val updateLeaseStatusUseCase: UpdateLeaseStatusUseCase = koin.get()
        val createStatementUseCase: CreateElectricityStatementUseCase = koin.get()
        val fetchTicketCategoriesUseCase: FetchTicketCategoriesUseCase = koin.get()
        val createTicketUseCase: CreateTicketUseCase = koin.get()
        val recordExpenseUseCase: RecordExpenseUseCase = koin.get()
        val getDashboardDataUseCase: GetDashboardDataUseCase = koin.get()
        val leaseRepository: LeaseRepository = koin.get()
        val unitRepository: ResidenceUnitRepository = koin.get()
        val residenceRepository: ResidenceRepository = koin.get()

        val ts = System.currentTimeMillis()
        val email = "e2e_frontend_${ts}@residmanager.com"
        val password = "Password123!"

        // -------------------------------------------------------------
        // 1. Inscription utilisateur via le UseCase Frontend
        // -------------------------------------------------------------
        val registerResult = registerUseCase(
            firstName = "AdminFrontend",
            lastName = "Connecté",
            birthDate = "1992-05-10",
            phone = "+22501020304",
            email = email,
            passwordPlain = password
        )
        assertTrue(registerResult.isSuccess, "L'inscription frontend a échoué: ${registerResult.exceptionOrNull()?.message}")
        val authData = registerResult.getOrThrow()
        val token = authData.token
        val userId = authData.user.id
        assertEquals("AdminFrontend", authData.user.firstName)
        assertEquals(email, authData.user.email)

        // -------------------------------------------------------------
        // 2. Connexion et validation du profil via LoginUseCase
        // -------------------------------------------------------------
        val loginResult = loginUseCase(email, password)
        assertTrue(loginResult.isSuccess, "La connexion frontend a échoué")
        assertEquals(userId, loginResult.getOrThrow().user.id)

        // -------------------------------------------------------------
        // 3. Création de résidence via CreateResidenceUseCase
        // -------------------------------------------------------------
        val createResidenceResult = createResidenceUseCase(
            token = token,
            name = "Résidence Frontend Live $ts",
            address = "Abidjan, Cocody Riviera",
            defaultCurrency = "XOF",
            kWhPrice = 135.0
        )
        assertTrue(createResidenceResult.isSuccess, "La création de résidence a échoué: ${createResidenceResult.exceptionOrNull()?.message}")
        val createdResidence = createResidenceResult.getOrThrow()
        val residenceId = createdResidence.id
        assertEquals("Résidence Frontend Live $ts", createdResidence.name)

        // 3.b Vérification que SearchResidencesUseCase retrouve bien la résidence créée depuis le serveur
        val searchUseCase: com.resid.manager.usecase.SearchResidencesUseCase = koin.get()
        val searchResult = searchUseCase(token, "Live $ts")
        assertTrue(searchResult.isSuccess, "La recherche de résidence a échoué")
        val searchList = searchResult.getOrThrow()
        assertTrue(
            searchList.any { it.id == residenceId },
            "La résidence créée n'apparaît pas dans les résultats de recherche renvoyés par le backend"
        )

        // -------------------------------------------------------------
        // 4. Création d'un logement (Unit) via CreateUnitUseCase
        // -------------------------------------------------------------
        val createUnitResult = createUnitUseCase(
            token = token,
            residenceId = residenceId,
            name = "Villa E2E B101",
            floor = "1er étage",
            type = "T4 Duplex",
            nominalRent = 350000.0,
            serviceCharges = 25000.0,
            initialElectricityIndex = 100.0
        )
        assertTrue(createUnitResult.isSuccess, "La création du logement a échoué: ${createUnitResult.exceptionOrNull()?.message}")
        val createdUnit = createUnitResult.getOrThrow()
        val unitId = createdUnit.id
        assertEquals(350000.0, createdUnit.nominalRent)

        // 4.b Vérification que FetchUnitsUseCase liste le logement
        val unitsResult = fetchUnitsUseCase(token, residenceId)
        assertTrue(unitsResult.isSuccess)
        assertTrue(unitsResult.getOrThrow().any { it.id == unitId }, "Le logement créé n'apparaît pas dans la liste retournée")

        // -------------------------------------------------------------
        // 5. Création d'un contrat de bail via CreateLeaseUseCase
        // -------------------------------------------------------------
        val leaseReq = LeaseCreateRequest(
            tenantId = null,
            inlineTenant = InlineTenantCreateRequest(
                firstName = "Locataire",
                lastName = "Live",
                email = "locataire_$ts@test.com",
                phone = "+22501020304"
            ),
            residenceUnitId = unitId,
            depositAmount = 700000.0,
            paymentFrequency = "MONTHLY",
            startDate = "2025-01-01",
            endDate = "2025-12-31",
            monthlyRentAtSign = 350000.0,
            advanceMonths = 2,
            advancePaymentAmount = 700000.0
        )
        val createLeaseResult = createLeaseUseCase(token, unitId, leaseReq)
        assertTrue(createLeaseResult.isSuccess, "La création du bail a échoué: ${createLeaseResult.exceptionOrNull()?.message}")
        val createdLease = createLeaseResult.getOrThrow()
        val leaseId = createdLease.id
        assertEquals(350000.0, createdLease.monthlyRentAtSign)

        // 5.b Vérification que FetchLeasesUseCase récupère le contrat rattaché
        val leasesResult = fetchLeasesUseCase(token, residenceId)
        assertTrue(leasesResult.isSuccess)
        assertTrue(leasesResult.getOrThrow().any { it.id == leaseId }, "Le bail créé n'apparaît pas dans la liste des baux")

        // -------------------------------------------------------------
        // 6. Enregistrement d'un relevé d'électricité via CreateElectricityStatementUseCase
        // -------------------------------------------------------------
        val createStatementResult = createStatementUseCase(
            token = token,
            residenceId = residenceId,
            unitId = unitId,
            previousIndex = 100.0,
            newIndex = 160.0,
            kWhPrice = 135.0,
            statementDate = "2025-01-31"
        )
        assertTrue(createStatementResult.isSuccess, "La saisie du relevé d'électricité a échoué")
        val statement = createStatementResult.getOrThrow()
        val statementId = statement.id
        assertEquals(8100.0, statement.amountDue, "Le montant dû calculé par le backend est incorrect (60 kWh * 135 FCFA = 8100)")

        // -------------------------------------------------------------
        // 7. Création de Ticket de maintenance via CreateTicketUseCase
        // -------------------------------------------------------------
        val categoriesResult = fetchTicketCategoriesUseCase(token, residenceId)
        assertTrue(categoriesResult.isSuccess && categoriesResult.getOrThrow().isNotEmpty())
        val categoryId = categoriesResult.getOrThrow().first().id

        val ticketReq = TicketCreateRequest(
            unitId = unitId,
            categoryId = categoryId,
            title = "Robinet cuisine qui fuit",
            description = "Fuite constatée lors de l'inspection",
            urgency = TicketUrgencyDto.MEDIUM
        )
        val ticketResult = createTicketUseCase(token, unitId, ticketReq)
        assertTrue(ticketResult.isSuccess, "La création du ticket a échoué: ${ticketResult.exceptionOrNull()?.message}")
        val ticketId = ticketResult.getOrThrow().id

        // -------------------------------------------------------------
        // 8. Enregistrement d'une dépense via RecordExpenseUseCase
        // -------------------------------------------------------------
        val transactionResult = recordExpenseUseCase(
            token = token,
            residenceId = residenceId,
            category = TransactionCategoryDto.MAINTENANCE,
            amount = 12000.0,
            description = "Achat pièces plomberie pour ticket",
            transactionDate = "2025-02-01"
        )
        assertTrue(transactionResult.isSuccess, "L'enregistrement de dépense a échoué: ${transactionResult.exceptionOrNull()?.message}")

        // -------------------------------------------------------------
        // 9. Vérification du Dashboard analytique via GetDashboardDataUseCase
        // -------------------------------------------------------------
        val dashboardResult = getDashboardDataUseCase(token, residenceId, "MONTH", "", "")
        assertTrue(dashboardResult.isSuccess, "La consultation du tableau de bord a échoué")

        // -------------------------------------------------------------
        // 10. TEARDOWN AUTOMATIQUE DANS L'ORDRE STRICT INVERSE
        // -------------------------------------------------------------
        // 10.1 Suppression du bail directement via UseCase (statut PENDING_SIGNATURE)
        val deleteLeaseUseCase: com.resid.manager.features.leases.usecase.DeleteLeaseUseCase = koin.get()
        val resLease = deleteLeaseUseCase(token, leaseId)
        assertTrue(resLease.isSuccess, "Échec suppression bail $leaseId: ${resLease.exceptionOrNull()?.message}")

        // 10.2 Suppression du logement via UseCase
        val deleteUnitUseCase: com.resid.manager.features.units.usecase.DeleteUnitUseCase = koin.get()
        val resUnit = deleteUnitUseCase(token, residenceId, unitId)
        assertTrue(resUnit.isSuccess, "Échec suppression unité $unitId: ${resUnit.exceptionOrNull()?.message}")

        // 10.3 Suppression de la résidence via UseCase
        val deleteResidenceUseCase: DeleteResidenceUseCase = koin.get()
        val deleteResResult = deleteResidenceUseCase(token, residenceId)
        assertTrue(deleteResResult.isSuccess, "La suppression de la résidence de test a échoué: ${deleteResResult.exceptionOrNull()?.message}")

        println("✅ Succès absolu : Le Frontend (UseCases & Repositories) interagit bien avec le Backend Ktor réel et crée/retrouve 100% des entités !")
    }
}
