package com.resid.manager.features.leases.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.resid.manager.features.leases.ui.components.wizard.TimelinePreset
import com.resid.manager.features.leases.ui.components.wizard.WizardTimelineStep
import com.resid.manager.features.leases.ui.components.wizard.calculateEndDateForPreset
import com.resid.manager.features.leases.ui.components.wizard.detectPresetFromDates
import com.resid.manager.features.leases.ui.components.wizard.formatDurationLabel
import com.resid.manager.features.leases.ui.components.wizard.formatIsoToDisplayDate
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WizardTimelineStepSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testPresetDateCalculations() {
        val start = "2027-01-01"

        // 1 month
        assertEquals("2027-01-31", calculateEndDateForPreset(start, TimelinePreset.ONE_MONTH))

        // 3 months
        assertEquals("2027-03-31", calculateEndDateForPreset(start, TimelinePreset.THREE_MONTHS))

        // 1 year
        assertEquals("2027-12-31", calculateEndDateForPreset(start, TimelinePreset.ONE_YEAR))

        // 3 years
        assertEquals("2029-12-31", calculateEndDateForPreset(start, TimelinePreset.THREE_YEARS))

        // Custom
        assertNull(calculateEndDateForPreset(start, TimelinePreset.CUSTOM))
    }

    @Test
    fun testDetectPresetAndFormatLabels() {
        val start = "2027-01-01"
        val end1Year = "2027-12-31"
        assertEquals(TimelinePreset.ONE_YEAR, detectPresetFromDates(start, end1Year))
        assertEquals("1 an", formatDurationLabel(start, end1Year))
        assertEquals("01/01/2027", formatIsoToDisplayDate(start))
        assertEquals("31/12/2027", formatIsoToDisplayDate(end1Year))

        val endCustom = "2027-06-15"
        assertEquals(TimelinePreset.CUSTOM, detectPresetFromDates(start, endCustom))
    }

    @Test
    fun testWizardTimelineStepUIInteractions() {
        var start = "2027-01-01"
        var end = "2027-12-31"

        composeTestRule.setContent {
            WizardTimelineStep(
                draftStartDate = start,
                draftEndDate = end,
                onStartDateChanged = { start = it },
                onEndDateChanged = { end = it }
            )
        }

        // Verify header and subtitle
        composeTestRule.onNodeWithText("Étape 5 : Calendrier & Durée").assertExists()
        composeTestRule.onNodeWithText("Saisissez la date de début puis sélectionnez une durée", substring = true).assertExists()

        // Verify labels
        composeTestRule.onNodeWithText("Date de début *").assertExists()
        composeTestRule.onNodeWithText("Date de fin *").assertExists()

        // Verify duration selector and Auto Calculated badge
        composeTestRule.onNodeWithText("Durée du contrat").assertExists()
        composeTestRule.onNodeWithText("Calculée auto").assertExists()

        // Click on "3 mois" chip
        composeTestRule.onNodeWithText("3 mois").performClick()
        assertEquals("2027-03-31", end)

        // Click on "Personnalisée" chip
        composeTestRule.onNodeWithText("Personnalisée").performClick()
    }
}
