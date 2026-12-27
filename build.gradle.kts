plugins {
    id("fabric-loom") version "1.11-SNAPSHOT"
    `maven-publish`
}

val modVersion = "1.0.0"
val mavenGroup = "com.solstice"
val archivesBaseName = "solstice-client"

version = modVersion
group = mavenGroup

base {
    archivesName.set(archivesBaseName)
}

val targetJavaVersion = 21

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
    minecraft("com.mojang:minecraft:1.21.11")
    mappings("net.fabricmc:yarn:1.21.11+build.1:v2")
    modImplementation("net.fabricmc:fabric-loader:0.16.10")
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
