package com.resid.manager.features.leases.ui.components.wizard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resid.manager.dto.AppCurrency
import com.resid.manager.dto.ResidenceUnitDto
import com.resid.manager.helpers.PreviewResidenceUnits
import com.resid.manager.ui.components.AmountTextField
import com.resid.manager.ui.components.AppTextField
import com.resid.manager.ui.theme.ResidTheme

@Composable
fun WizardFinancialsStep(
    modifier: Modifier = Modifier,
    selectedResidenceUnit: ResidenceUnitDto?,
    draftDepositAmount: String,
    draftPaymentFrequency: String,
    draftAdvanceMonths: String,
    draftAdvancePaymentAmount: String,
    draftPaymentMethod: String,
    currencySymbol: String = AppCurrency.DEFAULT.symbol,
    onDepositAmountChanged: (String) -> Unit,
    onPaymentFrequencyChanged: (String) -> Unit,
    onAdvanceMonthsChanged: (String) -> Unit,
    onAdvancePaymentAmountChanged: (String) -> Unit,
    onPaymentMethodChanged: (String) -> Unit,
) {
    val isAnnual = draftPaymentFrequency == "ANNUAL"
    val focusManager = LocalFocusManager.current

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Étape 4 : Conditions Financières", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

        AmountTextField(
            value = draftDepositAmount,
            onValueChange = onDepositAmountChanged,
            label = "Montant du dépôt de garantie (Caution) *",
            currencySymbol = currencySymbol,
            placeholder = "0.0",
            isError = (draftDepositAmount.toDoubleOrNull() ?: 0.0) < 0.0,
            imeAction = if (isAnnual) ImeAction.Next else ImeAction.Next,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Fréquence de paiement :")
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { onPaymentFrequencyChanged("MONTHLY") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (draftPaymentFrequency == "MONTHLY") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f),
                    contentColor = if (draftPaymentFrequency == "MONTHLY") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(.6f)
                ),
            ) {
                Text("Mensuelle")
            }
            Button(
                onClick = { onPaymentFrequencyChanged("ANNUAL") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (draftPaymentFrequency == "ANNUAL") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f),
                    contentColor = if (draftPaymentFrequency == "ANNUAL") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .6f)
                ),
            ) {
                Text("Annuelle")
            }
        }

        if (isAnnual) {
            AppTextField(
                value = draftAdvanceMonths,
                onValueChange = onAdvanceMonthsChanged,
                label = "Nombre de mois d'avance payés (Défaut : 12) *",
                placeholder = "12",
                isError = (draftAdvanceMonths.toIntOrNull() ?: 0) <= 0,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        val deposit = draftDepositAmount.toDoubleOrNull() ?: 0.0
        val acompteVal = draftAdvancePaymentAmount.toDoubleOrNull() ?: 0.0

        val rent = selectedResidenceUnit?.nominalRent ?: 0.0
        val charges = selectedResidenceUnit?.serviceCharges ?: 0.0
        val months = if (isAnnual) (draftAdvanceMonths.toIntOrNull() ?: 12) else 1
        val firstRent = months * (rent + charges)
        val totalRequiredToPay = deposit + firstRent

        val isAdvanceExceedingTotal = selectedResidenceUnit != null && totalRequiredToPay > 0.0 && acompteVal > totalRequiredToPay
        val isAdvanceNegative = (draftAdvancePaymentAmount.toDoubleOrNull() ?: 0.0) < 0.0

        AmountTextField(
            value = draftAdvancePaymentAmount,
            onValueChange = onAdvancePaymentAmountChanged,
            label = "Montant de l'acompte immédiat versé ($currencySymbol)",
            currencySymbol = currencySymbol,
            placeholder = "0.0",
            isError = isAdvanceNegative || isAdvanceExceedingTotal,
            errorMessage = when {
                isAdvanceNegative -> "Le montant de l'acompte ne peut pas être négatif."
                isAdvanceExceedingTotal -> "L'acompte ne peut pas excéder le montant total requis ($totalRequiredToPay $currencySymbol)."
                else -> null
            },
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus() },
            modifier = Modifier.fillMaxWidth()
        )

        if (acompteVal > 0.0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Mode de paiement de l'acompte :", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onPaymentMethodChanged("CASH") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (draftPaymentMethod == "CASH") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f),
                        contentColor = if (draftPaymentMethod == "CASH") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .6f)
                    )
                ) {
                    Text("Espèces")
                }
                Button(
                    onClick = { onPaymentMethodChanged("TRANSFER") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (draftPaymentMethod == "TRANSFER") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f),
                        contentColor = if (draftPaymentMethod == "TRANSFER") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .6f)
                    )
                ) {
                    Text("Virement")
                }
                Button(
                    onClick = { onPaymentMethodChanged("MOBILE") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (draftPaymentMethod == "MOBILE") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f),
                        contentColor = if (draftPaymentMethod == "MOBILE") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .6f)
                    )
                ) {
                    Text("Mobile Money")
                }
            }
        }

        if (selectedResidenceUnit != null) {
            val remainingToPay = (totalRequiredToPay - acompteVal).coerceAtLeast(0.0)

            val (badgeBg, badgeColor, badgeText) = when {
                acompteVal <= 0.0 -> Triple(Color(0xFFFDE8E8), Color(0xFFBA1A1A), "Attente de paiement")
                acompteVal < totalRequiredToPay -> Triple(Color(0xFFFEF3C7), Color(0xFFD97706), "Paiement Partiel")
                else -> Triple(Color(0xFFE0E7FF), Color(0xFF1E3A8A), "Solder / Prêt à signer")
            }

            fun formatEuro(amount: Double): String {
                val absAmount = kotlin.math.abs(amount)
                val integerPart = absAmount.toLong()
                val decimalPart = ((absAmount - integerPart) * 100).toLong()
                val intStr = integerPart.toString()
                val formattedInt = buildString {
                    if (amount < 0) append('-')
                    val length = intStr.length
                    for (i in 0 until length) {
                        append(intStr[i])
                        val remaining = length - 1 - i
                        if (remaining > 0 && remaining % 3 == 0) append('\u00A0') // Espace insécable
                    }
                }
                val decStr = decimalPart.toString().padStart(2, '0')
                return "$formattedInt,$decStr\u00A0$currencySymbol" // Devise insécable
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                val cardWidth = maxWidth
                val isVeryCompact = cardWidth < 360.dp
                val isCompact = cardWidth < 420.dp

                // Adaptive typography sizing
                val headerTitleSize = if (isVeryCompact) 14.sp else 16.sp
                val detailLabelSize = if (isVeryCompact) 12.sp else 14.sp
                val detailValueSize = if (isVeryCompact) 12.sp else 14.sp
                val totalLabelSize = if (isVeryCompact) 14.sp else 16.sp
                val totalValueSize = if (isVeryCompact) 17.sp else 20.sp
                val remainingLabelSize = if (isVeryCompact) 12.sp else 14.sp
                val remainingValueSize = if (isVeryCompact) 16.sp else 20.sp
                val cardPadding = if (isVeryCompact) 12.dp else 16.dp

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(cardPadding),
                        verticalArrangement = Arrangement.spacedBy(if (isVeryCompact) 10.dp else 12.dp)
                    ) {
                        // Header: Title with table chart icon
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TableChart,
                                contentDescription = null,
                                tint = Color(0xFF006948),
                                modifier = Modifier.size(if (isVeryCompact) 16.dp else 18.dp)
                            )
                            Text(
                                text = "Calculateur de Cycle de Vie",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = headerTitleSize),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF006948)
                            )
                        }

                        // Target state row with pill badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "État cible du bail",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = detailLabelSize),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = badgeBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = if (isVeryCompact) 8.dp else 10.dp,
                                        vertical = if (isVeryCompact) 3.dp else 4.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(badgeColor)
                                    )
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = if (isVeryCompact) 10.sp else 11.sp
                                        ),
                                        fontWeight = FontWeight.SemiBold,
                                        color = badgeColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                        // Detail rows with guaranteed non-overlapping flexible layouts
                        @Composable
                        fun DetailRow(label: String, value: String) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = detailLabelSize),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f, fill = false),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = detailValueSize),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        DetailRow("Loyer mensuel :", formatEuro(rent))
                        DetailRow("Charges fixes d'entretien :", formatEuro(charges))
                        DetailRow("Dépôt de garantie (Caution) :", formatEuro(deposit))
                        DetailRow(
                            if (!isAnnual) "Premier loyer échu (1 mois) :" else "Versement d'avance échu ($months mois) :",
                            formatEuro(firstRent)
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                        // Total requis
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = "Total requis",
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = totalLabelSize),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Caution + 1er loyer",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = if (isVeryCompact) 10.sp else 12.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatEuro(totalRequiredToPay),
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = totalValueSize),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        // Acompte versé
                        DetailRow("Acompte versé", formatEuro(acompteVal))

                        // Encadré Reste à payer
                        val remainingBg = if (remainingToPay > 0.0) Color(0xFFFDE8E8) else Color(0xFFE8F5E9)
                        val remainingTextColor = if (remainingToPay > 0.0) Color(0xFFBA1A1A) else Color(0xFF006948)

                        Surface(
                            color = remainingBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, remainingTextColor.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = if (isVeryCompact) 12.dp else 16.dp,
                                        vertical = if (isVeryCompact) 10.dp else 14.dp
                                    ),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RESTE À PAYER",
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = remainingLabelSize),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f, fill = false),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatEuro(remainingToPay),
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = remainingValueSize),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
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
fun WizardFinancialsStepPreview() {
    ResidTheme {
        WizardFinancialsStep(
            selectedResidenceUnit = PreviewResidenceUnits.unitB2,
            draftDepositAmount = "0.0",
            draftPaymentFrequency = "MONTHLY",
            draftAdvanceMonths = "12",
            draftAdvancePaymentAmount = "0.0",
            draftPaymentMethod = "CASH",
            onDepositAmountChanged = {},
            onPaymentFrequencyChanged = {},
            onAdvanceMonthsChanged = {},
            onAdvancePaymentAmountChanged = {},
            onPaymentMethodChanged = {}
        )
    }
}
