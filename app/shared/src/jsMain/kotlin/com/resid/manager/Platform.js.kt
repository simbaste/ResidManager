package com.resid.manager

import kotlinx.browser.localStorage
import kotlinx.browser.window
import web.navigator.navigator

class JsPlatform: Platform {
    private val userAgent = navigator.userAgent
    private val browserList = listOf("Chrome", "Firefox", "Safari", "Edge")

    override val name: String = userAgent.findAnyOf(browserList, ignoreCase = true)
            ?.let { (startIndex) -> userAgent.substring(startIndex).substringBefore(" ") }
            ?: "Unknown"
}

actual fun getPlatform(): Platform = JsPlatform()

actual fun getBaseUrl(): String {
    return when (getAppEnvironment()) {
        AppEnvironment.DEV -> "http://localhost:8081"
        AppEnvironment.TEST -> "https://residmanager-api-test-1043005566320.europe-west1.run.app"
        AppEnvironment.PROD -> "https://residmanager-api-1043005566320.europe-west1.run.app"
    }
}

actual fun getAppEnvironment(): AppEnvironment {
    val hostname = window.location.hostname
    return when {
        hostname in listOf("localhost", "127.0.0.1", "0.0.0.0") -> AppEnvironment.DEV
        hostname.contains("test") -> AppEnvironment.TEST
        else -> AppEnvironment.PROD
    }
}

class WebSessionStorage : SessionStorage {
    private val tokenKey = "jwt_token"
    private val refreshTokenKey = "jwt_refresh_token"
    private val userFnameKey = "user_fname"
    private val userLNameKey = "user_lname"
    private val userAvatarUrlKey = "user_avatar_url"
    private val userEmailKey = "user_email"
    private val userIdKey = "user_id"
    private val userPhoneKey = "user_phone"
    private val lastSelectedResidenceKey = "last_selected_residence_id"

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
        localStorage.setItem(tokenKey, token)
        if (refreshToken != null) {
            localStorage.setItem(refreshTokenKey, refreshToken)
        } else {
            localStorage.removeItem(refreshTokenKey)
        }
        localStorage.setItem(userFnameKey, fName)
        localStorage.setItem(userLNameKey, lName)
        if (avatarUrl != null) {
            kotlinx.browser.localStorage.setItem(userAvatarUrlKey, avatarUrl)
        } else {
            kotlinx.browser.localStorage.removeItem(userAvatarUrlKey)
        }
        if (email != null) {
            localStorage.setItem(userEmailKey, email)
        } else {
            localStorage.removeItem(userEmailKey)
        }
        if (userId != null) {
            localStorage.setItem(userIdKey, userId)
        } else {
            localStorage.removeItem(userIdKey)
        }
        if (phone != null) {
            localStorage.setItem(userPhoneKey, phone)
        } else {
            localStorage.removeItem(userPhoneKey)
        }
    }

    override fun loadSession(): SessionData? {
        val token = localStorage.getItem(tokenKey)
        val refreshToken = localStorage.getItem(refreshTokenKey)
        val fName = localStorage.getItem(userFnameKey)
        val lName = localStorage.getItem(userLNameKey) ?: ""
        val avatarUrl = localStorage.getItem(userAvatarUrlKey)
        val email = localStorage.getItem(userEmailKey)
        val userId = localStorage.getItem(userIdKey)
        val phone = localStorage.getItem(userPhoneKey)
        if (token != null && fName != null) {
            return SessionData(token, refreshToken, fName, lName, avatarUrl, email, userId, phone)
        }
        return null
    }

    override fun updateTokens(token: String, refreshToken: String?) {
        localStorage.setItem(tokenKey, token)
        if (refreshToken != null) {
            localStorage.setItem(refreshTokenKey, refreshToken)
        }
    }

    override fun updateAvatarUrl(avatarUrl: String?) {
        if (avatarUrl != null) {
            localStorage.setItem(userAvatarUrlKey, avatarUrl)
        } else {
            localStorage.removeItem(userAvatarUrlKey)
        }
    }

    override fun clearSession() {
        localStorage.removeItem(tokenKey)
        localStorage.removeItem(refreshTokenKey)
        localStorage.removeItem(userFnameKey)
        localStorage.removeItem(userLNameKey)
        localStorage.removeItem(userAvatarUrlKey)
        localStorage.removeItem(userEmailKey)
        localStorage.removeItem(userIdKey)
        localStorage.removeItem(userPhoneKey)
        localStorage.removeItem(lastSelectedResidenceKey)
    }

    override fun saveLastSelectedResidenceId(residenceId: String) {
        localStorage.setItem(lastSelectedResidenceKey, residenceId)
    }

    override fun loadLastSelectedResidenceId(): String? {
        return localStorage.getItem(lastSelectedResidenceKey)
    }

    override fun saveResidenceConsulted(residenceId: String, timestamp: Long) {
        localStorage.setItem("residence_consulted_$residenceId", timestamp.toString())
    }

    override fun loadResidenceConsultedTimestamps(): Map<String, Long> {
        val result = mutableMapOf<String, Long>()
        for (i in 0 until localStorage.length) {
            val key = localStorage.key(i) ?: continue
            if (key.startsWith("residence_consulted_")) {
                val resId = key.removePrefix("residence_consulted_")
                val ts = localStorage.getItem(key)?.toLongOrNull()
                if (ts != null) {
                    result[resId] = ts
                }
            }
        }
        return result
    }
}

actual fun createPlatformSessionStorage(): SessionStorage? = WebSessionStorage()

actual fun getDefaultCountryCode(): String {
    val lang = window.navigator.language // e.g. "fr-FR", "fr-CI", "en-US"
    val parts = lang.split("-", "_")
    return if (parts.size > 1 && parts[1].length == 2) {
        parts[1].uppercase()
    } else {
        "FR"
    }
}

actual fun getCurrentEpochMillis(): Long = kotlin.js.Date.now().toLong()



