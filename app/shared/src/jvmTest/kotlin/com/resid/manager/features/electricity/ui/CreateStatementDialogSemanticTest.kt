package com.resid.manager.features.electricity.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.resid.manager.features.electricity.ui.components.CreateStatementDialog
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

class CreateStatementDialogSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun createStatementDialog_displaysTitleAndTriggersDismiss() {
        var dismissed = false

        composeTestRule.setContent {
            CreateStatementDialog(
                residenceUnits = emptyList(),
                formPreviousIndex = 120.0,
                isLoadingPreviousIndex = false,
                errorMessage = null,
                defaultKWhPrice = 130.0,
                currencySymbol = "XOF",
                onSelectUnitForPreviousIndex = {},
                onDismiss = { dismissed = true },
                onSubmit = { _, _, _, _, _ -> }
            )
        }

        // Verify Dialog Title
        composeTestRule.onNodeWithText("Enregistrer un Relevé d'Électricité").assertExists()

        // Click Annuler
        composeTestRule.onNodeWithText("Annuler").performClick()
        assertTrue(dismissed, "onDismiss should be called when clicking Annuler")
    }

    @Test
    fun createStatementDialog_displaysErrorMessageWhenPassed() {
        composeTestRule.setContent {
            CreateStatementDialog(
                residenceUnits = emptyList(),
                formPreviousIndex = null,
                isLoadingPreviousIndex = false,
                errorMessage = "Le nouvel index ne peut pas être inférieur à l'ancien",
                defaultKWhPrice = 130.0,
                currencySymbol = "XOF",
                onSelectUnitForPreviousIndex = {},
                onDismiss = {},
                onSubmit = { _, _, _, _, _ -> }
            )
        }

        composeTestRule.onNodeWithText("Le nouvel index ne peut pas être inférieur à l'ancien").assertExists()
    }
}
