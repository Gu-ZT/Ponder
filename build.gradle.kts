import groovy.json.JsonOutput
import groovy.json.JsonSlurper

plugins {
    java
    `java-library`
    `maven-publish`
    id("net.neoforged.moddev") version "2.0.151" apply false
}

apply(from = "gradle/property_loader.gradle.kts")

val buildNumber = providers.environmentVariable("BUILD_NUMBER").orNull
val gitHash = calculateGitHash() + (if (hasUnstaged()) "-modified" else "")

allprojects {
    apply(plugin = "java")
    apply(plugin = "java-library")

    group = "maven_group"()
    version = "${"mod_version"()}.${buildNumber ?: "0"}+mc${"minecraft_version"()}"
}

subprojects {
    apply(plugin = "maven-publish")

    apply(from = "../gradle/property_loader.gradle.kts")
    apply(from = "../gradle/signing.gradle.kts")

    val capitalizedName = project.name.replaceFirstChar { it.uppercase() }
    val anvillibVersion = "anvillib_version"()

    repositories {
        exclusiveContent {
            forRepositories(
                maven {
                    name = "Cjsah Maven"
                    url = uri("https://server.cjsah.net:1002/maven/releases/")
                }
            )
            filter {
                includeGroup("dev.anvilcraft.lib")
                includeGroup("dev.dubhe")
            }
        }
        mavenLocal()
        mavenCentral()
        maven("https://maven.neoforged.net/releases")
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://maven.createmod.net")
        flatDir {
            dirs(rootProject.file("libs"))
        }
    }

    java {
        toolchain.languageVersion = JavaLanguageVersion.of(25)
        withSourcesJar()
    }

    dependencies {
        api("dev.anvilcraft.lib:anvillib-network-neoforge-26.4:${anvillibVersion}")
        api("dev.anvilcraft.lib:anvillib-config-neoforge-26.4:${anvillibVersion}")
        api("dev.anvilcraft.lib:anvillib-codec-neoforge-26.4:${anvillibVersion}")
        api("dev.anvilcraft.lib:anvillib-util-neoforge-26.4:${anvillibVersion}")
        api("dev.anvilcraft.lib:anvillib-rendering-neoforge-26.4:${anvillibVersion}")
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(25)
    }

    tasks.withType<Jar> {
        from(rootProject.file("LICENSE")) {
            rename { "${it}_${"mod_name"()}" }
        }
    }

    tasks.jar {
        manifest.attributes(
            mapOf(
                "Specification-Title" to "mod_name"(),
                "Specification-Vendor" to "mod_author"(),
                "Specification-Version" to project.version,
                "Implementation-Title" to project.name,
                "Implementation-Version" to project.version,
                "Implementation-Vendor" to "mod_author"(),
                "Built-On-Minecraft" to "minecraft_version"(),
                "Git-Hash" to "\"$gitHash\"",
            )
        )
    }

    tasks.processResources {
        val expandProps = mapOf(
            "version" to project.version,
            "group" to project.group,
            "minecraft_version" to "minecraft_version"(),
            "minecraft_version_range" to "minecraft_version_range"(),
            "neo_version" to "neo_version"(),
            "neo_version_range" to "neo_version_range"(),
            "loader_version_range" to "loader_version_range"(),
            "anvillib_version_range" to "anvillib_version_range"(),
            "flywheel_version_range" to "flywheel_version_range"(),
            "mod_name" to "mod_name"(),
            "mod_author" to "mod_author"(),
            "mod_credit" to "mod_credit"(),
            "mod_id" to "mod_id"(),
            "mod_homepage" to "mod_homepage"(),
            "mod_source" to "mod_source"(),
            "mod_issues" to "mod_issues"(),
            "mod_description" to "mod_description"(),
            "mod_license" to "mod_license"()
        )

        filesMatching(setOf("pack.mcmeta", "META-INF/neoforge.mods.toml", "*.mixins.json")) {
            expand(expandProps)
        }
        inputs.properties(expandProps)

        doLast {
            fileTree(outputs.files.asPath) {
                include("**/*.json", "**/*.mcmeta")
            }.forEach { file ->
                file.writeText(JsonOutput.toJson(JsonSlurper().parse(file)))
            }
        }
    }

    val newMavenCords = "${project.group}:${project.name}:${project.version}"
    val oldMavenCords = fun(): String {
        val oldLoaderName = when (val name = project.name.split("-")[1]) {
            "neoforge" -> "NeoForge"
            else -> name.replaceFirstChar { it.uppercase() }
        }
        val oldArtifactId = "${"mod_name"()}-$oldLoaderName-${"minecraft_version"()}"
        val oldVersion = "${"mod_version"()}.${buildNumber ?: "0"}"
        return "${project.group}:$oldArtifactId:$oldVersion"
    }()

    configurations.configureEach {
        outgoing {
            capability(newMavenCords)
            capability(oldMavenCords)
        }
    }

    publishing {
        publications.create<MavenPublication>("maven${capitalizedName}") {
            from(components["java"])
        }
    }

    // from here down is platform configuration
    if (project.path == ":ponder-common") {
        return@subprojects
    }

    configurations {
        create("commonJava") {
            isCanBeResolved = true
        }
        create("commonResources") {
            isCanBeResolved = true
        }
    }

    dependencies {
        compileOnly(project(":ponder-common"))
        "commonJava"(project(path = ":ponder-common", configuration = "commonJava"))
        "commonResources"(project(path = ":ponder-common", configuration = "commonResources"))
    }

    tasks.named<JavaCompile>("compileJava") {
        dependsOn(configurations["commonJava"])
        source(configurations["commonJava"])
    }

    tasks.processResources {
        dependsOn(configurations["commonResources"])
        from(configurations["commonResources"])
    }

    tasks.named<Jar>("sourcesJar") {
        dependsOn(configurations["commonJava"])
        from(configurations["commonJava"])
        dependsOn(configurations["commonResources"])
        from(configurations["commonResources"])
    }
}

fun calculateGitHash(): String {
    try {
        val output = providers.exec {
            commandLine("git", "rev-parse", "HEAD")
        }
        return output.standardOutput.asText.get().trim()
    } catch (_: Throwable) {
        return "unknown"
    }
}

fun hasUnstaged(): Boolean {
    try {
        val output = providers.exec {
            commandLine("git", "status", "--porcelain")
        }
        val result = output.standardOutput.asText.get().replace("/M gradlew(\\.bat)?/", "").trim()
        return result.isNotEmpty()
    } catch (_: Throwable) {
        return false
    }
}

operator fun String.invoke(): String {
    return rootProject.ext[this] as? String
        ?: throw IllegalStateException("Property $this is not defined")
}
