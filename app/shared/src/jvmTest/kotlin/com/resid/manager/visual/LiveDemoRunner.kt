package com.resid.manager.visual

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import com.resid.manager.App
import com.resid.manager.SessionStorage
import com.resid.manager.di.sharedAppModule
import com.resid.manager.dto.InlineTenantCreateRequest
import com.resid.manager.dto.LeaseCreateRequest
import com.resid.manager.dto.TicketCreateRequest
import com.resid.manager.dto.TicketUrgencyDto
import com.resid.manager.dto.TransactionCategoryDto
import com.resid.manager.features.auth.AuthViewModel
import com.resid.manager.features.auth.mvi.AuthIntent
import com.resid.manager.features.auth.usecase.RegisterUseCase
import com.resid.manager.features.electricity.ElectricityViewModel
import com.resid.manager.features.electricity.mvi.ElectricityIntent
import com.resid.manager.features.finances.FinancesViewModel
import com.resid.manager.features.finances.mvi.FinancesIntent
import com.resid.manager.features.leases.LeasesViewModel
import com.resid.manager.features.leases.mvi.LeasesIntent
import com.resid.manager.features.leases.usecase.DeleteLeaseUseCase
import com.resid.manager.features.residences.ResidencesViewModel
import com.resid.manager.features.residences.mvi.ResidencesIntent
import com.resid.manager.features.residences.usecase.DeleteResidenceUseCase
import com.resid.manager.features.tickets.TicketsViewModel
import com.resid.manager.features.tickets.mvi.TicketsIntent
import com.resid.manager.features.units.UnitsViewModel
import com.resid.manager.features.units.mvi.UnitsIntent
import com.resid.manager.features.units.usecase.DeleteUnitUseCase
import com.resid.manager.viewmodel.AppScreen
import com.resid.manager.viewmodel.LoginIntent
import com.resid.manager.viewmodel.LoginViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools
import kotlin.time.Duration.Companion.milliseconds

fun main() {
    System.setProperty("API_BASE_URL", "http://localhost:8081")

    // Configuration Koin avec un SessionStorage partagé en mémoire
    val memoryStorage = InMemorySessionStorage()
    val testSessionModule = module {
        single<SessionStorage> { memoryStorage }
    }

    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            modules(sharedAppModule, testSessionModule)
        }
    }

    application {
        val windowState = remember { WindowState(size = DpSize(1400.dp, 900.dp)) }

        Window(
            onCloseRequest = ::exitApplication,
            title = "ResidManager - Démo Visuelle Synchronisée (Frontend <-> Backend)",
            state = windowState
        ) {
            RealSynchronizedLiveRunner(memoryStorage)
        }
    }
}

@Composable
fun RealSynchronizedLiveRunner(sessionStorage: InMemorySessionStorage) {
    val coroutineScope = rememberCoroutineScope()
    val koin = remember { KoinPlatformTools.defaultContext().get() }

    // On récupère les VRAIS ViewModels utilisés par l'application
    val loginViewModel: LoginViewModel = remember { koin.get() }
    val authViewModel: AuthViewModel = remember { koin.get() }
    val residencesViewModel: ResidencesViewModel = remember { koin.get() }
    val unitsViewModel: UnitsViewModel = remember { koin.get() }
    val leasesViewModel: LeasesViewModel = remember { koin.get() }
    val electricityViewModel: ElectricityViewModel = remember { koin.get() }
    val ticketsViewModel: TicketsViewModel = remember { koin.get() }
    val financesViewModel: FinancesViewModel = remember { koin.get() }

    var isRunning by remember { mutableStateOf(false) }
    var currentStepText by remember { mutableStateOf("Prêt pour la visite synchronisée") }
    var currentStepDescription by remember { mutableStateOf("Cliquez sur 'Lancer la Visite Synchronisée' pour piloter l'UI en direct !") }
    var isBannerVisible by remember { mutableStateOf(true) }

    fun runSynchronizedTour() {
        if (isRunning) return
        isRunning = true

        coroutineScope.launch {
            val ts = System.currentTimeMillis()
            val email = "live_sync_${ts}@residmanager.com"
            val password = "Password123!"

            var token = ""
            var residenceId = ""
            var unitId = ""
            var leaseId = ""

            try {
                // -------------------------------------------------------------
                // 1. INSCRIPTION RÉELLE SUR LE SERVEUR ET SAISIE DANS LE FORMULAIRE DE LOGIN
                // -------------------------------------------------------------
                currentStepText = "1/9 - Saisie et Connexion de l'Utilisateur"
                currentStepDescription = "Création du compte '$email' et frappe des identifiants..."
                val registerUseCase: RegisterUseCase = koin.get()
                val regRes = registerUseCase("Koffi", "Kouassi", "1991-03-15", "+22501020304", email, password)
                val authData = regRes.getOrThrow()
                token = authData.token
                val user = authData.user

                // Enregistrement de la session dans le SessionStorage partagé
                sessionStorage.saveSession(
                    token = token,
                    refreshToken = authData.refreshToken,
                    fName = user.firstName ?: "Koffi",
                    lName = user.lastName ?: "Kouassi",
                    avatarUrl = user.avatarUrl,
                    email = user.email,
                    userId = user.id,
                    phone = user.phone
                )

                // Remplissage visuel de l'écran de Login
                authViewModel.onIntent(AuthIntent.EmailChanged(email))
                delay(800.milliseconds)
                authViewModel.onIntent(AuthIntent.PasswordChanged(password))
                delay(1200.milliseconds)

                // Déclenchement de la navigation vers l'AppShell
                loginViewModel.navigateToMain(token, user)
                loginViewModel.onIntent(LoginIntent.NavigateToAppScreen(AppScreen.DASHBOARD))
                delay(3000.milliseconds)

                // -------------------------------------------------------------
                // 2. CRÉATION VISUELLE DE LA RÉSIDENCE (Ouverture du dialogue)
                // -------------------------------------------------------------
                currentStepText = "2/9 - Ouverture du Formulaire de Résidence"
                currentStepDescription = "Ouverture de la modale de création de résidence..."
                loginViewModel.onIntent(LoginIntent.SetShowCreateResidenceDialog(true))
                delay(2500.milliseconds)

                currentStepText = "2/9 - Validation de la 'Résidence Riviera Golf'"
                currentStepDescription = "Soumission de la résidence au serveur Ktor..."
                val resUseCase: com.resid.manager.features.residences.usecase.CreateResidenceUseCase = koin.get()
                val createdRes = resUseCase(token, "Résidence Riviera Golf $ts", "Abidjan Cocody Riviera Golf", "XOF", 130.0).getOrThrow()
                residenceId = createdRes.id

                loginViewModel.onIntent(LoginIntent.SetShowCreateResidenceDialog(false))

                // Rechargement immédiat et sélection de la nouvelle résidence dans l'UI
                residencesViewModel.onIntent(ResidencesIntent.Refresh)
                loginViewModel.fetchResidences()
                delay(1500.milliseconds)

                val fetchResUseCase: com.resid.manager.features.residences.usecase.FetchResidencesUseCase = koin.get()
                val resList = fetchResUseCase(token).getOrNull() ?: emptyList()
                val selectedResContext = resList.firstOrNull { it.residenceId == residenceId }
                if (selectedResContext != null) {
                    sessionStorage.saveLastSelectedResidenceId(residenceId)
                    loginViewModel.onIntent(LoginIntent.SelectResidence(selectedResContext))
                    residencesViewModel.onIntent(ResidencesIntent.SelectResidence(selectedResContext))
                }

                loginViewModel.onIntent(LoginIntent.NavigateToAppScreen(AppScreen.RESIDENCES))
                delay(3500.milliseconds)

                // -------------------------------------------------------------
                // 3. OUVERTURE DU FORMULAIRE DE LOGEMENT (UNIT) & AJOUT
                // -------------------------------------------------------------
                currentStepText = "3/9 - Ajout d'un Logement (Unité)"
                currentStepDescription = "Ouverture du dialogue pour créer la 'Villa duplex A12'..."
                loginViewModel.onIntent(LoginIntent.SetShowCreateUnitDialog(true))
                delay(2500.milliseconds)

                currentStepText = "3/9 - Validation du Logement à 400 000 FCFA"
                currentStepDescription = "Enregistrement du logement sur Ktor et apparition dans la liste..."
                val unitUseCase: com.resid.manager.features.units.usecase.CreateUnitUseCase = koin.get()
                val createdUnit = unitUseCase(token, residenceId, "Villa duplex A12", "RDC", "T4 Duplex", 400000.0, 25000.0, 100.0).getOrThrow()
                unitId = createdUnit.id

                loginViewModel.onIntent(LoginIntent.SetShowCreateUnitDialog(false))
                loginViewModel.fetchResidenceUnits()
                unitsViewModel.onIntent(UnitsIntent.LoadUnits(residenceId))
                loginViewModel.onIntent(LoginIntent.NavigateToAppScreen(AppScreen.UNITS))
                delay(3500.milliseconds)

                // -------------------------------------------------------------
                // 4. CRÉATION D'UN CONTRAT DE BAIL AVEC LOCATAIRE
                // -------------------------------------------------------------
                currentStepText = "4/9 - Écran des Baux & Contrat de Location"
                currentStepDescription = "Création du contrat pour 'Mamadou Touré' (Caution: 800 000 FCFA)..."
                val leaseUseCase: com.resid.manager.features.leases.usecase.CreateLeaseUseCase = koin.get()
                val leaseReq = LeaseCreateRequest(
                    tenantId = null,
                    inlineTenant = InlineTenantCreateRequest("Mamadou", "Touré", "locataire_$ts@test.com", "01020304"),
                    residenceUnitId = unitId,
                    depositAmount = 800000.0,
                    paymentFrequency = "MONTHLY",
                    startDate = "2025-01-01",
                    endDate = "2025-12-31",
                    monthlyRentAtSign = 400000.0,
                    advanceMonths = 2,
                    advancePaymentAmount = 800000.0
                )
                val createdLease = leaseUseCase(token, unitId, leaseReq).getOrThrow()
                leaseId = createdLease.id

                loginViewModel.fetchLeases()
                leasesViewModel.onIntent(LeasesIntent.LoadLeases(residenceId))
                loginViewModel.onIntent(LoginIntent.NavigateToAppScreen(AppScreen.LEASES))
                delay(4000.milliseconds)

                // -------------------------------------------------------------
                // 5. SAISIE D'UN RELEVÉ DE COMPTEUR D'ÉLECTRICITÉ
                // -------------------------------------------------------------
                currentStepText = "5/9 - Relevé de Compteur d'Électricité"
                currentStepDescription = "Relevé de 160 kWh saisi : Ktor calcule 8 100 FCFA dûs..."
                val elecUseCase: com.resid.manager.features.electricity.usecase.CreateElectricityStatementUseCase = koin.get()
                elecUseCase(token, residenceId, unitId, 100.0, 160.0, 130.0, "2025-01-31")

                electricityViewModel.onIntent(ElectricityIntent.LoadStatements(residenceId))
                loginViewModel.onIntent(LoginIntent.NavigateToAppScreen(AppScreen.ELECTRICITY))
                delay(4000.milliseconds)

                // -------------------------------------------------------------
                // 6. SIGNALEMENT D'UN INCIDENT TECHNIQUE (TICKETS)
                // -------------------------------------------------------------
                currentStepText = "6/9 - Gestion des Incidents (Tickets)"
                currentStepDescription = "Création d'un ticket 'Fuite d'eau robinet salle de bain'..."
                val ticketCatsUseCase: com.resid.manager.features.tickets.usecase.FetchTicketCategoriesUseCase = koin.get()
                val cats = ticketCatsUseCase(token, residenceId).getOrThrow()
                val catId = cats.first().id

                val ticketUseCase: com.resid.manager.features.tickets.usecase.CreateTicketUseCase = koin.get()
                val ticketReq = TicketCreateRequest(unitId, catId, "Fuite robinet salle de bain", "Goutte permanente", TicketUrgencyDto.MEDIUM)
                ticketUseCase(token, unitId, ticketReq)

                ticketsViewModel.onIntent(TicketsIntent.LoadData(residenceId))
                loginViewModel.onIntent(LoginIntent.NavigateToAppScreen(AppScreen.TICKETS))
                delay(4000.milliseconds)

                // -------------------------------------------------------------
                // 7. COMPTABILITÉ & ENREGISTREMENT DE DÉPENSE
                // -------------------------------------------------------------
                currentStepText = "7/9 - Trésorerie & Dépenses Financières"
                currentStepDescription = "Enregistrement d'une facture de réparation de 18 500 FCFA..."
                val expUseCase: com.resid.manager.features.finances.usecase.RecordExpenseUseCase = koin.get()
                expUseCase(token, residenceId, TransactionCategoryDto.MAINTENANCE, 18500.0, "Achat raccords et soudure", "2025-02-01")

                financesViewModel.onIntent(FinancesIntent.LoadTransactions(residenceId))
                loginViewModel.onIntent(LoginIntent.NavigateToAppScreen(AppScreen.FINANCES))
                delay(4000.milliseconds)

                // -------------------------------------------------------------
                // 8. TABLEAU DE BORD (DASHBOARD) ACTUALISÉ
                // -------------------------------------------------------------
                currentStepText = "8/9 - Tableau de Bord Global"
                currentStepDescription = "Visualisation des indicateurs et graphiques du Dashboard..."
                loginViewModel.onIntent(LoginIntent.NavigateToAppScreen(AppScreen.DASHBOARD))
                delay(4000.milliseconds)

                // -------------------------------------------------------------
                // 9. NETTOYAGE ORDONNÉ DE LA BASE POSTGRESQL
                // -------------------------------------------------------------
                currentStepText = "9/9 - Nettoyage Automatique & Base Propre"
                currentStepDescription = "Suppression du bail, du logement et de la résidence de test..."
                val delLeaseUseCase: DeleteLeaseUseCase = koin.get()
                val delUnitUseCase: DeleteUnitUseCase = koin.get()
                val delResUseCase: DeleteResidenceUseCase = koin.get()

                delLeaseUseCase(token, leaseId)
                delUnitUseCase(token, residenceId, unitId)
                delResUseCase(token, residenceId)
                delay(2000.milliseconds)

                currentStepText = "🎉 Démonstration Réelle & Visuelle Terminée !"
                currentStepDescription = "Tous les écrans ont été animés et alimentés par les vraies données de PostgreSQL !"
            } catch (e: Exception) {
                currentStepText = "❌ Erreur durant la visite"
                currentStepDescription = e.message ?: "Une erreur inattendue est survenue"
            } finally {
                isRunning = false
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. APPLICATION COMPLÈTE RÉELLE (Sidebar, Header, Tous les écrans et modales)
        App()

        // 2. BANDEAU DE COMMANDE SYNCHRONISÉ FLOTTANT EN HAUT
        AnimatedVisibility(
            visible = isBannerVisible,
            enter = expandVertically(),
            exit = shrinkVertically(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F172A).copy(alpha = 0.96f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(if (isRunning) Color(0xFF10B981) else Color(0xFF38BDF8), CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = currentStepText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = currentStepDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    Spacer(Modifier.width(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { runSynchronizedTour() },
                            enabled = !isRunning,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isRunning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Animation en direct...", color = Color.White)
                            } else {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(Modifier.width(6.dp))
                                Text("Lancer la Visite Synchronisée", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        Button(
                            onClick = { isBannerVisible = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Masquer", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
