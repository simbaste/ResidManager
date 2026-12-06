package com.resid.manager.features.residences.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.resid.manager.features.residences.ui.components.CreateResidenceContent
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CreateResidenceSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun createResidence_fillsFieldsAndSubmitsSuccessfully() {
        var submittedName = ""
        var submittedAddress = ""
        var submittedCurrency = ""
        var submittedKWhPrice = 0.0
        var submitted = false

        composeTestRule.setContent {
            CreateResidenceContent(
                isLoading = false,
                errorMessage = null,
                onDismiss = {},
                onSubmit = { name, address, currency, kWh, _ ->
                    submitted = true
                    submittedName = name
                    submittedAddress = address
                    submittedCurrency = currency
                    submittedKWhPrice = kWh
                }
            )
        }

        // 1. Enter residence name
        composeTestRule.onNodeWithText("Nom de la résidence *").performTextInput("Résidence Émeraude")

        // 2. Enter address (Label is "Adresse *")
        composeTestRule.onNodeWithText("Adresse *").performTextInput("Abidjan, Cocody Riviera")

        // 3. Click Submit Button (Text is "Créer")
        composeTestRule.onNodeWithText("Créer")
            .performScrollTo()
            .performClick()

        assertTrue(submitted, "onSubmit should be called when clicking Créer")
        assertEquals("Résidence Émeraude", submittedName)
        assertEquals("Abidjan, Cocody Riviera", submittedAddress)
        assertEquals("XOF", submittedCurrency)
        assertTrue(submittedKWhPrice > 0, "kWh price should be positive")
    }

    @Test
    fun createResidence_triggersDismissWhenClickingCancel() {
        var dismissed = false

        composeTestRule.setContent {
            CreateResidenceContent(
                isLoading = false,
                errorMessage = null,
                onDismiss = { dismissed = true },
                onSubmit = { _, _, _, _, _ -> }
            )
        }

        composeTestRule.onNodeWithText("Annuler")
            .performScrollTo()
            .performClick()

        assertTrue(dismissed, "onDismiss should be called when clicking Annuler")
    }
}
