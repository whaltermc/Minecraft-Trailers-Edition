plugins {
    `java-library`
    id("fabric-loom") version "1.19.+"
}

val mc: String = property("mc") as String
val javaVersion: Int = (property("java") as String).toInt()
val modVersion: String = rootProject.property("mod_version") as String
val loader = "fabric"

version = "$modVersion+$mc-$loader"
group = rootProject.property("maven_group") as String

base {
    archivesName.set("${rootProject.property("mod_id")}-$loader-$mc")
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
    withSourcesJar()
}

dependencies {
    minecraft("com.mojang:minecraft:$mc")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${rootProject.property("fabric_loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
}

loom {
    accessWidenerPath.set(rootProject.file("src/main/resources/aw/trailers_edition.named.accesswidener"))
}

sourceSets {
    main {
        java {
            srcDirs(rootProject.file("src/v21/java"))
            exclude("com/trailersedition/neoforge/**")
        }
    }
}

stonecutter {
    files {
        disable(true, "java/com/trailersedition/neoforge/**")
    }
}

tasks.named<ProcessResources>("processResources") {
    inputs.property("version", modVersion)
    exclude("META-INF/neoforge.mods.toml")
    exclude("aw/")
    exclude("trailers_edition.mixins261.json")
    exclude("trailers_edition.mixins262.json")
    exclude("trailers_edition.mixins263.json")
    filesMatching("fabric.mod.json") {
        expand(mapOf("version" to modVersion, "mc" to mc))
    }
    from(rootProject.file("src/main/resources/aw/trailers_edition.named.accesswidener")) {
        rename { "trailers_edition.accesswidener" }
    }
    rename { fileName ->
        if (fileName == "trailers_edition.mixins21.json") "trailers_edition.mixins.json" else fileName
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}
