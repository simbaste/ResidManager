package com.resid.manager.features.leases.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.resid.manager.features.leases.ui.components.wizard.WizardFinancialsStep
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class WizardFinancialsStepSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun wizardFinancialsStep_updatesFinancialValues() {
        var deposit = ""
        var advanceMonths = "1"
        var paymentFrequency = "MONTHLY"

        composeTestRule.setContent {
            WizardFinancialsStep(
                selectedResidenceUnit = null,
                draftDepositAmount = deposit,
                draftPaymentFrequency = paymentFrequency,
                draftAdvanceMonths = advanceMonths,
                draftAdvancePaymentAmount = "0",
                draftPaymentMethod = "CASH",
                currencySymbol = "FCFA",
                onDepositAmountChanged = { deposit = it },
                onPaymentFrequencyChanged = { paymentFrequency = it },
                onAdvanceMonthsChanged = { advanceMonths = it },
                onAdvancePaymentAmountChanged = {},
                onPaymentMethodChanged = {}
            )
        }

        // 1. Verify Step header is visible
        composeTestRule.onNodeWithText("Étape 4 : Conditions Financières").assertExists()

        // 2. Select Annual frequency (Button label is "Annuelle")
        composeTestRule.onNodeWithText("Annuelle").performClick()
        assertEquals("ANNUAL", paymentFrequency)
    }

    @Test
    fun wizardFinancialsStep_showsErrorWhenAdvanceExceedsTotal() {
        val unit = com.resid.manager.helpers.PreviewResidenceUnits.unitB2

        composeTestRule.setContent {
            WizardFinancialsStep(
                selectedResidenceUnit = unit,
                draftDepositAmount = "1500.0",
                draftPaymentFrequency = "MONTHLY",
                draftAdvanceMonths = "1",
                draftAdvancePaymentAmount = "500000.0",
                draftPaymentMethod = "CASH",
                currencySymbol = "€",
                onDepositAmountChanged = {},
                onPaymentFrequencyChanged = {},
                onAdvanceMonthsChanged = {},
                onAdvancePaymentAmountChanged = {},
                onPaymentMethodChanged = {}
            )
        }

        // Verify error message is displayed
        composeTestRule.onNodeWithText("L'acompte ne peut pas excéder le montant total requis", substring = true).assertExists()
    }

    @Test
    fun wizardFinancialsStep_rendersLifeCycleCalculatorCardWithTargetState() {
        val unit = com.resid.manager.helpers.PreviewResidenceUnits.unitB2

        composeTestRule.setContent {
            WizardFinancialsStep(
                selectedResidenceUnit = unit,
                draftDepositAmount = "1500.0",
                draftPaymentFrequency = "MONTHLY",
                draftAdvanceMonths = "1",
                draftAdvancePaymentAmount = "0.0",
                draftPaymentMethod = "CASH",
                currencySymbol = "€",
                onDepositAmountChanged = {},
                onPaymentFrequencyChanged = {},
                onAdvanceMonthsChanged = {},
                onAdvancePaymentAmountChanged = {},
                onPaymentMethodChanged = {}
            )
        }

        // Verify modern Card elements from mobile mockup
        composeTestRule.onNodeWithText("Calculateur de Cycle de Vie").assertExists()
        composeTestRule.onNodeWithText("État cible du bail").assertExists()
        composeTestRule.onNodeWithText("Attente de paiement").assertExists()
        composeTestRule.onNodeWithText("Total requis").assertExists()
        composeTestRule.onNodeWithText("Caution + 1er loyer").assertExists()
        composeTestRule.onNodeWithText("RESTE À PAYER").assertExists()
    }
}
