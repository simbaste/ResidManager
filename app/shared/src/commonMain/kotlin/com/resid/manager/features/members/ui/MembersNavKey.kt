package com.resid.manager.features.members.ui

import androidx.navigation3.runtime.NavKey
import com.resid.manager.dto.ResidenceMemberSummaryDto
import kotlinx.serialization.Serializable

@Serializable
sealed interface MembersNavKey : NavKey {
    @Serializable
    data object List : MembersNavKey

    @Serializable
    data class EditTenant(val member: ResidenceMemberSummaryDto) : MembersNavKey
}
