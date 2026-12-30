plugins {
    idea
    `java-library`
    `maven-publish`
}

version = "${meta.loader}-${meta.version}+mc${meta.mc}"
base {
    archivesName = meta.id
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = meta.javaVersion
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(meta.javaVersion)
    withSourcesJar()
}

tasks.named<Jar>("jar") {
    from(rootDir.resolve("LICENSE")) {
        rename { "${meta.id}.$it" }
    }
}

repositories {
    exclusiveContent {
        forRepository {
            maven("https://maven.fabricmc.net") { name = "Fabric" }
        }
        filter { includeGroupAndSubgroups("net.fabricmc") }
    }
    exclusiveContent {
        forRepository {
            maven("https://repo.spongepowered.org/repository/maven-public") { name = "Sponge" }
        }
        filter { includeGroupAndSubgroups("org.spongepowered") }
    }
    exclusiveContent {
        forRepositories(
            maven("https://maven.shedaniel.me") { name = "Shedaniel" },
            maven("https://maven.architectury.dev" ) { name = "Architectury" },
        )
        filter { includeGroup("me.shedaniel.cloth") }
    }
    exclusiveContent {
        forRepositories(
            maven("https://maven.gnomecraft.net/releases") { name = "GnomeCraft" },
            maven("https://maven.terraformersmc.com") { name = "TerraformersMC" },
        )
        filter { includeGroup("com.terraformersmc") }
    }

    findByName("MavenCentralLWJGL") ?: exclusiveContent {
        forRepositories(mavenCentral { name = "MavenCentralLWJGL" })
        filter { includeVersionByRegex("""org\.lwjgl""", ".*", """^(?!.*-mojang).*""") }
    }

    withType<MavenArtifactRepository>().configureEach {
        if (url.host == "maven.kikugie.dev") {
            content { includeGroupAndSubgroups("dev.kikugie") }
        }
    }

    mavenCentral()
}

val extraResources = configurations.create("extraResources") {
    description = "Additional resources added to processResources."
    isCanBeConsumed = false
    isCanBeResolved = true
}

tasks.processResources {
    from(extraResources)
    dependsOn(tasks.named("stonecutterGenerate"))
}
