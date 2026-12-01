package com.resid.manager.features.units.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.resid.manager.dto.AppCurrency
import com.resid.manager.dto.LeaseDto
import com.resid.manager.dto.LeaseStatusDto
import com.resid.manager.dto.ResidenceMemberSummaryDto
import com.resid.manager.dto.ResidenceUnitDto
import com.resid.manager.helpers.PreviewResidenceUnits
import com.resid.manager.ui.theme.ResidTheme

@Composable
fun UnitDetailTenantAndStats(
    modifier: Modifier = Modifier,
    residenceUnit: ResidenceUnitDto,
    ongoingLease: LeaseDto?,
    activeTenant: ResidenceMemberSummaryDto?,
    isAuthorized: Boolean,
    currencySymbol: String = AppCurrency.DEFAULT.symbol,
    onAssignTenantClick: () -> Unit,
    onResumeLeaseClick: (leaseId: String) -> Unit = {},
    onOpenLeaseDetailClick: (leaseId: String) -> Unit = {},
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val hasOngoingLease = ongoingLease != null && ongoingLease.status != LeaseStatusDto.TERMINATED
    val isLeaseSigned = ongoingLease?.status == LeaseStatusDto.SIGNED_ACTIVE

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Card 1: Tenant & Actions
        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF006948)
                    )
                    Text(
                        text = "Locataire & Actions",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                when {
                    // Cas A : Aucun contrat en cours (logement disponible à l'attribution)
                    !hasOngoingLease -> {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF006948).copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF006948))
                                }
                                Text(text = "Logement disponible", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Aucun contrat de bail en cours n'est rattaché à cette unité pour le moment.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(
                                    onClick = onAssignTenantClick,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Attribuer un nouveau locataire", color = Color(0xFF006948))
                                }
                            }
                        }
                    }

                    // Cas B : Contrat en cours d'élaboration / non encore signé
                    !isLeaseSigned && ongoingLease != null -> {
                        val statusBadgeColors = when (ongoingLease.status) {
                            LeaseStatusDto.DRAFT -> Pair(Color(0xFFF59E0B), "BROUILLON")
                            LeaseStatusDto.PENDING_SIGNATURE -> Pair(Color(0xFF3B82F6), "PRÊT POUR SIGNATURE")
                            LeaseStatusDto.PENDING_PAYMENT -> Pair(Color(0xFFEF4444), "ATTENTE DE PAIEMENT")
                            LeaseStatusDto.DOWN_PAYMENT_PAID, LeaseStatusDto.PARTIALLY_PAID -> Pair(Color(0xFFF59E0B), "DOSSIER COMPLET / PAIEMENT EN ATTENTE")
                            else -> Pair(Color(0xFF64748B), ongoingLease.status.name)
                        }

                        val isDraftStepPending = ongoingLease.status == LeaseStatusDto.DRAFT

                        Card(
                            colors = CardDefaults.cardColors(containerColor = statusBadgeColors.first.copy(alpha = 0.08f)),
                            border = BorderStroke(1.dp, statusBadgeColors.first.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(statusBadgeColors.first.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Description,
                                                contentDescription = null,
                                                tint = statusBadgeColors.first
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "Contrat en cours",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            val tenantName = activeTenant?.let { "${it.firstName} ${it.lastName}" }
                                                ?: ongoingLease.tenant?.let { "${it.firstName ?: ""} ${it.lastName ?: ""}".trim() }?.takeIf { it.isNotBlank() }
                                                ?: "Locataire non défini"
                                            Text(
                                                text = tenantName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(statusBadgeColors.first.copy(alpha = 0.18f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = statusBadgeColors.second,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusBadgeColors.first
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                                // Détails contrat si renseignés
                                if (!ongoingLease.startDate.isNullOrBlank() && !ongoingLease.endDate.isNullOrBlank()) {
                                    Text(
                                        text = "Période : du ${ongoingLease.startDate} au ${ongoingLease.endDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }

                                if (ongoingLease.depositAmount != null && ongoingLease.depositAmount > 0.0) {
                                    Text(
                                        text = "Caution prévue : ${ongoingLease.depositAmount} $currencySymbol",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }

                                // Si le dossier est complet mais pas encore signé, afficher le message incitatif
                                if (!isDraftStepPending) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Le dossier du bail est complet. Rendez-vous dans le détail du contrat pour finaliser le paiement (caution / avance) et procéder à la signature.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }

                                    Button(
                                        onClick = { onOpenLeaseDetailClick(ongoingLease.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(42.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text("Finaliser le paiement & Signer")
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { onResumeLeaseClick(ongoingLease.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().height(40.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text("Modifier le dossier")
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { onResumeLeaseClick(ongoingLease.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = statusBadgeColors.first,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(42.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text("Modifier / Reprendre le contrat")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Cas C : Contrat signé et actif (`SIGNED_ACTIVE`)
                    else -> {
                        val tenantFullName = activeTenant?.let { "${it.firstName} ${it.lastName}".trim() }
                            ?: ongoingLease?.tenant?.let { "${it.firstName ?: ""} ${it.lastName ?: ""}".trim() }
                            ?.takeIf { it.isNotBlank() }
                            ?: "Locataire"
                        val tenantEmail = activeTenant?.email ?: ongoingLease?.tenant?.email ?: ""
                        val tenantPhone = activeTenant?.phone ?: ongoingLease?.tenant?.phone

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF006948).copy(alpha = 0.05f)),
                            border = BorderStroke(1.dp, Color(0xFF006948).copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                        .background(Color(0xFF006948).copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF006948))
                                }
                                Column {
                                    Text(text = tenantFullName, style = MaterialTheme.typography.titleMedium)
                                    Text("Bail Actif / Signé", style = MaterialTheme.typography.bodySmall, color = Color(0xFF006948))
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                            if (tenantEmail.isNotBlank()) {
                                Text("Email : $tenantEmail", style = MaterialTheme.typography.bodyMedium)
                            }
                            Text("Téléphone : ${tenantPhone ?: "Non spécifié"}", style = MaterialTheme.typography.bodyMedium)
                            if (ongoingLease != null && !ongoingLease.startDate.isNullOrBlank() && !ongoingLease.endDate.isNullOrBlank()) {
                                Text("Bail du ${ongoingLease.startDate} au ${ongoingLease.endDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
                }

                if (isAuthorized) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onEditClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Modifier")
                            }
                        }

                        Button(
                            onClick = onDeleteClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Supprimer")
                            }
                        }
                    }
                }
            }
        }

        // Card 2: Quick Insights (Statistiques Unité)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "STATISTIQUES UNITÉ",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF68DBA9)
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Taux d'occupation (12m)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("85%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Revenus bruts cumulés", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("480 000 $currencySymbol", style = MaterialTheme.typography.titleMedium, color = Color(0xFF68DBA9))
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun UnitDetailTenantAndStatsPreview() {
    ResidTheme {
        UnitDetailTenantAndStats(
            residenceUnit = PreviewResidenceUnits.unitA1,
            ongoingLease = null,
            activeTenant = null,
            isAuthorized = true,
            onAssignTenantClick = {},
            onResumeLeaseClick = {},
            onEditClick = {},
            onDeleteClick = {}
        )
    }
}
