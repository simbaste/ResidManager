package com.resid.manager.features.auth.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.resid.manager.features.auth.ui.components.login.LoginForm
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LoginFormSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginForm_updatesFieldsAndTriggersSubmit() {
        var submittedEmail = ""
        var submittedPassword = ""
        var submitted = false

        composeTestRule.setContent {
            var email by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }

            LoginForm(
                email = email,
                password = password,
                passwordVisible = false,
                rememberMe = true,
                isLoading = false,
                errorMessage = null,
                onEmailChanged = { email = it },
                onPasswordChanged = { password = it },
                onTogglePasswordVisibility = {},
                onSubmit = {
                    submitted = true
                    submittedEmail = email
                    submittedPassword = password
                },
                onForgotPasswordClick = {}
            )
        }

        // 1. Enter email (placeholder nom@residence.fr)
        composeTestRule.onNodeWithText("nom@residence.fr").performTextInput("test@residmanager.com")

        // 2. Enter password (placeholder ••••••••••••)
        composeTestRule.onNodeWithText("••••••••••••").performTextInput("Password123!")

        // 3. Click Login Button
        composeTestRule.onNodeWithText("Se connecter").performClick()

        assertTrue(submitted, "onSubmit should be called when clicking Se connecter")
        assertEquals("test@residmanager.com", submittedEmail)
        assertEquals("Password123!", submittedPassword)
    }

    @Test
    fun loginForm_displaysErrorMessageWhenPresent() {
        composeTestRule.setContent {
            LoginForm(
                email = "",
                password = "",
                passwordVisible = false,
                rememberMe = true,
                isLoading = false,
                errorMessage = "Identifiants incorrects",
                onEmailChanged = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onSubmit = {},
                onForgotPasswordClick = {}
            )
        }

        composeTestRule.onNodeWithText("Identifiants incorrects").assertExists()
    }
}
