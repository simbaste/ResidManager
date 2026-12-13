import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(projects.app.shared)
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.compose.material3)
    implementation(libs.compose.materialIconsExtended)
    implementation(libs.compose.uiToolingPreview)
    implementation(libs.logback)
}

compose.desktop {
    application {
        mainClass = "com.resid.manager.desktop.MainKt"

        val env = project.findProperty("appEnv") as? String
            ?: System.getenv("APP_ENV")
            ?: System.getProperty("APP_ENV")
            ?: "DEV"

        jvmArgs("-DAPP_ENV=$env")

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "ResidManager"
            packageVersion = "1.0.0"
            description = "ResidManager Desktop Application"
            copyright = "© 2026 ResidManager. All rights reserved."
        }
    }
}

tasks.register<JavaExec>("runDev") {
    group = "application"
    description = "Runs the desktop app pointing to DEV environment (localhost:8081)"
    mainClass.set("com.resid.manager.desktop.MainKt")
    classpath = sourceSets["main"].runtimeClasspath
    environment("APP_ENV", "DEV")
}

tasks.register<JavaExec>("runTest") {
    group = "application"
    description = "Runs the desktop app pointing to TEST environment (Cloud Test)"
    mainClass.set("com.resid.manager.desktop.MainKt")
    classpath = sourceSets["main"].runtimeClasspath
    environment("APP_ENV", "TEST")
}

tasks.register<JavaExec>("runProd") {
    group = "application"
    description = "Runs the desktop app pointing to PROD environment (Cloud Prod)"
    mainClass.set("com.resid.manager.desktop.MainKt")
    classpath = sourceSets["main"].runtimeClasspath
    environment("APP_ENV", "PROD")
}
