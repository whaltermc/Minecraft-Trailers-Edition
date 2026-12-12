plugins {
    `java-library`
    id("fabric-loom") version "1.19.+" apply false
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("dev.kikugie.stonecutter")
}

if (stonecutter.current.isActive) {
    return
}

val mc: String = providers.gradleProperty("mc").get()
val loader: String = providers.gradleProperty("loader").get()
val javaVersion: Int = providers.gradleProperty("java").get().toInt()
val modVersion: String = rootProject.property("mod_version").toString()

version = "$modVersion+$mc-$loader"
group = rootProject.property("maven_group").toString()

base {
    archivesName.set("${rootProject.property("mod_id")}-$loader-$mc")
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
    maven("https://maven.neoforged.net/releases")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
    withSourcesJar()
}

sourceSets {
    main {
        java.srcDirs(rootProject.file("common/src/main/java"), rootProject.file("$loader/src/main/java"))
        resources.srcDirs(rootProject.file("common/src/main/resources"), rootProject.file("$loader/src/main/resources"))
    }
}

if (loader == "fabric") {
    apply(plugin = "fabric-loom")

    dependencies {
        "minecraft"("com.mojang:minecraft:$mc")
        // 26.x ships unobfuscated; 1.21.11 uses official Mojang mappings so one naming scheme is shared everywhere
        "mappings"(the<net.fabricmc.loom.api.LoomGradleExtensionAPI>().officialMojangMappings())
        "modImplementation"("net.fabricmc:fabric-loader:${rootProject.property("fabric_loader_version")}")
        "modImplementation"("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
    }

    configure<net.fabricmc.loom.api.LoomGradleExtensionAPI> {
        accessWidenerPath.set(rootProject.file("$loader/src/main/resources/trailers_edition.accesswidener"))
    }

    processResources {
        inputs.property("version", modVersion)
        inputs.property("mc", mc)
        filesMatching("fabric.mod.json") {
            expand("version" to modVersion, "mc" to mc)
        }
    }
}

if (loader == "neoforge") {
    apply(plugin = "net.neoforged.moddev")

    configure<net.neoforged.moddev.gradle.NeoForgeExtension> {
        version = providers.gradleProperty("neoforge_version").get()
        parchment {}
        runs {
            client { client() }
        }
        mods {
            create(rootProject.property("mod_id").toString()) {
                sourceSet(sourceSets.main.get())
            }
        }
    }

    processResources {
        inputs.property("version", modVersion)
        inputs.property("mc", mc)
        filesMatching("META-INF/neoforge.mods.toml") {
            expand("version" to modVersion, "mc" to mc)
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

tasks.register("printTarget") {
    doLast { println("trailers_edition $loader $mc (Java $javaVersion)") }
}
