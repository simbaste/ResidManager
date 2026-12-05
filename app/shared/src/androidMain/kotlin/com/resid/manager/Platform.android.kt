package com.resid.manager

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.core.content.edit

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

var currentAndroidEnvironment: AppEnvironment = AppEnvironment.PROD

actual fun getAppEnvironment(): AppEnvironment = currentAndroidEnvironment

actual fun getBaseUrl(): String {
    return when (getAppEnvironment()) {
        AppEnvironment.TEST -> "https://residmanager-api-test-1043005566320.europe-west1.run.app"
        else -> "https://residmanager-api-1043005566320.europe-west1.run.app"
    }
}

object AndroidAppContextHolder {
    var appContext: Context? = null
}

class AndroidSessionStorage(private val context: Context) : SessionStorage {
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("resid_manager_prefs", Context.MODE_PRIVATE)
    }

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
        prefs.edit {
            putString(tokenKey, token)
            if (refreshToken != null) {
                putString(refreshTokenKey, refreshToken)
            } else {
                remove(refreshTokenKey)
            }
            putString(userFnameKey, fName)
            putString(userLNameKey, lName)
            if (avatarUrl != null) {
                putString(userAvatarUrlKey, avatarUrl)
            } else {
                remove(userAvatarUrlKey)
            }
            if (email != null) {
                putString(userEmailKey, email)
            } else {
                remove(userEmailKey)
            }
            if (userId != null) {
                putString(userIdKey, userId)
            } else {
                remove(userIdKey)
            }
            if (phone != null) {
                putString(userPhoneKey, phone)
            } else {
                remove(userPhoneKey)
            }
        }
    }

    override fun loadSession(): SessionData? {
        val token = prefs.getString(tokenKey, null)
        val refreshToken = prefs.getString(refreshTokenKey, null)
        val fName = prefs.getString(userFnameKey, null)
        val lName = prefs.getString(userLNameKey, "") ?: ""
        val avatarUrl = prefs.getString(userAvatarUrlKey, null)
        val email = prefs.getString(userEmailKey, null)
        val userId = prefs.getString(userIdKey, null)
        val phone = prefs.getString(userPhoneKey, null)
        if (token != null && fName != null) {
            return SessionData(token, refreshToken, fName, lName, avatarUrl, email, userId, phone)
        }
        return null
    }

    override fun updateTokens(token: String, refreshToken: String?) {
        prefs.edit {
            putString(tokenKey, token)
            if (refreshToken != null) {
                putString(refreshTokenKey, refreshToken)
            }
        }
    }

    override fun updateAvatarUrl(avatarUrl: String?) {
        prefs.edit {
            if (avatarUrl != null) {
                putString(userAvatarUrlKey, avatarUrl)
            } else {
                remove(userAvatarUrlKey)
            }
        }
    }

    override fun clearSession() {
        prefs.edit {
            remove(tokenKey)
                .remove(refreshTokenKey)
                .remove(userFnameKey)
                .remove(userLNameKey)
                .remove(userAvatarUrlKey)
                .remove(userEmailKey)
                .remove(userIdKey)
                .remove(userPhoneKey)
                .remove(lastSelectedResidenceKey)
        }
    }

    override fun saveLastSelectedResidenceId(residenceId: String) {
        prefs.edit {
            putString(lastSelectedResidenceKey, residenceId)
        }
    }

    override fun loadLastSelectedResidenceId(): String? {
        return prefs.getString(lastSelectedResidenceKey, null)
    }

    override fun saveResidenceConsulted(residenceId: String, timestamp: Long) {
        prefs.edit {
            putLong("residence_consulted_$residenceId", timestamp)
        }
    }

    override fun loadResidenceConsultedTimestamps(): Map<String, Long> {
        val result = mutableMapOf<String, Long>()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith("residence_consulted_") && value is Long) {
                val resId = key.removePrefix("residence_consulted_")
                result[resId] = value
            }
        }
        return result
    }
}

actual fun createPlatformSessionStorage(): SessionStorage? {
    return AndroidAppContextHolder.appContext?.let { AndroidSessionStorage(it) }
}

actual fun getDefaultCountryCode(): String = java.util.Locale.getDefault().country.ifBlank { "FR" }

actual fun getCurrentEpochMillis(): Long = System.currentTimeMillis()



