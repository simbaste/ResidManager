package com.resid.manager.features.leases.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import com.resid.manager.features.leases.LeaseWizardScreenViewModel
import com.resid.manager.features.leases.mvi.LeaseWizardEffect
import com.resid.manager.features.leases.mvi.LeaseWizardIntent
import com.resid.manager.features.leases.mvi.LeaseWizardUiState
import com.resid.manager.features.leases.mvi.WizardStepStatus
import com.resid.manager.features.leases.ui.components.wizard.EditTenantContent
import com.resid.manager.features.leases.ui.components.wizard.WizardFinancialsStep
import com.resid.manager.features.leases.ui.components.wizard.WizardGuarantorStep
import com.resid.manager.features.leases.ui.components.wizard.WizardInventoryStep
import com.resid.manager.features.leases.ui.components.wizard.WizardSignatureStep
import com.resid.manager.features.leases.ui.components.wizard.WizardStep
import com.resid.manager.features.leases.ui.components.wizard.WizardTenantStep
import com.resid.manager.features.leases.ui.components.wizard.WizardTimelineStep
import com.resid.manager.features.leases.ui.components.wizard.WizardUnitStep
import com.resid.manager.navigation.AdaptiveModalSceneStrategy
import com.resid.manager.navigation.adaptiveModal
import com.resid.manager.navigation.rememberNavigator
import com.resid.manager.ui.components.rememberDocumentPickerLauncher
import com.resid.manager.ui.theme.ResidTheme
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LeaseWizardScreen(
    onNavigateBack: () -> Unit,
    onLeaseFinalized: (leaseId: String) -> Unit = { onNavigateBack() },
    initialResidenceUnitId: String? = null,
    draftLeaseId: String? = null,
    residenceId: String? = null,
    currencySymbol: String? = null,
    isClosureMode: Boolean = false,
    viewModel: LeaseWizardScreenViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigator = rememberNavigator(startEntry = LeaseWizardNavKey.Content)

    LaunchedEffect(initialResidenceUnitId, draftLeaseId, residenceId, isClosureMode) {
        viewModel.onIntent(
            LeaseWizardIntent.Initialize(
                initialResidenceUnitId = initialResidenceUnitId,
                draftLeaseId = draftLeaseId,
                residenceId = residenceId,
                currencySymbol = currencySymbol,
                isClosureMode = isClosureMode
            )
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LeaseWizardEffect.NavigateBack -> onNavigateBack()
                is LeaseWizardEffect.LeaseFinalizedSuccess -> onLeaseFinalized(effect.lease.id)
                is LeaseWizardEffect.TenantUpdatedSuccess -> {
                    navigator.popBack()
                }
                is LeaseWizardEffect.ShowToast -> {
                    // Handled if snackbar host is attached
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val windowSizeClass = WindowSizeClass.calculateFromSize(
            DpSize(maxWidth, maxHeight)
        )
        val isCompact = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact || maxWidth < 600.dp

        NavDisplay(
            backStack = navigator.backStack(),
            sceneStrategies = listOf(
                remember(isCompact) {
                    AdaptiveModalSceneStrategy(isCompact = isCompact)
                }
            ),
            onBack = {
                if (!navigator.popBack()) {
                    onNavigateBack()
                }
            },
            entryProvider = { key: NavKey ->
                when (key) {
                    LeaseWizardNavKey.Content -> NavEntry(key) {
                        LeaseWizardContent(
                            uiState = uiState,
                            onIntent = viewModel::onIntent,
                            onNavigateBack = onNavigateBack,
                            isCompact = isCompact,
                            isStepEditable = { step -> viewModel.isStepEditable(step, uiState.leaseStatus) },
                            isStepAccessible = viewModel::isStepAccessible,
                            onEditTenantClick = { tenantId ->
                                val selectedTenant = uiState.availableTenants.firstOrNull { it.id == tenantId }
                                val (first, last) = if (selectedTenant != null) {
                                    selectedTenant.firstName to selectedTenant.lastName
                                } else {
                                    val parts = uiState.draftTenantName.split(" ", limit = 2)
                                    parts.firstOrNull().orEmpty() to (parts.getOrNull(1).orEmpty())
                                }
                                val email = selectedTenant?.email ?: uiState.draftTenantEmail.ifBlank { null }
                                val phone = selectedTenant?.phone ?: uiState.draftTenantPhone.ifBlank { null }

                                viewModel.onIntent(LeaseWizardIntent.ClearTenantEditStatus)
                                navigator.push(
                                    LeaseWizardNavKey.EditTenant(
                                        tenantId = tenantId,
                                        firstName = first,
                                        lastName = last,
                                        email = email,
                                        phone = phone
                                    )
                                )
                            }
                        )
                    }

                    is LeaseWizardNavKey.EditTenant -> NavEntry(
                        key = key,
                        metadata = adaptiveModal()
                    ) {
                        EditTenantContent(
                            initialFirstName = key.firstName,
                            initialLastName = key.lastName,
                            initialEmail = key.email,
                            initialPhone = key.phone,
                            isLoading = uiState.isUpdatingTenant,
                            errorMessage = uiState.updateTenantErrorMessage,
                            onDismiss = {
                                viewModel.onIntent(LeaseWizardIntent.ClearTenantEditStatus)
                                navigator.popBack()
                            },
                            onSubmit = { updateReq ->
                                viewModel.onIntent(LeaseWizardIntent.SubmitUpdateTenant(key.tenantId, updateReq))
                            }
                        )
                    }

                    else -> NavEntry(key) {}
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun LeaseWizardContent(
    uiState: LeaseWizardUiState,
    onIntent: (LeaseWizardIntent) -> Unit,
    onNavigateBack: () -> Unit,
    isCompact: Boolean = false,
    isStepEditable: (WizardStep) -> Boolean = { true },
    isStepAccessible: (WizardStep) -> Boolean = { true },
    onEditTenantClick: (String) -> Unit = {}
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(maxWidth, maxHeight))
        val effectiveIsCompact = isCompact || windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact

        var customRoomDialogOpen by remember { mutableStateOf(false) }
        var customRoomName by remember { mutableStateOf("") }
        var targetRoomForAttachment by remember { mutableStateOf<Pair<String, String>?>(null) }

        val docPickerLauncher = rememberDocumentPickerLauncher { picked ->
            targetRoomForAttachment?.let { (roomId, itemId) ->
                onIntent(
                    LeaseWizardIntent.UploadInventoryAttachment(
                        roomId = roomId,
                        itemId = itemId,
                        bytes = picked.bytes,
                        fileName = picked.name,
                        mimeType = picked.mimeType
                    )
                )
            }
        }

        if (customRoomDialogOpen) {
            AlertDialog(
                onDismissRequest = { customRoomDialogOpen = false },
                title = { Text("Ajouter une pièce personnalisée", style = MaterialTheme.typography.titleMedium) },
                text = {
                    OutlinedTextField(
                        value = customRoomName,
                        onValueChange = { customRoomName = it },
                        label = { Text("Nom de la pièce") },
                        placeholder = { Text("Ex: Bureau, Dressing, Buanderie...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (customRoomName.isNotBlank()) {
                                onIntent(
                                    LeaseWizardIntent.AddRoom(
                                        name = customRoomName.trim(),
                                        roomType = com.resid.manager.features.leases.mvi.InventoryRoomType.CUSTOM
                                    )
                                )
                                customRoomName = ""
                                customRoomDialogOpen = false
                            }
                        }
                    ) {
                        Text("Ajouter")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { customRoomDialogOpen = false }) {
                        Text("Annuler")
                    }
                }
            )
        }

        Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (uiState.isClosureMode) "Clôture de contrat de bail" else "Création de contrat de bail",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (uiState.isClosureMode) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0x24F59E0B),
                                    border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = Color(0xFFFBBF24),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            "En cours de clôture",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = Color(0xFFFBBF24)
                                        )
                                    }
                                }
                            }
                        }
                        if (uiState.completionPercentage > 0) {
                            Text(
                                text = "Progression : ${uiState.completionPercentage}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = Color(0xFF006948)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 700.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (uiState.completionPercentage > 0) {
                    LinearProgressIndicator(
                        progress = { uiState.completionPercentage / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (uiState.errorMessage != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            TextButton(onClick = { onIntent(LeaseWizardIntent.DismissError) }) {
                                Text("Fermer", color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }
                }

                WizardStep.entries.forEach { step ->
                    val stepStatus = uiState.stepStatuses[step] ?: WizardStepStatus.UPCOMING
                    val isCurrent = uiState.currentStep == step
                    val isCompleted = stepStatus == WizardStepStatus.COMPLETED
                    val isSkipped = stepStatus == WizardStepStatus.SKIPPED
                    val editable = isStepEditable(step)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        )
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onIntent(LeaseWizardIntent.SetExpandedStep(step)) }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    when {
                                        !editable && uiState.leaseStatus == com.resid.manager.dto.LeaseStatusDto.SIGNED_ACTIVE -> {
                                            Badge(containerColor = MaterialTheme.colorScheme.errorContainer) {
                                                Text("Verrouillé (Contrat signé)", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(4.dp))
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        stepStatus == WizardStepStatus.LOCKED -> {
                                            Badge(containerColor = MaterialTheme.colorScheme.outlineVariant) {
                                                Text("Verrouillé", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(4.dp))
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        isCompleted -> {
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        isSkipped -> {
                                            Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                                Text("Sautée", modifier = Modifier.padding(4.dp))
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        else -> {
                                            Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                                Text(step.stepNumber.toString(), modifier = Modifier.padding(4.dp))
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                    }
                                    Text(
                                        text = step.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (step.isOptional) {
                                        Text(
                                            text = " (Optionnel)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (isCurrent) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null
                                )
                            }

                            AnimatedVisibility(
                                visible = isCurrent,
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                ) {
                                    if (!editable && uiState.leaseStatus == com.resid.manager.dto.LeaseStatusDto.SIGNED_ACTIVE) {
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            Text(
                                                text = "Cette étape est verrouillée car le contrat de bail est déjà signé et actif.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    } else if (!isStepAccessible(step) && step != WizardStep.UNIT) {
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            Text(
                                                text = "Cette étape est verrouillée. Veuillez d'abord choisir et valider le logement (Étape 1).",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                    when (step) {
                                        WizardStep.UNIT -> {
                                            WizardUnitStep(
                                                residenceUnits = uiState.availableUnits,
                                                draftResidenceUnitId = uiState.draftResidenceUnitId,
                                                currencySymbol = uiState.currencySymbol,
                                                onUnitSelected = {
                                                    onIntent(
                                                        LeaseWizardIntent.SelectUnit(
                                                            it
                                                        )
                                                    )
                                                }
                                            )
                                            if (editable) {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Button(
                                                    onClick = { onIntent(LeaseWizardIntent.SubmitUnitStep) },
                                                    enabled = !uiState.isSavingStep && uiState.draftResidenceUnitId.isNotBlank(),
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    if (uiState.isSavingStep) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(16.dp),
                                                            color = MaterialTheme.colorScheme.onPrimary
                                                        )
                                                    } else {
                                                        Text("Valider & Continuer")
                                                    }
                                                }
                                            }
                                        }
                                        WizardStep.TENANT -> {
                                            WizardTenantStep(
                                                isLocked = !editable,
                                                isInlineTenant = uiState.isInlineTenant,
                                                inlineFirstName = uiState.inlineFirstName,
                                                inlineLastName = uiState.inlineLastName,
                                                inlineEmail = uiState.inlineEmail,
                                                inlinePhone = uiState.inlinePhone,
                                                inlineProfession = uiState.inlineProfession,
                                                inlineIdType = uiState.inlineIdType,
                                                inlineIdNumber = uiState.inlineIdNumber,
                                                inlineIdDocumentUrl = uiState.inlineIdDocumentUrl,
                                                inlineIdDocumentName = uiState.inlineIdDocumentName,
                                                isUploadingIdDocument = uiState.isUploadingIdDocument,
                                                tenantQuery = uiState.tenantQuery,
                                                availableTenants = uiState.availableTenants,
                                                filteredTenants = uiState.filteredTenants,
                                                isSearchingTenants = uiState.isSearchingTenants,
                                                draftTenantId = uiState.draftTenantId,
                                                draftTenantName = uiState.draftTenantName,
                                                inlineFirstNameError = uiState.inlineFirstNameError,
                                                inlineLastNameError = uiState.inlineLastNameError,
                                                inlineEmailError = uiState.inlineEmailError,
                                                onInlineFirstNameChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetInlineFirstName(
                                                            it
                                                        )
                                                    )
                                                },
                                                onInlineLastNameChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetInlineLastName(
                                                            it
                                                        )
                                                    )
                                                },
                                                onInlineEmailChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetInlineEmail(
                                                            it
                                                        )
                                                    )
                                                },
                                                onInlinePhoneChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetInlinePhone(
                                                            it
                                                        )
                                                    )
                                                },
                                                onInlineProfessionChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetInlineProfession(
                                                            it
                                                        )
                                                    )
                                                },
                                                onInlineIdTypeChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetInlineIdType(
                                                            it
                                                        )
                                                    )
                                                },
                                                onInlineIdNumberChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetInlineIdNumber(
                                                            it
                                                        )
                                                    )
                                                },
                                                onUploadIdDocument = { bytes, name, mimeType ->
                                                    onIntent(
                                                        LeaseWizardIntent.UploadInlineIdDocument(
                                                            bytes = bytes,
                                                            fileName = name,
                                                            mimeType = mimeType
                                                        )
                                                    )
                                                },
                                                onRemoveIdDocument = {
                                                    onIntent(LeaseWizardIntent.RemoveInlineIdDocument)
                                                },
                                                onToggleInlineTenant = {
                                                    onIntent(
                                                        LeaseWizardIntent.ToggleInlineTenant(
                                                            it
                                                        )
                                                    )
                                                },
                                                onTenantQueryChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetTenantQuery(
                                                            it
                                                        )
                                                    )
                                                },
                                                onTenantSelected = {
                                                    onIntent(
                                                        LeaseWizardIntent.SelectTenant(
                                                            it
                                                        )
                                                    )
                                                },
                                                onEditTenantClick = { tenantId ->
                                                    onEditTenantClick(tenantId)
                                                }
                                            )
                                            if (editable) {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Button(
                                                    onClick = { onIntent(LeaseWizardIntent.SubmitTenantStep) },
                                                    enabled = !uiState.isSavingStep,
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    if (uiState.isSavingStep) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(16.dp),
                                                            color = MaterialTheme.colorScheme.onPrimary
                                                        )
                                                    } else {
                                                        Text("Valider & Continuer")
                                                    }
                                                }
                                            }
                                        }
                                        WizardStep.GUARANTOR -> {
                                            WizardGuarantorStep(
                                                existingGuarantors = uiState.existingGuarantors,
                                                selectedGuarantorId = uiState.selectedGuarantorId,
                                                isReusingGuarantor = uiState.isReusingGuarantor,
                                                guarantorLastName = uiState.guarantorLastName,
                                                guarantorFirstName = uiState.guarantorFirstName,
                                                guarantorPhone = uiState.guarantorPhone,
                                                guarantorMonthlySalary = uiState.guarantorMonthlySalary,
                                                guarantorRelationship = uiState.guarantorRelationship,
                                                guarantorJobTitle = uiState.guarantorJobTitle,
                                                guarantorEmployer = uiState.guarantorEmployer,
                                                guarantorPayslips = uiState.guarantorPayslips,
                                                isUploadingGuarantorPayslip = uiState.isUploadingGuarantorPayslip,
                                                currencySymbol = uiState.currencySymbol,
                                                guarantorLastNameError = uiState.guarantorLastNameError,
                                                guarantorFirstNameError = uiState.guarantorFirstNameError,
                                                guarantorPhoneError = uiState.guarantorPhoneError,
                                                onSelectExistingGuarantor = {
                                                    onIntent(
                                                        LeaseWizardIntent.SelectExistingGuarantor(
                                                            it
                                                        )
                                                    )
                                                },
                                                onToggleReuseGuarantor = {
                                                    onIntent(
                                                        LeaseWizardIntent.ToggleReuseGuarantor(
                                                            it
                                                        )
                                                    )
                                                },
                                                onGuarantorLastNameChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetGuarantorLastName(it)
                                                    )
                                                },
                                                onGuarantorFirstNameChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetGuarantorFirstName(it)
                                                    )
                                                },
                                                onGuarantorPhoneChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetGuarantorPhone(
                                                            it
                                                        )
                                                    )
                                                },
                                                onGuarantorMonthlySalaryChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetGuarantorMonthlySalary(it)
                                                    )
                                                },
                                                onGuarantorRelationshipChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetGuarantorRelationship(it)
                                                    )
                                                },
                                                onGuarantorJobTitleChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetGuarantorJobTitle(it)
                                                    )
                                                },
                                                onGuarantorEmployerChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetGuarantorEmployer(it)
                                                    )
                                                },
                                                onUploadGuarantorPayslip = { bytes, name, mimeType ->
                                                    onIntent(
                                                        LeaseWizardIntent.UploadGuarantorPayslip(
                                                            bytes = bytes,
                                                            fileName = name,
                                                            mimeType = mimeType
                                                        )
                                                    )
                                                },
                                                onRemoveGuarantorPayslip = { url ->
                                                    onIntent(
                                                        LeaseWizardIntent.RemoveGuarantorPayslip(url)
                                                    )
                                                },
                                                onSkip = { onIntent(LeaseWizardIntent.SkipGuarantorStep) }
                                            )
                                            if (editable) {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Button(
                                                    onClick = { onIntent(LeaseWizardIntent.SubmitGuarantorStep) },
                                                    enabled = !uiState.isSavingStep,
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    if (uiState.isSavingStep) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(16.dp),
                                                            color = MaterialTheme.colorScheme.onPrimary
                                                        )
                                                    } else {
                                                        Text("Valider & Continuer")
                                                    }
                                                }
                                            }
                                        }
                                        WizardStep.FINANCIALS -> {
                                            WizardFinancialsStep(
                                                selectedResidenceUnit = uiState.selectedUnit,
                                                draftDepositAmount = uiState.draftDepositAmount,
                                                draftPaymentFrequency = uiState.draftPaymentFrequency,
                                                draftAdvanceMonths = uiState.draftAdvanceMonths,
                                                draftAdvancePaymentAmount = uiState.draftAdvancePaymentAmount,
                                                draftPaymentMethod = uiState.draftPaymentMethod,
                                                currencySymbol = uiState.currencySymbol,
                                                onDepositAmountChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetDepositAmount(
                                                            it
                                                        )
                                                    )
                                                },
                                                onPaymentFrequencyChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetPaymentFrequency(
                                                            it
                                                        )
                                                    )
                                                },
                                                onAdvanceMonthsChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetAdvanceMonths(
                                                            it
                                                        )
                                                    )
                                                },
                                                onAdvancePaymentAmountChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetAdvancePaymentAmount(it)
                                                    )
                                                },
                                                onPaymentMethodChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetPaymentMethod(
                                                            it
                                                        )
                                                    )
                                                }
                                            )
                                            if (editable) {
                                                val deposit = uiState.draftDepositAmount.toDoubleOrNull() ?: 0.0
                                                val acompte = uiState.draftAdvancePaymentAmount.toDoubleOrNull() ?: 0.0
                                                val unit = uiState.selectedUnit
                                                val isAnnual = uiState.draftPaymentFrequency == "ANNUAL"
                                                val months = if (isAnnual) (uiState.draftAdvanceMonths.toIntOrNull() ?: 12) else 1
                                                val rentAndCharges = unit?.let { it.nominalRent + it.serviceCharges } ?: 0.0
                                                val totalRequired = deposit + (months * rentAndCharges)
                                                val isOverpaid = unit != null && totalRequired > 0.0 && acompte > totalRequired
                                                val isNegative = deposit < 0.0 || acompte < 0.0

                                                Spacer(modifier = Modifier.height(16.dp))
                                                Button(
                                                    onClick = { onIntent(LeaseWizardIntent.SubmitFinancialsStep) },
                                                    enabled = !uiState.isSavingStep && !isOverpaid && !isNegative,
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    if (uiState.isSavingStep) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(16.dp),
                                                            color = MaterialTheme.colorScheme.onPrimary
                                                        )
                                                    } else {
                                                        Text("Valider & Continuer")
                                                    }
                                                }
                                            }
                                        }
                                        WizardStep.TIMELINE -> {
                                            WizardTimelineStep(
                                                draftStartDate = uiState.draftStartDate,
                                                draftEndDate = uiState.draftEndDate,
                                                onStartDateChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetStartDate(
                                                            it
                                                        )
                                                    )
                                                },
                                                onEndDateChanged = {
                                                    onIntent(
                                                        LeaseWizardIntent.SetEndDate(
                                                            it
                                                        )
                                                    )
                                                }
                                            )
                                            if (editable) {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                                Spacer(modifier = Modifier.height(16.dp))

                                                val hasValidDates = uiState.draftStartDate.isNotBlank() && uiState.draftEndDate.isNotBlank() && uiState.draftEndDate > uiState.draftStartDate

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (hasValidDates) {
                                                        val startFormatted = com.resid.manager.features.leases.ui.components.wizard.formatIsoToDisplayDate(uiState.draftStartDate)
                                                        val endFormatted = com.resid.manager.features.leases.ui.components.wizard.formatIsoToDisplayDate(uiState.draftEndDate)
                                                        val durationLabel = com.resid.manager.features.leases.ui.components.wizard.formatDurationLabel(uiState.draftStartDate, uiState.draftEndDate)

                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.CalendarToday,
                                                                contentDescription = null,
                                                                tint = Color(0xFF006948),
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Text(
                                                                text = "Période : $startFormatted → $endFormatted ($durationLabel)",
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                fontWeight = FontWeight.Medium,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    } else {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }

                                                    Button(
                                                        onClick = { onIntent(LeaseWizardIntent.SubmitTimelineStep) },
                                                        enabled = !uiState.isSavingStep && hasValidDates,
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = Color(0xFF006948),
                                                            contentColor = Color.White
                                                        )
                                                    ) {
                                                        if (uiState.isSavingStep) {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(16.dp),
                                                                color = MaterialTheme.colorScheme.onPrimary
                                                            )
                                                        } else {
                                                            Text("Valider & Continuer")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        WizardStep.INVENTORY -> {
                                            WizardInventoryStep(
                                                uiState = uiState,
                                                onIntent = onIntent,
                                                isCompact = effectiveIsCompact,
                                                onPickAttachment = { roomId, itemId ->
                                                    targetRoomForAttachment = roomId to itemId
                                                    docPickerLauncher.launch()
                                                },
                                                onOpenCustomRoomDialog = { customRoomDialogOpen = true }
                                            )
                                        }
                                        WizardStep.SIGNATURE -> {
                                            WizardSignatureStep(canSign = uiState.canSign)
                                            if (uiState.leaseStatus == com.resid.manager.dto.LeaseStatusDto.SIGNED_ACTIVE) {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Text(
                                                    "Ce contrat de bail a déjà été signé et activé.",
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            } else {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Button(
                                                    onClick = { onIntent(LeaseWizardIntent.FinalizeSignature) },
                                                    enabled = !uiState.isSavingStep && uiState.canSign,
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    if (uiState.isSavingStep) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(16.dp),
                                                            color = MaterialTheme.colorScheme.onPrimary
                                                        )
                                                    } else {
                                                        Text("Finaliser et Signer")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@PreviewLightDark
@Composable
fun LeaseWizardContentPreview() {
    ResidTheme {
        LeaseWizardContent(
            uiState = LeaseWizardUiState(),
            onIntent = {},
            onNavigateBack = {}
        )
    }
}
