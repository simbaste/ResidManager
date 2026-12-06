package com.resid.manager.features.auth.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.resid.manager.features.auth.mvi.AuthIntent
import com.resid.manager.features.auth.mvi.AuthUiState
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

class RegisterScreenSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun registerScreen_displaysErrorMessageWhenPresent() {
        composeTestRule.setContent {
            RegisterContent(
                uiState = AuthUiState(
                    errorMessage = "Cet email est déjà enregistré."
                ),
                onIntent = {},
                onNavigateToLogin = {}
            )
        }

        composeTestRule.onNodeWithText("Cet email est déjà enregistré.").assertExists()
    }

    @Test
    fun registerScreen_navigatesToLoginWhenClickingLoginLink() {
        var loginNavigated = false

        composeTestRule.setContent {
            RegisterContent(
                uiState = AuthUiState(),
                onIntent = {},
                onNavigateToLogin = { loginNavigated = true }
            )
        }

        // Le lien "Se connecter" est en bas d'un écran scrollable
        composeTestRule.onNodeWithText("Se connecter")
            .performScrollTo()
            .performClick()

        assertTrue(loginNavigated, "Should navigate to login screen when clicking Se connecter")
    }

    @Test
    fun registerScreen_emitsSubmitRegisterIntent() {
        var submitted = false

        composeTestRule.setContent {
            RegisterContent(
                uiState = AuthUiState(
                    firstName = "Jean",
                    lastName = "Kouassi",
                    email = "jean.kouassi@example.com",
                    passwordPlain = "Password123!"
                ),
                onIntent = { intent ->
                    if (intent is AuthIntent.SubmitRegister) {
                        submitted = true
                    }
                },
                onNavigateToLogin = {}
            )
        }

        // Le bouton "Créer mon compte" est dans la carte scrollable
        composeTestRule.onNodeWithText("Créer mon compte")
            .performScrollTo()
            .performClick()

        assertTrue(submitted, "SubmitRegister intent should be emitted when clicking Créer mon compte")
    }
}
