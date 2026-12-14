package com.resid.manager.features.members.di

import com.resid.manager.SessionStorage
import com.resid.manager.features.members.MembersViewModel
import com.resid.manager.features.members.usecase.FetchMembersUseCase
import com.resid.manager.features.members.usecase.InviteMemberUseCase
import com.resid.manager.features.tenants.usecase.UpdateTenantUseCase
import org.koin.dsl.module

val membersFeatureModule = module {
    factory { FetchMembersUseCase(get()) }
    factory { InviteMemberUseCase(get()) }

    single {
        MembersViewModel(
            fetchMembersUseCase = get(),
            inviteMemberUseCase = get(),
            fetchResidencesUseCase = get(),
            updateTenantUseCase = get<UpdateTenantUseCase>(),
            sessionStorage = getOrNull<SessionStorage>()
        )
    }
}
