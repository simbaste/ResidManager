package com.resid.manager.visual

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.resid.manager.features.auth.mvi.AuthUiState
import com.resid.manager.features.auth.ui.LoginContent
import com.resid.manager.features.auth.ui.RegisterContent
import com.resid.manager.features.electricity.ui.components.CreateStatementDialog
import com.resid.manager.features.finances.ui.components.QuickExpenseForm
import com.resid.manager.features.leases.ui.components.wizard.WizardFinancialsStep
import com.resid.manager.features.members.ui.components.InviteMemberDialog
import com.resid.manager.features.residences.ui.components.CreateResidenceContent
import com.resid.manager.features.units.ui.components.CreateUnitContent
import com.resid.manager.ui.theme.ResidTheme
import org.junit.Rule
import org.junit.Test

class VisualScreenshotsShowcaseTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun capture_01_LoginScreen() {
        composeTestRule.setContent {
            ResidTheme(darkTheme = true) {
                Box(modifier = Modifier.size(1024.dp, 768.dp)) {
                    LoginContent(
                        uiState = AuthUiState(
                            email = "contact@residmanager.com",
                            passwordPlain = "Password123!"
                        ),
                        onIntent = {},
                        onNavigateToRegister = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        VisualScreenshotHelper.saveScreenshot(composeTestRule.onRoot(), "01_login_screen")
    }

    @Test
    fun capture_02_RegisterScreen() {
        composeTestRule.setContent {
            ResidTheme(darkTheme = true) {
                Box(modifier = Modifier.size(1024.dp, 800.dp)) {
                    RegisterContent(
                        uiState = AuthUiState(
                            firstName = "Awa",
                            lastName = "Koné",
                            email = "awa.kone@example.com",
                            phone = "+22507080910"
                        ),
                        onIntent = {},
                        onNavigateToLogin = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        VisualScreenshotHelper.saveScreenshot(composeTestRule.onRoot(), "02_register_screen")
    }

    @Test
    fun capture_03_CreateResidenceDialog() {
        composeTestRule.setContent {
            ResidTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.size(600.dp, 650.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CreateResidenceContent(
                        isLoading = false,
                        errorMessage = null,
                        onDismiss = {},
                        onSubmit = { _, _, _, _, _ -> }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        VisualScreenshotHelper.saveScreenshot(composeTestRule.onRoot(), "03_create_residence_dialog")
    }

    @Test
    fun capture_04_CreateUnitDialog() {
        composeTestRule.setContent {
            ResidTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.size(600.dp, 700.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CreateUnitContent(
                        currencySymbol = "FCFA",
                        isLoading = false,
                        errorMessage = null,
                        onDismiss = {},
                        onSubmit = { _, _, _, _, _, _, _, _ -> }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        VisualScreenshotHelper.saveScreenshot(composeTestRule.onRoot(), "04_create_unit_dialog")
    }

    @Test
    fun capture_05_WizardFinancialsStep() {
        composeTestRule.setContent {
            ResidTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.size(650.dp, 600.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WizardFinancialsStep(
                        selectedResidenceUnit = null,
                        draftDepositAmount = "500000",
                        draftPaymentFrequency = "MONTHLY",
                        draftAdvanceMonths = "2",
                        draftAdvancePaymentAmount = "500000",
                        draftPaymentMethod = "VIREMENT",
                        currencySymbol = "FCFA",
                        onDepositAmountChanged = {},
                        onPaymentFrequencyChanged = {},
                        onAdvanceMonthsChanged = {},
                        onAdvancePaymentAmountChanged = {},
                        onPaymentMethodChanged = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        VisualScreenshotHelper.saveScreenshot(composeTestRule.onRoot(), "05_wizard_financials_step")
    }

    @Test
    fun capture_06_CreateStatementDialog() {
        composeTestRule.setContent {
            ResidTheme(darkTheme = true) {
                Box(modifier = Modifier.size(600.dp, 550.dp)) {
                    CreateStatementDialog(
                        residenceUnits = emptyList(),
                        formPreviousIndex = 120.0,
                        isLoadingPreviousIndex = false,
                        errorMessage = null,
                        defaultKWhPrice = 130.0,
                        currencySymbol = "FCFA",
                        onSelectUnitForPreviousIndex = {},
                        onDismiss = {},
                        onSubmit = { _, _, _, _, _ -> }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        // Target the popup root node at index 1
        val roots = composeTestRule.onAllNodes(androidx.compose.ui.test.isRoot())
        val targetNode = if (roots.fetchSemanticsNodes().size > 1) roots[1] else composeTestRule.onRoot()
        VisualScreenshotHelper.saveScreenshot(targetNode, "06_create_statement_dialog")
    }

    @Test
    fun capture_07_QuickExpenseForm() {
        composeTestRule.setContent {
            ResidTheme(darkTheme = true) {
                Box(modifier = Modifier.size(600.dp, 550.dp)) {
                    QuickExpenseForm(
                        isAuthorized = true,
                        formCategory = "Maintenance",
                        formAmountText = "25000",
                        formDescription = "Achat ampoules et disjoncteur",
                        formDate = "2025-02-01",
                        isSubmittingExpense = false,
                        formError = null,
                        formSuccess = false,
                        currencySymbol = "FCFA",
                        onCategoryChanged = {},
                        onAmountChanged = {},
                        onDescriptionChanged = {},
                        onDateChanged = {},
                        onSubmit = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        VisualScreenshotHelper.saveScreenshot(composeTestRule.onRoot(), "07_quick_expense_form")
    }

    @Test
    fun capture_08_InviteMemberDialog() {
        composeTestRule.setContent {
            ResidTheme(darkTheme = true) {
                Box(modifier = Modifier.size(600.dp, 450.dp)) {
                    InviteMemberDialog(
                        userSearchQuery = "",
                        userSearchResults = emptyList(),
                        isSearchingUsers = false,
                        selectedUserEmail = "gestionnaire@residmanager.com",
                        selectedUserName = "Mamadou Traoré",
                        selectedRole = "MANAGER",
                        isInviteLoading = false,
                        inviteErrorMessage = null,
                        onUserSearchQueryChanged = {},
                        onUserSelected = {},
                        onRoleSelected = {},
                        onDismiss = {},
                        onSubmit = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        val roots = composeTestRule.onAllNodes(androidx.compose.ui.test.isRoot())
        val targetNode = if (roots.fetchSemanticsNodes().size > 1) roots[1] else composeTestRule.onRoot()
        VisualScreenshotHelper.saveScreenshot(targetNode, "08_invite_member_dialog")
    }
}
