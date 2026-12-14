package com.resid.manager.features.leases.ui.components.wizard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.resid.manager.dto.TenantDto

@Composable
fun WizardTenantStep(
    modifier: Modifier = Modifier,
    isInlineTenant: Boolean,
    inlineFirstName: String,
    inlineLastName: String,
    inlineEmail: String,
    inlinePhone: String,
    inlineProfession: String = "",
    inlineIdType: String = "Carte d'identité",
    inlineIdNumber: String = "",
    inlineIdDocumentUrl: String? = null,
    inlineIdDocumentName: String? = null,
    isUploadingIdDocument: Boolean = false,
    tenantQuery: String,
    availableTenants: List<TenantDto>,
    filteredTenants: List<TenantDto>,
    isSearchingTenants: Boolean = false,
    draftTenantId: String?,
    draftTenantName: String,
    inlineFirstNameError: String? = null,
    inlineLastNameError: String? = null,
    inlineEmailError: String? = null,
    onInlineFirstNameChanged: (String) -> Unit,
    onInlineLastNameChanged: (String) -> Unit,
    onInlineEmailChanged: (String) -> Unit,
    onInlinePhoneChanged: (String) -> Unit,
    onInlineProfessionChanged: (String) -> Unit = {},
    onInlineIdTypeChanged: (String) -> Unit = {},
    onInlineIdNumberChanged: (String) -> Unit = {},
    onUploadIdDocument: (ByteArray, String, String) -> Unit = { _, _, _ -> },
    onRemoveIdDocument: () -> Unit = {},
    onToggleInlineTenant: (Boolean) -> Unit,
    onTenantQueryChanged: (String) -> Unit,
    onTenantSelected: (TenantDto) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mode Selector: Existing vs New Tenant
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !isInlineTenant,
                onClick = { onToggleInlineTenant(false) },
                label = { Text("Locataire existant") },
                leadingIcon = {
                    Icon(
                        imageVector = if (!isInlineTenant) Icons.Default.CheckCircle else Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )

            FilterChip(
                selected = isInlineTenant,
                onClick = { onToggleInlineTenant(true) },
                label = { Text("Nouveau locataire") },
                leadingIcon = {
                    Icon(
                        imageVector = if (isInlineTenant) Icons.Default.CheckCircle else Icons.Default.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }

        if (!isInlineTenant) {
            // Existing Tenant Search
            OutlinedTextField(
                value = tenantQuery,
                onValueChange = onTenantQueryChanged,
                label = { Text("Rechercher un locataire (Nom, Email, Téléphone...)") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    if (isSearchingTenants) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Search, contentDescription = null)
                    }
                },
                singleLine = true
            )

            if (filteredTenants.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        filteredTenants.forEach { tenant ->
                            val fullName = "${tenant.firstName} ${tenant.lastName}".trim()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onTenantSelected(tenant) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (tenant.isLinked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = if (tenant.isLinked) Icons.Outlined.Person else Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.padding(8.dp),
                                        tint = if (tenant.isLinked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    val subDetails = listOfNotNull(tenant.email, tenant.phone).joinToString(" • ")
                                    if (subDetails.isNotBlank()) {
                                        Text(text = subDetails, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (tenant.isLinked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ) {
                                    Text(
                                        text = if (tenant.isLinked) "Compte associé" else "Fiche locale",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (tenant.isLinked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (tenant != filteredTenants.last()) {
                                HorizontalDivider()
                            }
                        }
                    }
                }
            } else if (draftTenantId != null) {
                // Showing selected tenant card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.padding(8.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = draftTenantName.ifBlank { "Locataire sélectionné" },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Locataire assigné au bail (ID: $draftTenantId)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            // New Tenant Inline Creation
            var expandedMoreInfo by remember { mutableStateOf(false) }

            OutlinedTextField(
                value = inlineLastName,
                onValueChange = onInlineLastNameChanged,
                label = { Text("Nom de famille *") },
                isError = inlineLastNameError != null,
                supportingText = inlineLastNameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = inlineFirstName,
                onValueChange = onInlineFirstNameChanged,
                label = { Text("Prénom(s) *") },
                isError = inlineFirstNameError != null,
                supportingText = inlineFirstNameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = inlineEmail,
                onValueChange = onInlineEmailChanged,
                label = { Text("Adresse email *") },
                isError = inlineEmailError != null,
                supportingText = inlineEmailError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = inlinePhone,
                onValueChange = onInlinePhoneChanged,
                label = { Text("Numéro de téléphone") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Informations complémentaires (Accodrion pour pièces d'identité, profession etc.)
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedMoreInfo = !expandedMoreInfo }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Informations complémentaires (Optionnel)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = if (expandedMoreInfo) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Étendre/Réduire"
                        )
                    }

                    AnimatedVisibility(visible = expandedMoreInfo) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = inlineProfession,
                                onValueChange = onInlineProfessionChanged,
                                label = { Text("Profession") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                var idTypeExpanded by remember { mutableStateOf(false) }
                                val idTypes = listOf("Carte d'identité", "Passeport", "Permis de conduire", "Titre de séjour")

                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(
                                        value = inlineIdType,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Type de pièce") },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = if (idTypeExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                contentDescription = null
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    androidx.compose.foundation.layout.Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clickable { idTypeExpanded = true }
                                    )
                                    androidx.compose.material3.DropdownMenu(
                                        expanded = idTypeExpanded,
                                        onDismissRequest = { idTypeExpanded = false }
                                    ) {
                                        idTypes.forEach { type ->
                                            androidx.compose.material3.DropdownMenuItem(
                                                text = { Text(type) },
                                                onClick = {
                                                    onInlineIdTypeChanged(type)
                                                    idTypeExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = inlineIdNumber,
                                    onValueChange = onInlineIdNumberChanged,
                                    label = { Text("N° de pièce") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }

                            val docPickerLauncher = com.resid.manager.ui.components.rememberDocumentPickerLauncher { picked ->
                                onUploadIdDocument(picked.bytes, picked.name, picked.mimeType)
                            }

                            if (isUploadingIdDocument) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Téléchargement du document en cours...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else if (inlineIdDocumentUrl != null) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val isPdf = inlineIdDocumentName?.endsWith(".pdf", ignoreCase = true) == true ||
                                                inlineIdDocumentUrl.contains(".pdf", ignoreCase = true)
                                        Icon(
                                            imageVector = if (isPdf) Icons.Default.CheckCircle else Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = inlineIdDocumentName ?: "Justificatif d'identité joint",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (isPdf) "Document PDF importé avec succès" else "Image justificative importée avec succès",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        androidx.compose.material3.TextButton(
                                            onClick = { docPickerLauncher.launch() }
                                        ) {
                                            Text("Remplacer")
                                        }
                                        androidx.compose.material3.IconButton(
                                            onClick = onRemoveIdDocument
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Supprimer le document"
                                            )
                                        }
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { docPickerLauncher.launch() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Joindre le justificatif d'identité (PDF ou Image)")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}
