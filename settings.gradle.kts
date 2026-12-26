pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://maven.neoforged.net/releases")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

val modId = providers.gradleProperty("mod_id").get()

rootProject.name = modId

// Focus 100% on NeoForge 26.4.1 (common + neoforge); :fabric is disabled.
listOf("common", "neoforge").forEach { dirName ->
    val dir = rootDir.resolve(dirName)
    if (dir.isDirectory) {
        val projectName = ":${modId}-${dirName}"
        include(projectName)
        project(projectName).projectDir = dir
    }
}
