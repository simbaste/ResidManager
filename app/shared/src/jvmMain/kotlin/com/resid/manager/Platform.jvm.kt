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

actual fun createPlatformSessionStorage(): SessionStorage? = null

actual fun getDefaultCountryCode(): String = java.util.Locale.getDefault().country.ifBlank { "FR" }

actual fun getCurrentEpochMillis(): Long = System.currentTimeMillis()



