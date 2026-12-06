package com.resid.manager.visual

import com.resid.manager.SessionData
import com.resid.manager.SessionStorage

class InMemorySessionStorage : SessionStorage {
    private var session: SessionData? = null
    private var lastSelectedResidenceId: String? = null
    private val consultedTimestamps = mutableMapOf<String, Long>()

    override fun saveSession(
        token: String,
        refreshToken: String?,
        fName: String,
        lName: String,
        avatarUrl: String?,
        email: String?,
        userId: String?,
        phone: String?
    ) {
        session = SessionData(
            token = token,
            refreshToken = refreshToken,
            firstName = fName,
            lastName = lName,
            avatarUrl = avatarUrl,
            email = email,
            userId = userId,
            phone = phone
        )
    }

    override fun loadSession(): SessionData? = session

    override fun updateTokens(token: String, refreshToken: String?) {
        session = session?.copy(token = token, refreshToken = refreshToken)
    }

    override fun updateAvatarUrl(avatarUrl: String?) {
        session = session?.copy(avatarUrl = avatarUrl)
    }

    override fun clearSession() {
        session = null
        lastSelectedResidenceId = null
    }

    override fun saveLastSelectedResidenceId(residenceId: String) {
        lastSelectedResidenceId = residenceId
    }

    override fun loadLastSelectedResidenceId(): String? = lastSelectedResidenceId

    override fun saveResidenceConsulted(residenceId: String, timestamp: Long) {
        consultedTimestamps[residenceId] = timestamp
    }

    override fun loadResidenceConsultedTimestamps(): Map<String, Long> = consultedTimestamps
}
