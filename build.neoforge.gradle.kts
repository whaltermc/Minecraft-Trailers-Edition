plugins {
    `java-library`
    id("net.neoforged.moddev") version "2.0.150"
}

val mc: String = property("mc") as String
val javaVersion: Int = (property("java") as String).toInt()
val modVersion: String = rootProject.property("mod_version") as String
val loader = "neoforge"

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
        if (stonecutter.eval(sc.current.version, ">=26.1")) {
            java.srcDirs(rootProject.file("src/v26/java"))
            if (stonecutter.eval(sc.current.version, ">=26.2")) {
                java.srcDirs(rootProject.file("src/v262/java"))
            } else {
                java.srcDirs(rootProject.file("src/v261/java"))
            }
            if (stonecutter.eval(sc.current.version, ">=26.3")) {
                java.srcDirs(rootProject.file("src/v263/java"))
            }
        } else {
            java.srcDirs(rootProject.file("src/v21/java"))
        }
        java {
            exclude("com/trailersedition/fabric/**")
        }
        if (stonecutter.eval(sc.current.version, ">=26.3")) {
            val era = if (stonecutter.eval(sc.current.version, ">=26.4")) "v264" else "v263"
            resources.setSrcDirs(listOf(rootProject.file("src/$era/resources"), rootProject.file("src/main/resources")))
        }
    }
}

neoForge {
    version = property("neoforge_version") as String
    accessTransformers.from(rootProject.file("src/main/resources/aw/trailers_edition.at"))

    runs {
        register("client") {
            client()
        }
    }

    mods {
        create(rootProject.property("mod_id") as String) {
            sourceSet(sourceSets.main.get())
        }
    }
}

stonecutter {
    files {
        disable(true, "java/com/trailersedition/fabric/**")
    }
    replacements.string(current.parsed >= "26.1") {
        replace("GuiGraphics", "GuiGraphicsExtractor")
        replace("getDayTime()", "getDefaultClockTime()")
        replace(".setScreen(", ".setScreenAndShow(")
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
    exclude("fabric.mod.json")
    exclude("aw/trailers_edition.named.accesswidener")
    exclude("aw/trailers_edition.official.accesswidener")
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(mapOf("version" to modVersion, "mc" to mc))
    }
    if (stonecutter.eval(sc.current.version, ">=26.1")) {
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
        rename { fileName ->
            val target = if (stonecutter.eval(sc.current.version, ">=26.3")) "trailers_edition.mixins263.json"
                else if (stonecutter.eval(sc.current.version, ">=26.2")) "trailers_edition.mixins262.json"
                else "trailers_edition.mixins261.json"
            if (fileName == target) "trailers_edition.mixins.json" else fileName
        }
    } else {
        exclude("trailers_edition.mixins26.json")
        rename { fileName ->
            if (fileName == "trailers_edition.mixins21.json") "trailers_edition.mixins.json" else fileName
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}
