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
    id("dev.kikugie.stonecutter") version "0.10.1"
}

stonecutter {
    create(rootProject) {
        // 1.21.11 is still obfuscated: classic remapping Loom + official Mojang mappings
        version("1.21.11-fabric", "1.21.11").buildscript = "build.fabric.gradle.kts"
        version("1.21.11-neoforge", "1.21.11").buildscript = "build.neoforge.gradle.kts"
        // 26.x is unobfuscated: non-remapping Loom variant, no mappings
        version("26.1-fabric", "26.1").buildscript = "build.fabric26.gradle.kts"
        version("26.2-fabric", "26.2").buildscript = "build.fabric26.gradle.kts"
        version("26.3-fabric", "26.3").buildscript = "build.fabric26.gradle.kts"
        version("26.4-fabric", "26.4").buildscript = "build.fabric26.gradle.kts"
        version("26.1-neoforge", "26.1").buildscript = "build.neoforge.gradle.kts"
        version("26.2-neoforge", "26.2").buildscript = "build.neoforge.gradle.kts"
        version("26.3-neoforge", "26.3").buildscript = "build.neoforge.gradle.kts"
        version("26.4-neoforge", "26.4").buildscript = "build.neoforge.gradle.kts"

        vcsVersion = "1.21.11-fabric"
    }
}

rootProject.name = "trailers-edition"
