package com.resid.manager.features.leases.ui.components.wizard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.resid.manager.ui.components.AppDatePickerField
import com.resid.manager.ui.components.DatePickerMode
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

enum class TimelinePreset(val label: String) {
    ONE_MONTH("1 mois"),
    THREE_MONTHS("3 mois"),
    ONE_YEAR("1 an"),
    THREE_YEARS("3 ans"),
    CUSTOM("Personnalisée")
}

fun calculateEndDateForPreset(startDateIso: String, preset: TimelinePreset): String? {
    return try {
        val start = LocalDate.parse(startDateIso)
        val end = when (preset) {
            TimelinePreset.ONE_MONTH -> start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
            TimelinePreset.THREE_MONTHS -> start.plus(3, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
            TimelinePreset.ONE_YEAR -> start.plus(1, DateTimeUnit.YEAR).minus(1, DateTimeUnit.DAY)
            TimelinePreset.THREE_YEARS -> start.plus(3, DateTimeUnit.YEAR).minus(1, DateTimeUnit.DAY)
            TimelinePreset.CUSTOM -> return null
        }
        end.toString()
    } catch (_: Exception) {
        null
    }
}

fun detectPresetFromDates(startDateIso: String, endDateIso: String): TimelinePreset? {
    if (startDateIso.isBlank() || endDateIso.isBlank()) return null
    for (preset in listOf(TimelinePreset.ONE_MONTH, TimelinePreset.THREE_MONTHS, TimelinePreset.ONE_YEAR, TimelinePreset.THREE_YEARS)) {
        val calculated = calculateEndDateForPreset(startDateIso, preset)
        if (calculated == endDateIso) return preset
    }
    return TimelinePreset.CUSTOM
}

fun formatIsoToDisplayDate(isoDate: String): String {
    return try {
        val parts = isoDate.split("-")
        if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else isoDate
    } catch (_: Exception) {
        isoDate
    }
}

fun formatDurationLabel(draftStartDate: String, draftEndDate: String): String {
    val detected = detectPresetFromDates(draftStartDate, draftEndDate)
    if (detected != null && detected != TimelinePreset.CUSTOM) {
        return detected.label
    }
    return try {
        val start = LocalDate.parse(draftStartDate)
        val end = LocalDate.parse(draftEndDate)
        val startYear = start.year
        val startMonth = start.monthNumber
        val endYear = end.year
        val endMonth = end.monthNumber
        val totalMonths = (endYear - startYear) * 12 + (endMonth - startMonth)
        if (totalMonths >= 12 && totalMonths % 12 == 0) {
            val years = totalMonths / 12
            "$years ${if (years > 1) "ans" else "an"}"
        } else if (totalMonths > 0) {
            "$totalMonths mois"
        } else {
            "Durée personnalisée"
        }
    } catch (_: Exception) {
        "Durée personnalisée"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WizardTimelineStep(
    draftStartDate: String,
    draftEndDate: String,
    onStartDateChanged: (String) -> Unit,
    onEndDateChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPreset by remember {
        mutableStateOf(detectPresetFromDates(draftStartDate, draftEndDate) ?: TimelinePreset.ONE_YEAR)
    }

    var isAutoCalculated by remember {
        mutableStateOf(selectedPreset != TimelinePreset.CUSTOM && draftEndDate.isNotBlank())
    }

    // Auto-update end date when start date changes while a preset is active
    LaunchedEffect(draftStartDate) {
        if (draftStartDate.isNotBlank() && selectedPreset != TimelinePreset.CUSTOM) {
            val calculated = calculateEndDateForPreset(draftStartDate, selectedPreset)
            if (calculated != null && calculated != draftEndDate) {
                onEndDateChanged(calculated)
                isAutoCalculated = true
            }
        }
    }

    val isInvalidDateRange = remember(draftStartDate, draftEndDate) {
        try {
            if (draftStartDate.isNotBlank() && draftEndDate.isNotBlank()) {
                val start = LocalDate.parse(draftStartDate)
                val end = LocalDate.parse(draftEndDate)
                end <= start
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    val primaryGreen = Color(0xFF006948)
    val lightGreenBg = Color(0xFFE8F5E9)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Header & Subtitle
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Étape 5 : Calendrier & Durée",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Saisissez la date de début puis sélectionnez une durée pour calculer automatiquement l'échéance, ou choisissez une date personnalisée.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 2. Date input fields
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Start Date
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 220.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Date de début *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AppDatePickerField(
                    mode = DatePickerMode.SINGLE,
                    date = draftStartDate,
                    onDateSelected = { newStartDate ->
                        onStartDateChanged(newStartDate)
                        if (selectedPreset != TimelinePreset.CUSTOM) {
                            val newEnd = calculateEndDateForPreset(newStartDate, selectedPreset)
                            if (newEnd != null) {
                                onEndDateChanged(newEnd)
                                isAutoCalculated = true
                            }
                        }
                    },
                    placeholder = "AAAA-MM-JJ",
                    yearRange = 2020..2040,
                    showInternalLabel = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // End Date
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 220.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Date de fin *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isAutoCalculated && selectedPreset != TimelinePreset.CUSTOM && draftEndDate.isNotBlank()) {
                        Surface(
                            color = primaryGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, primaryGreen.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = primaryGreen,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Calculée auto",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = primaryGreen
                                )
                            }
                        }
                    }
                }

                val autoColors = if (isAutoCalculated && selectedPreset != TimelinePreset.CUSTOM && !isInvalidDateRange) {
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryGreen,
                        unfocusedBorderColor = primaryGreen.copy(alpha = 0.5f),
                        focusedContainerColor = primaryGreen.copy(alpha = 0.04f),
                        unfocusedContainerColor = primaryGreen.copy(alpha = 0.02f)
                    )
                } else null

                AppDatePickerField(
                    mode = DatePickerMode.SINGLE,
                    date = draftEndDate,
                    onDateSelected = { newEndDate ->
                        onEndDateChanged(newEndDate)
                        selectedPreset = TimelinePreset.CUSTOM
                        isAutoCalculated = false
                    },
                    placeholder = "AAAA-MM-JJ",
                    yearRange = 2020..2040,
                    showInternalLabel = false,
                    isError = isInvalidDateRange,
                    errorMessage = if (isInvalidDateRange) "La date de fin doit être postérieure à la date de début" else null,
                    colors = autoColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 3. Lease Duration Selector ("Durée du contrat")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Durée du contrat",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimelinePreset.entries.forEach { preset ->
                    val isSelected = selectedPreset == preset
                    val isPresetDisabled = draftStartDate.isBlank() && preset != TimelinePreset.CUSTOM

                    val chipShape = RoundedCornerShape(10.dp)
                    val chipBorderColor = when {
                        isSelected -> primaryGreen
                        isPresetDisabled -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    }
                    val chipBgColor = when {
                        isSelected -> primaryGreen.copy(alpha = 0.15f)
                        isPresetDisabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }
                    val chipTextColor = when {
                        isSelected -> primaryGreen
                        isPresetDisabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Box(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(chipBgColor)
                            .border(1.dp, chipBorderColor, chipShape)
                            .clickable(enabled = !isPresetDisabled) {
                                selectedPreset = preset
                                if (preset == TimelinePreset.CUSTOM) {
                                    isAutoCalculated = false
                                } else if (draftStartDate.isNotBlank()) {
                                    val newEnd = calculateEndDateForPreset(draftStartDate, preset)
                                    if (newEnd != null) {
                                        onEndDateChanged(newEnd)
                                        isAutoCalculated = true
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSelected && preset != TimelinePreset.CUSTOM) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = primaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else if (preset == TimelinePreset.CUSTOM) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = chipTextColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = chipTextColor
                            )
                        }
                    }
                }
            }
        }
    }
}
