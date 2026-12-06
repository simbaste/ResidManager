package com.resid.manager.features.finances.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.resid.manager.features.finances.ui.components.QuickExpenseForm
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

class QuickExpenseFormSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun quickExpenseForm_rendersAndTriggersSubmitWhenAuthorized() {
        var submitted = false

        composeTestRule.setContent {
            QuickExpenseForm(
                isAuthorized = true,
                formCategory = "Maintenance",
                formAmountText = "15000",
                formDescription = "Réparation serrure",
                formDate = "2025-01-15",
                isSubmittingExpense = false,
                formError = null,
                formSuccess = false,
                currencySymbol = "XOF",
                onCategoryChanged = {},
                onAmountChanged = {},
                onDescriptionChanged = {},
                onDateChanged = {},
                onSubmit = { submitted = true }
            )
        }

        // Verify Title and Button
        composeTestRule.onNodeWithText("Saisie d'Opération").assertExists()

        // Submit form (Button label is "Enregistrer")
        composeTestRule.onNodeWithText("Enregistrer").performClick()
        assertTrue(submitted, "onSubmit should be called when clicking Enregistrer")
    }

    @Test
    fun quickExpenseForm_displaysDisabledMessageWhenNotAuthorized() {
        composeTestRule.setContent {
            QuickExpenseForm(
                isAuthorized = false,
                formCategory = "Maintenance",
                formAmountText = "",
                formDescription = "",
                formDate = "",
                isSubmittingExpense = false,
                formError = null,
                formSuccess = false,
                currencySymbol = "XOF",
                onCategoryChanged = {},
                onAmountChanged = {},
                onDescriptionChanged = {},
                onDateChanged = {},
                onSubmit = {}
            )
        }

        // Verify warning for unauthorized user
        composeTestRule.onNodeWithText("Accès réservé aux administrateurs.")
            .assertExists()
    }
}
