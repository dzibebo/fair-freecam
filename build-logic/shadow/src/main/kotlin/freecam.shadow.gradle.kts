import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import net.xolt.freecam.shadow.tasks.NormalizeShadowBundleTask

plugins {
    id("com.gradleup.shadow")
}

val bundle = configurations.create("bundle") {
    isCanBeResolved = true
    isCanBeConsumed = false
    isTransitive = false
}

val normalizeShadowBundleTask = tasks.register<NormalizeShadowBundleTask>("normalizeShadowBundle") {
    description = "Normalize dependencies before bundling with Shadow"
    inputFiles.from(bundle)
}

tasks.named<Jar>("jar") {
    archiveClassifier = "minimal"
}

val shadowJar = tasks.named<ShadowJar>("shadowJar") {
    archiveClassifier = null

    configurations = emptySet()
    from(normalizeShadowBundleTask.map { it.outputFiles })

    duplicatesStrategy = DuplicatesStrategy.FAIL
    failOnDuplicateEntries = true
}

configurations {
    named("apiElements") {
        outgoing.artifacts.clear()
        outgoing.artifact(shadowJar)
    }
    named("runtimeElements") {
        outgoing.artifacts.clear()
        outgoing.artifact(shadowJar)
    }
}
