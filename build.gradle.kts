plugins {
    id("fabric-loom") version "1.18-SNAPSHOT"
    id("ploceus") version "1.18-SNAPSHOT"
}

val minecraftVersion = property("minecraft_version").toString()
version = "${property("mod_version")}+$minecraftVersion"
base.archivesName = "fireworktoggle"

val oneconfig: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().compileClasspath + sourceSets.main.get().output
}

configurations.named("oneconfigCompileClasspath") {
    attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 21)
}

repositories {
    maven("https://repo.polyfrost.org/releases") { name = "Polyfrost" }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(ploceus.featherMappings(property("feather_build").toString()))
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    ploceus.dependOsl(property("osl_version").toString())

    // OneConfig needs Java 21, so its page is compiled on its own and only loaded when OneConfig is installed.
    "oneconfigCompileOnly"("org.polyfrost.oneconfig:config:${property("oneconfig_version")}") { isTransitive = false }
    "oneconfigCompileOnly"("org.polyfrost.oneconfig:config-impl:${property("oneconfig_version")}") { isTransitive = false }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = 8
    }
    named<JavaCompile>("compileOneconfigJava") {
        options.release = 21
    }
    processResources {
        val props = mapOf("version" to project.version.toString())
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }
    }
    jar {
        from(oneconfig.output)
    }
}
