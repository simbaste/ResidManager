package com.resid.manager.features.profile.usecase

import com.resid.manager.dto.UserDto
import com.resid.manager.features.profile.data.ProfileRepository

class FetchUserProfileUseCase(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(token: String): Result<UserDto> {
        return profileRepository.fetchCurrentUserProfile(token)
    }
}
