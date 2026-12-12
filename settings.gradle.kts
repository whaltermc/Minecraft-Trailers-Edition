pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.kikugie.dev/releases")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.8.+"
}

stonecutter {
    kotlinController = true
    centralScript = "build.gradle.kts"
    shared {
        versions(
            "1.21.11-fabric", "1.21.11-neoforge",
            "26.1-fabric", "26.1-neoforge",
            "26.2-fabric", "26.2-neoforge",
            "26.3-fabric", "26.3-neoforge",
            "26.4-fabric", "26.4-neoforge"
        )
        vcsVersion = "26.4-fabric"
    }
    create(rootProject)
}

rootProject.name = "trailers-edition"
