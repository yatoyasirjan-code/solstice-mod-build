plugins {
    id("fabric-loom") version "1.9-SNAPSHOT"
    `maven-publish`
}

val modVersion = (findProperty("mod_version") as String?) ?: "1.0.0"
val mavenGroup = (findProperty("maven_group") as String?) ?: "com.solstice"
val archivesBaseName = (findProperty("archives_base_name") as String?) ?: "solstice-client"

version = modVersion
group = mavenGroup

base {
    archivesName.set(archivesBaseName)
}

val targetJavaVersion = 21

repositories {
    // Fabric Loom adds the required repositories by default.
}

loom {
    splitEnvironmentSourceSets()

    mods {
        create("solstice-client") {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets.getByName("client"))
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${(findProperty("minecraft_version") as String?) ?: "1.21.11"}")
    mappings("net.fabricmc:yarn:${(findProperty("yarn_mappings") as String?) ?: "1.21.11+build.1"}:v2")
    modImplementation("net.fabricmc:fabric-loader:${(findProperty("loader_version") as String?) ?: "0.16.10"}")
    modImplementation("net.fabricmc:fabric-api:${(findProperty("fabric_version") as String?) ?: "0.119.2+1.21.11"}")
}

tasks.processResources {
    inputs.property("version", project.version)

    filesMatching("fabric.mod.json") {
        expand(mapOf("version" to project.version))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(targetJavaVersion)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(targetJavaVersion))
    }
    withSourcesJar()
}

tasks.named<Jar>("jar") {
    from("LICENSE") {
        rename { "${it}_${base.archivesName.get()}" }
    }
}
