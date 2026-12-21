package com.resid.manager.di

import com.resid.manager.SessionStorage
import com.resid.manager.createPlatformSessionStorage
import com.resid.manager.features.auth.di.authFeatureModule
import com.resid.manager.features.dashboard.di.dashboardFeatureModule
import com.resid.manager.features.electricity.di.electricityFeatureModule
import com.resid.manager.features.finances.di.financesFeatureModule
import com.resid.manager.features.leases.di.leasesFeatureModule
import com.resid.manager.features.members.di.membersFeatureModule
import com.resid.manager.features.profile.di.profileFeatureModule
import com.resid.manager.features.residences.di.residencesFeatureModule
import com.resid.manager.features.residences.usecase.UpdateResidencePhotosUseCase
import com.resid.manager.features.tickets.di.ticketsFeatureModule
import com.resid.manager.features.units.di.unitsFeatureModule
import com.resid.manager.features.units.usecase.UpdateUnitPhotosUseCase
import com.resid.manager.network.ApiClient
import com.resid.manager.network.AuthEvents
import com.resid.manager.repository.AuthRepository
import com.resid.manager.repository.AuthRepositoryImpl
import com.resid.manager.repository.InspectionRepository
import com.resid.manager.repository.InspectionRepositoryImpl
import com.resid.manager.repository.LeaseRepository
import com.resid.manager.repository.LeaseRepositoryImpl
import com.resid.manager.repository.MemberRepository
import com.resid.manager.repository.MemberRepositoryImpl
import com.resid.manager.repository.ResidenceRepository
import com.resid.manager.repository.ResidenceRepositoryImpl
import com.resid.manager.repository.ResidenceUnitRepository
import com.resid.manager.repository.ResidenceUnitRepositoryImpl
import com.resid.manager.repository.StorageRepository
import com.resid.manager.repository.StorageRepositoryImpl
import com.resid.manager.repository.TenantRepository
import com.resid.manager.repository.TenantRepositoryImpl
import com.resid.manager.repository.UserRepository
import com.resid.manager.repository.UserRepositoryImpl
import com.resid.manager.usecase.ClaimTenantUseCase
import com.resid.manager.usecase.CreateTenantUseCase
import com.resid.manager.usecase.DeleteTenantUseCase
import com.resid.manager.usecase.FetchTenantByIdUseCase
import com.resid.manager.usecase.FetchTenantsUseCase
import com.resid.manager.usecase.GenerateTenantCodeUseCase
import com.resid.manager.usecase.SearchResidencesUseCase
import com.resid.manager.usecase.UpdateTenantUseCase
import com.resid.manager.viewmodel.LoginViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools

val networkModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }
            HttpResponseValidator {
                validateResponse { response ->
                    if (response.status == HttpStatusCode.Unauthorized) {
                        val path = response.call.request.url.encodedPath
                        if (!path.endsWith("/api/auth/login") && !path.endsWith("/api/auth/register")) {
                            AuthEvents.emitUnauthorized()
                        }
                    }
                }
            }
        }
    }
}

val repositoryModule = module {
    single<StorageRepository> {
        StorageRepositoryImpl(
            httpClient = get(),
            baseUrl = ApiClient.BASE_URL
        )
    }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<ResidenceRepository> { ResidenceRepositoryImpl(get()) }
    single<ResidenceUnitRepository> { ResidenceUnitRepositoryImpl(get()) }
    single<LeaseRepository> { LeaseRepositoryImpl(get()) }
    single<InspectionRepository> { InspectionRepositoryImpl(get()) }
    single<MemberRepository> { MemberRepositoryImpl(get()) }
    single<TenantRepository> { TenantRepositoryImpl(get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
}

val useCaseModule = module {
    single { SearchResidencesUseCase(get()) }
    single { FetchTenantsUseCase(get()) }
    single { FetchTenantByIdUseCase(get()) }
    single { CreateTenantUseCase(get()) }
    single { UpdateTenantUseCase(get()) }
    single { DeleteTenantUseCase(get()) }
    single { GenerateTenantCodeUseCase(get()) }
    single { ClaimTenantUseCase(get()) }
}

val sessionStorageModule = module {
    createPlatformSessionStorage()?.let { storage ->
        single<SessionStorage> { storage }
    }
}

val viewModelModule = module {
    single { 
        LoginViewModel(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            getOrNull<UpdateResidencePhotosUseCase>(),
            getOrNull<UpdateUnitPhotosUseCase>(),
            getOrNull<SessionStorage>()
        )
    }
}

val sharedAppModule = module {
    includes(
        networkModule,
        repositoryModule,
        useCaseModule,
        sessionStorageModule,
        authFeatureModule,
        dashboardFeatureModule,
        residencesFeatureModule,
        unitsFeatureModule,
        leasesFeatureModule,
        membersFeatureModule,
        electricityFeatureModule,
        ticketsFeatureModule,
        financesFeatureModule,
        profileFeatureModule,
        viewModelModule
    )
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            appDeclaration()
            modules(sharedAppModule)
        }
    }
}

fun initKoinHelper() = initKoin()
