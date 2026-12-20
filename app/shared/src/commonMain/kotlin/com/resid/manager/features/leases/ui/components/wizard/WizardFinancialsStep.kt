package com.resid.manager.features.leases.ui.components.wizard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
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
            val remainingToPay = totalRequiredToPay - acompteVal

            val (probadgeBg, probadgeColor, probadgeText) = when {
                acompteVal <= 0.0 -> Triple(Color(0xFFFDE8E8), Color(0xFFBA1A1A), "[État cible : (Attente de paiement)]")
                acompteVal < totalRequiredToPay -> Triple(Color(0xFFFEF3C7), Color(0xFFD97706), "[État cible : (Paiement Partiel)]")
                else -> Triple(Color(0xFFE0E7FF), Color(0xFF1E3A8A), "[État cible : (Solder / Prêt à signer)]")
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.padding(top = 8.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Calculateur de Cycle de Vie :", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = probadgeBg),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, probadgeColor.copy(alpha = 0.2f))
                        ) {
                            Text(text = probadgeText, style = MaterialTheme.typography.bodySmall, color = probadgeColor, modifier = Modifier.padding(6.dp))
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Loyer mensuel :", style = MaterialTheme.typography.bodyMedium)
                        Text("$rent $currencySymbol", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Charges fixes d'entretien :", style = MaterialTheme.typography.bodyMedium)
                        Text("$charges $currencySymbol", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Dépôt de garantie (Caution) :", style = MaterialTheme.typography.bodyMedium)
                        Text("$deposit $currencySymbol", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (!isAnnual) "Premier loyer échu (1 mois) :" else "Versement d'avance échu ($months mois) :",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text("$firstRent $currencySymbol", style = MaterialTheme.typography.bodyMedium)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL REQUIS (Caution + Loyers) :", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("$totalRequiredToPay $currencySymbol", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Acompte versé :", style = MaterialTheme.typography.bodyMedium)
                        Text("$acompteVal $currencySymbol", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("RESTE À PAYER :", style = MaterialTheme.typography.titleMedium, color = if (remainingToPay > 0.0) Color(0xFFBA1A1A) else Color(0xFF006948))
                        Text("${if (remainingToPay > 0.0) remainingToPay else 0.0} $currencySymbol", style = MaterialTheme.typography.titleMedium, color = if (remainingToPay > 0.0) Color(0xFFBA1A1A) else Color(0xFF006948))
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
