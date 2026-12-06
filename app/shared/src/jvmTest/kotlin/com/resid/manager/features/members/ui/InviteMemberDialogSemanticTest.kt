package com.resid.manager.features.members.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.resid.manager.features.members.ui.components.InviteMemberDialog
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

class InviteMemberDialogSemanticTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun inviteMemberDialog_displaysTitleAndTriggersDismiss() {
        var dismissed = false

        composeTestRule.setContent {
            InviteMemberDialog(
                userSearchQuery = "",
                userSearchResults = emptyList(),
                isSearchingUsers = false,
                selectedUserEmail = "test@example.com",
                selectedUserName = "Test User",
                selectedRole = "MANAGER",
                isInviteLoading = false,
                inviteErrorMessage = null,
                onUserSearchQueryChanged = {},
                onUserSelected = {},
                onRoleSelected = {},
                onDismiss = { dismissed = true },
                onSubmit = {}
            )
        }

        // Verify title (Text is "Inviter un nouveau membre")
        composeTestRule.onNodeWithText("Inviter un nouveau membre").assertExists()

        // Click Annuler
        composeTestRule.onNodeWithText("Annuler").performClick()
        assertTrue(dismissed, "onDismiss should be called when clicking Annuler")
    }

    @Test
    fun inviteMemberDialog_submitsWhenUserSelected() {
        var submitted = false

        composeTestRule.setContent {
            InviteMemberDialog(
                userSearchQuery = "",
                userSearchResults = emptyList(),
                isSearchingUsers = false,
                selectedUserEmail = "manager@example.com",
                selectedUserName = "Manager User",
                selectedRole = "MANAGER",
                isInviteLoading = false,
                inviteErrorMessage = null,
                onUserSearchQueryChanged = {},
                onUserSelected = {},
                onRoleSelected = {},
                onDismiss = {},
                onSubmit = { submitted = true }
            )
        }

        // Click Envoyer l'invitation
        composeTestRule.onNodeWithText("Envoyer l'invitation").performClick()
        assertTrue(submitted, "onSubmit should be called when clicking Envoyer l'invitation")
    }
}
