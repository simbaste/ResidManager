package com.resid.manager.features.units.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface UnitsNavKey : NavKey {
    @Serializable
    data object List : UnitsNavKey

    @Serializable
    data class Detail(val unitId: String) : UnitsNavKey

    @Serializable
    data object Create : UnitsNavKey

    @Serializable
    data class Edit(val unitId: String) : UnitsNavKey

    @Serializable
    data class CreateLease(
        val unitId: String,
        val draftLeaseId: String? = null,
        val isClosureMode: Boolean = false
    ) : UnitsNavKey

    @Serializable
    data class LeaseDetail(val leaseId: String) : UnitsNavKey
}
