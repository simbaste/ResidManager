package com.resid.manager

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun getBaseUrl(): String {
    val overrideUrl = System.getenv("API_BASE_URL") ?: System.getProperty("API_BASE_URL")
    if (!overrideUrl.isNullOrBlank()) return overrideUrl
    return when (getAppEnvironment()) {
        AppEnvironment.DEV -> "http://localhost:8081"
        AppEnvironment.TEST -> "https://residmanager-api-test-1043005566320.europe-west1.run.app"
        AppEnvironment.PROD -> "https://residmanager-api-1043005566320.europe-west1.run.app"
    }
}

actual fun getAppEnvironment(): AppEnvironment {
    val env = System.getenv("APP_ENV") ?: System.getProperty("APP_ENV")
    return when (env?.uppercase()) {
        "DEV", "LOCAL" -> AppEnvironment.DEV
        "TEST" -> AppEnvironment.TEST
        else -> AppEnvironment.PROD
    }
}

class JvmSessionStorage : SessionStorage {
    private val prefs: java.util.prefs.Preferences = java.util.prefs.Preferences.userNodeForPackage(JvmSessionStorage::class.java)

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
        prefs.put(tokenKey, token)
        if (refreshToken != null) {
            prefs.put(refreshTokenKey, refreshToken)
        } else {
            prefs.remove(refreshTokenKey)
        }
        prefs.put(userFnameKey, fName)
        prefs.put(userLNameKey, lName)
        if (avatarUrl != null) {
            prefs.put(userAvatarUrlKey, avatarUrl)
        } else {
            prefs.remove(userAvatarUrlKey)
        }
        if (email != null) {
            prefs.put(userEmailKey, email)
        } else {
            prefs.remove(userEmailKey)
        }
        if (userId != null) {
            prefs.put(userIdKey, userId)
        } else {
            prefs.remove(userIdKey)
        }
        if (phone != null) {
            prefs.put(userPhoneKey, phone)
        } else {
            prefs.remove(userPhoneKey)
        }
        try {
            prefs.flush()
        } catch (_: Exception) {}
    }

    override fun loadSession(): SessionData? {
        val token = prefs.get(tokenKey, null)
        val refreshToken = prefs.get(refreshTokenKey, null)
        val fName = prefs.get(userFnameKey, null)
        val lName = prefs.get(userLNameKey, "") ?: ""
        val avatarUrl = prefs.get(userAvatarUrlKey, null)
        val email = prefs.get(userEmailKey, null)
        val userId = prefs.get(userIdKey, null)
        val phone = prefs.get(userPhoneKey, null)
        if (token != null && fName != null) {
            return SessionData(token, refreshToken, fName, lName, avatarUrl, email, userId, phone)
        }
        return null
    }

    override fun updateTokens(token: String, refreshToken: String?) {
        prefs.put(tokenKey, token)
        if (refreshToken != null) {
            prefs.put(refreshTokenKey, refreshToken)
        }
        try {
            prefs.flush()
        } catch (_: Exception) {}
    }

    override fun updateAvatarUrl(avatarUrl: String?) {
        if (avatarUrl != null) {
            prefs.put(userAvatarUrlKey, avatarUrl)
        } else {
            prefs.remove(userAvatarUrlKey)
        }
        try {
            prefs.flush()
        } catch (_: Exception) {}
    }

    override fun clearSession() {
        prefs.remove(tokenKey)
        prefs.remove(refreshTokenKey)
        prefs.remove(userFnameKey)
        prefs.remove(userLNameKey)
        prefs.remove(userAvatarUrlKey)
        prefs.remove(userEmailKey)
        prefs.remove(userIdKey)
        prefs.remove(userPhoneKey)
        prefs.remove(lastSelectedResidenceKey)
        try {
            prefs.flush()
        } catch (_: Exception) {}
    }

    override fun saveLastSelectedResidenceId(residenceId: String) {
        prefs.put(lastSelectedResidenceKey, residenceId)
        try {
            prefs.flush()
        } catch (_: Exception) {}
    }

    override fun loadLastSelectedResidenceId(): String? {
        return prefs.get(lastSelectedResidenceKey, null)
    }

    override fun saveResidenceConsulted(residenceId: String, timestamp: Long) {
        prefs.putLong("residence_consulted_$residenceId", timestamp)
        try {
            prefs.flush()
        } catch (_: Exception) {}
    }

    override fun loadResidenceConsultedTimestamps(): Map<String, Long> {
        val result = mutableMapOf<String, Long>()
        try {
            prefs.keys().forEach { key ->
                if (key.startsWith("residence_consulted_")) {
                    val resId = key.removePrefix("residence_consulted_")
                    result[resId] = prefs.getLong(key, 0L)
                }
            }
        } catch (_: Exception) {}
        return result
    }
}

actual fun createPlatformSessionStorage(): SessionStorage? = JvmSessionStorage()

actual fun getDefaultCountryCode(): String = java.util.Locale.getDefault().country.ifBlank { "FR" }

actual fun getCurrentEpochMillis(): Long = System.currentTimeMillis()



