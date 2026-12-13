package com.resid.manager.features.leases.ui.components.wizard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.resid.manager.ui.components.AppDatePickerField
import com.resid.manager.ui.components.DatePickerMode

@Composable
fun WizardTimelineStep(
    draftStartDate: String,
    draftEndDate: String,
    onStartDateChanged: (String) -> Unit,
    onEndDateChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val computedDuration = remember(draftStartDate, draftEndDate) {
        try {
            val startParts = draftStartDate.split("-")
            val endParts = draftEndDate.split("-")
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

    val isInvalidDateRange = remember(draftStartDate, draftEndDate, computedDuration) {
        draftStartDate.isNotBlank() && draftEndDate.isNotBlank() && computedDuration <= 0
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Étape 5 : Calendrier & Durée",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppDatePickerField(
                mode = DatePickerMode.SINGLE,
                date = draftStartDate,
                onDateSelected = onStartDateChanged,
                label = "Date de début *",
                placeholder = "AAAA-MM-JJ",
                yearRange = 2020..2040,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 220.dp)
            )

            AppDatePickerField(
                mode = DatePickerMode.SINGLE,
                date = draftEndDate,
                onDateSelected = onEndDateChanged,
                label = "Date de fin *",
                placeholder = "AAAA-MM-JJ",
                yearRange = 2020..2040,
                isError = isInvalidDateRange,
                errorMessage = if (isInvalidDateRange) "La date de fin doit être postérieure à la date de début" else null,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 220.dp)
            )
        }

        if (computedDuration > 0) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Text(
                    text = "Durée calculée du contrat : $computedDuration mois",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
