package com.resid.manager.features.leases.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.resid.manager.dto.AppCurrency
import com.resid.manager.dto.LeaseCategory
import com.resid.manager.dto.LeaseDto
import com.resid.manager.dto.LeaseStatusDto
import com.resid.manager.dto.PaymentFrequencyDto
import com.resid.manager.dto.ResidenceUnitDto
import com.resid.manager.helpers.PreviewLeasesData
import com.resid.manager.helpers.PreviewResidenceUnits
import com.resid.manager.ui.theme.ResidTheme

@Composable
fun LeaseDetailAdminActions(
    modifier: Modifier = Modifier,
    lease: LeaseDto,
    matchedUnit: ResidenceUnitDto?,
    currencySymbol: String = AppCurrency.DEFAULT.symbol,
    onRecordPayment: (Double, String) -> Unit,
    onSignContract: () -> Unit,
    onTerminateClick: () -> Unit,
    errorMessage: String? = null,
) {
    // Use advanceMonths from the lease (which corresponds to the actual lease duration or selected advance months)
    val rentMonthsRequired = lease.advanceMonths?.takeIf { it > 0 } ?: (if (lease.paymentFrequencyDto == PaymentFrequencyDto.ANNUAL) 12 else 1)
    val monthlyCharges = matchedUnit?.serviceCharges ?: 0.0
    val totalRequiredRent = rentMonthsRequired * ((lease.monthlyRentAtSign ?: 0.0) + monthlyCharges)

    val totalPaidCaution = lease.payments.filter { it.category == LeaseCategory.DEPOSIT }.sumOf { it.amount }
    val totalPaidRent = lease.payments.filter { it.category == LeaseCategory.RENT }.sumOf { it.amount }

    val totalRequired = (lease.depositAmount ?: 0.0) + totalRequiredRent
    val totalPaidOverall = totalPaidCaution + totalPaidRent

    val remainingCaution = maxOf(0.0, (lease.depositAmount ?: 0.0) - totalPaidCaution)
    val remainingRent = maxOf(0.0, totalRequiredRent - totalPaidRent)
    val isCautionFullyPaid = remainingCaution <= 0.0
    // Le reliquat global restant est le solde net entre le total requis et l'ensemble des montants perçus
    val totalRemaining = maxOf(0.0, totalRequired - totalPaidOverall)

    var paymentAmountText by remember { mutableStateOf("") }
    var paymentCategorySelected by remember(isCautionFullyPaid) {
        mutableStateOf(if (isCautionFullyPaid) "LOYER" else "CAUTION")
    }
    var localError by remember { mutableStateOf<String?>(null) }

    val isTerminated = lease.status == LeaseStatusDto.TERMINATED
    val isLocked = lease.status == LeaseStatusDto.SIGNED_ACTIVE

    val isFullyPaid = isLocked || isTerminated || totalRemaining <= 0.0
    val isReadyToSign = !isLocked && !isTerminated && totalRemaining <= 0.0

    Card(
        modifier = modifier.wrapContentSize(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Actions d'Administration", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            HorizontalDivider()

            if (isTerminated) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                    border = BorderStroke(1.dp, Color(0xFF475569).copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier.size(5.dp),
                                imageVector = Icons.Default.Clear,
                                contentDescription = null,
                                tint = Color(0xFF475569)
                            )
                            Text(
                                "CONTRAT RÉSILIÉ / CLÔTURÉ",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF475569)
                            )
                        }
                        Text("Ce contrat de bail est définitivement clos. Le logement rattaché est repassé automatiquement à l'état disponible pour une nouvelle location.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
                    }
                }
            } else if (isLocked) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7F0)),
                    border = BorderStroke(1.dp, Color(0xFF006948).copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier.size(10.dp),
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF006948)
                            )
                            Text(
                                "CONTRAT VERROUILLÉ / ACTIF",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF006948)
                            )
                        }
                        Text("Ce bail est actuellement actif. Le logement associé passe automatiquement à l'état OCCUPIED. Les modifications financières et de caution sont closes.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF006948))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onTerminateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier.size(10.dp),
                            imageVector = Icons.Default.Clear,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Text("Résilier / Clôturer le Contrat", color = Color.White)
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFullyPaid) Color(0xFFE0E7FF) else Color(0xFFFDE8E8)
                    ),
                    border = BorderStroke(1.dp, (if (isFullyPaid) Color(0xFF1E3A8A) else Color(0xFFBA1A1A)).copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth().wrapContentHeight()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isFullyPaid) "Exigences Financières Soldées" else "Reste à verser avant signature",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isFullyPaid) Color(0xFF1E3A8A) else Color(0xFFBA1A1A)
                        )
                        Text(
                            text = "Caution payée : $totalPaidCaution / ${lease.depositAmount} $currencySymbol (Reste: $remainingCaution $currencySymbol)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF225679)
                        )
                        Text(
                            text = "Loyers initiaux payés : $totalPaidRent / $totalRequiredRent $currencySymbol (Reste: $remainingRent $currencySymbol)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF225679)
                        )
                        Text(
                            text = if (totalRemaining <= 0.0) "Total soldé ! Prêt pour signature." else "Reliquat total restant : $totalRemaining $currencySymbol",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (totalRemaining <= 0.0) Color(0xFF006948) else Color(0xFFBA1A1A)
                        )
                    }
                }

                // Enregistrement d'un versement
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Enregistrer un versement financier :", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = paymentCategorySelected == "CAUTION",
                            onClick = {
                                if (!isCautionFullyPaid) {
                                    paymentCategorySelected = "CAUTION"
                                    localError = null
                                }
                            },
                            enabled = !isCautionFullyPaid,
                            label = {
                                Text(if (isCautionFullyPaid) "Caution (Soldée)" else "Caution")
                            }
                        )
                        FilterChip(
                            selected = paymentCategorySelected == "LOYER",
                            onClick = {
                                paymentCategorySelected = "LOYER"
                                localError = null
                            },
                            enabled = remainingRent > 0.0,
                            label = { Text(if (remainingRent <= 0.0) "Loyer d'avance (Soldé)" else "Loyer d'avance") }
                        )
                    }

                    com.resid.manager.ui.components.AmountTextField(
                        value = paymentAmountText,
                        onValueChange = {
                            paymentAmountText = it
                            localError = null
                        },
                        label = "Montant reçu",
                        currencySymbol = currencySymbol,
                        placeholder = "0.0",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val amount = paymentAmountText.toDoubleOrNull()
                            if (amount == null || amount <= 0.0) {
                                localError = "Veuillez saisir un montant numérique supérieur à zéro."
                                return@Button
                            }

                            if (paymentCategorySelected == "CAUTION") {
                                if (isCautionFullyPaid) {
                                    localError = "La caution est déjà intégralement réglée."
                                    return@Button
                                }
                                if (amount > remainingCaution) {
                                    localError = "Le montant saisi ($amount $currencySymbol) dépasse le solde restant de la caution ($remainingCaution $currencySymbol)."
                                    return@Button
                                }
                            } else if (paymentCategorySelected == "LOYER") {
                                if (remainingRent <= 0.0) {
                                    localError = "Le montant de loyer d'avance exigé est déjà intégralement réglé."
                                    return@Button
                                }
                                if (amount > remainingRent) {
                                    localError = "Le montant saisi ($amount $currencySymbol) dépasse le solde restant des loyers d'avance ($remainingRent $currencySymbol)."
                                    return@Button
                                }
                            }

                            localError = null
                            onRecordPayment(amount, paymentCategorySelected)
                            paymentAmountText = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006948)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Text("Enregistrer le Versement", color = Color.White)
                    }

                    val displayError = localError ?: errorMessage
                    if (displayError != null) {
                        Text(text = displayError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                HorizontalDivider()

                Button(
                    onClick = onSignContract,
                    enabled = isReadyToSign,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isReadyToSign) Color(0xFF006948) else Color.Gray
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                        Text(
                            text = if (isReadyToSign) "Signer & Valider le Contrat (Actif)" else "Signature verrouillée (Solde requis)",
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun LeaseDetailAdminActionsPreview() {
    ResidTheme {
        LeaseDetailAdminActions(
            lease = PreviewLeasesData.leasePartiallyPaid,
            matchedUnit = PreviewResidenceUnits.unitB2,
            currencySymbol = AppCurrency.DEFAULT.symbol,
            onRecordPayment = { _, _ -> },
            onSignContract = {},
            onTerminateClick = {}
        )
    }
}
