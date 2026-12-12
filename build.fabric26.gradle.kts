plugins {
    `java-library`
    id("net.fabricmc.fabric-loom") version "1.19.+"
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

sourceSets {
    main {
        java.srcDirs(rootProject.file("src/v26/java"))
        if (stonecutter.eval(sc.current.version, ">=26.2")) {
            java.srcDirs(rootProject.file("src/v262/java"))
        } else {
            java.srcDirs(rootProject.file("src/v261/java"))
        }
        if (stonecutter.eval(sc.current.version, ">=26.3")) {
            java.srcDirs(rootProject.file("src/v263/java"))
        }
        java {
            exclude("com/trailersedition/neoforge/**")
        }
        if (stonecutter.eval(sc.current.version, ">=26.3")) {
            val era = if (stonecutter.eval(sc.current.version, ">=26.4")) "v264" else "v263"
            resources.setSrcDirs(listOf(rootProject.file("src/$era/resources"), rootProject.file("src/main/resources")))
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$mc")
    implementation("net.fabricmc:fabric-loader:${rootProject.property("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
}

loom {
    accessWidenerPath.set(rootProject.file("src/main/resources/aw/trailers_edition.official.accesswidener"))
}

stonecutter {
    files {
        disable(true, "java/com/trailersedition/neoforge/**")
    }
    replacements.string(current.parsed >= "26.1") {
        replace("GuiGraphics", "GuiGraphicsExtractor")
        replace("getDayTime()", "getDefaultClockTime()")
        replace(".setScreen(", ".setScreenAndShow(")
        replace("ClientCommandManager", "ClientCommands")
    }
    replacements.string(current.parsed >= "26.2") {
        replace("gameRenderer.getMainCamera()", "gameRenderer.mainCamera()")
        replace("client.getMainRenderTarget()", "client.gameRenderer.mainRenderTarget()")
        replace("client.getToastManager()", "client.gui.toastManager()")
        replace("client.screen", "client.gui.screen()")
    }
    replacements.string(current.parsed >= "26.3") {
        replace("InputConstants.Type.KEYSYM", "InputConstants.Type.KEYBOARD")
    }
}

tasks.named<ProcessResources>("processResources") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
tasks.withType<Jar>().configureEach {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    inputs.property("version", modVersion)
    exclude("META-INF/neoforge.mods.toml")
    exclude("aw/")
    exclude("trailers_edition.mixins21.json")
    if (stonecutter.eval(sc.current.version, ">=26.3")) {
        exclude("trailers_edition.mixins261.json")
        exclude("trailers_edition.mixins262.json")
    } else if (stonecutter.eval(sc.current.version, ">=26.2")) {
        exclude("trailers_edition.mixins261.json")
        exclude("trailers_edition.mixins263.json")
    } else {
        exclude("trailers_edition.mixins262.json")
        exclude("trailers_edition.mixins263.json")
    }
    filesMatching("fabric.mod.json") {
        expand(mapOf("version" to modVersion, "mc" to mc))
    }
    from(rootProject.file("src/main/resources/aw/trailers_edition.official.accesswidener")) {
        rename { "trailers_edition.accesswidener" }
    }
    rename { fileName ->
        val target = if (stonecutter.eval(sc.current.version, ">=26.3")) "trailers_edition.mixins263.json"
            else if (stonecutter.eval(sc.current.version, ">=26.2")) "trailers_edition.mixins262.json"
            else "trailers_edition.mixins261.json"
        if (fileName == target) "trailers_edition.mixins.json" else fileName
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}
