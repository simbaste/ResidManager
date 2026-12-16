package com.resid.manager.features.leases.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface LeaseWizardNavKey : NavKey {
    @Serializable
    data object Content : LeaseWizardNavKey

    @Serializable
    data class EditTenant(
        val tenantId: String,
        val firstName: String,
        val lastName: String,
        val email: String? = null,
        val phone: String? = null
    ) : LeaseWizardNavKey
}
