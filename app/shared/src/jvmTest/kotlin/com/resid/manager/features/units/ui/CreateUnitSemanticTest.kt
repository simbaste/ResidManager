package com.resid.manager.features.units.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.resid.manager.features.units.ui.components.CreateUnitContent
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CreateUnitSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun createUnit_validatesFieldsAndSubmitsSuccessfully() {
        var submittedName = ""
        var submittedFloor = ""
        var submittedType = ""
        var submittedRent = 0.0
        var submitted = false

        composeTestRule.setContent {
            CreateUnitContent(
                currencySymbol = "XOF",
                isLoading = false,
                errorMessage = null,
                onDismiss = {},
                onSubmit = { name, floor, type, rent, _, _, _, _ ->
                    submitted = true
                    submittedName = name
                    submittedFloor = floor
                    submittedType = type
                    submittedRent = rent
                }
            )
        }

        // 1. Enter Unit Name
        composeTestRule.onNodeWithText("Nom / Numéro d'unité *").performTextInput("Appartement B204")

        // 2. Enter Floor
        composeTestRule.onNodeWithText("Étage / Bloc *").performTextInput("2ème étage")

        // 3. Enter Type
        composeTestRule.onNodeWithText("Typologie de logement *").performTextInput("T3 Duplex")

        // 4. Enter Nominal Rent (Label is "Loyer Mensuel Principal *")
        composeTestRule.onNodeWithText("Loyer Mensuel Principal *")
            .performScrollTo()
            .performTextInput("280000")

        // 5. Click Submit Button
        composeTestRule.onNodeWithText("Créer le logement")
            .performScrollTo()
            .performClick()

        assertTrue(submitted, "onSubmit should be called when clicking Créer le logement")
        assertEquals("Appartement B204", submittedName)
        assertEquals("2ème étage", submittedFloor)
        assertEquals("T3 Duplex", submittedType)
        assertTrue(submittedRent > 0.0, "Nominal rent should be positive")
    }

    @Test
    fun createUnit_triggersDismissWhenClickingCancel() {
        var dismissed = false

        composeTestRule.setContent {
            CreateUnitContent(
                currencySymbol = "XOF",
                isLoading = false,
                errorMessage = null,
                onDismiss = { dismissed = true },
                onSubmit = { _, _, _, _, _, _, _, _ -> }
            )
        }

        composeTestRule.onNodeWithText("Annuler")
            .performScrollTo()
            .performClick()

        assertTrue(dismissed, "onDismiss should be called when clicking Annuler")
    }
}
