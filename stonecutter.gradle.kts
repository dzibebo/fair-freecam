plugins {
    id("freecam.api")
    id("freecam.release-metadata")
    id("dev.kikugie.stonecutter")
    id("freecam.shadow") apply false
}

stonecutter active "26.4"

stonecutter parameters {
    val meta = node.project.meta

    meta.deps.asSequence()
        .filter { (key, value) ->
            value.isNotBlank()
        }
        .map { (key, value) ->
            key to when (key) {

                "neoforge_version" ->
                    "(.+)-pr-(\\d+)-.*".toRegex()
                        .matchEntire(value)
                        ?.destructured
                        ?.let { (base, pr) ->
                            "$base-pr-$pr"
                        } ?: value
                else -> value
            }
        }
        .filter { (key, value) ->
            try {
                sc.parse(value)
                true
            } catch (e: IllegalArgumentException) {
                val message = sequenceOf(
                    node.project.path,
                    "Cannot register stonecutter dependency '$key'",
                    e.message,
                ).filterNot { it.isNullOrBlank() }.joinToString(": ")
                logger.error(message)
                false
            }
        }
        .map { (key, value) ->
            key.removeSuffix("_version") to value
        }
        .forEach { (key, value) ->
            dependencies[key] = value
        }

    dependencies["java"] = when {
        current.parsed >= "26.0" -> JavaVersion.VERSION_25
        current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
        current.parsed >= "1.18" -> JavaVersion.VERSION_17
        current.parsed >= "1.17" -> JavaVersion.VERSION_16
        else -> JavaVersion.VERSION_1_8
    }.majorVersion

    meta.deps["cloth"]?.let { version ->
        constants["cloth_dependencies"] = sc.eval(version, ">=8.4")
    }

    replacements {
        string(current.parsed >= "26.3-0") {
            replace("InputConstants.Type.KEYSYM", "InputConstants.Type.KEYBOARD")
        }
    }
}

dependencies {
    sequenceOf("fabric")
        .mapNotNull { sc.tree[it] }
        .flatMap { it.nodes }
        .forEach {
            releaseMetadata(project(it.project.path, configuration = "releaseMetadataElements"))
        }
}

tasks.register("chiseledBuild") {
    group = "project"
    dependsOn(stonecutter.tasks.named("build"))

    doLast {
        val artifactsDir = rootProject.layout.projectDirectory.dir("artifacts").asFile
        artifactsDir.deleteRecursively()
        artifactsDir.mkdirs()

        for (node in stonecutter.tree.nodes) {
            val loader = node.branch.id

            if (loader in setOf("common", "cloth-config", "")) continue

            val mcVersion = node.metadata.version
            val libsDir = node.project.layout.buildDirectory.dir("libs").get().asFile
            if (!libsDir.exists()) continue

            val dest = File(artifactsDir, "$mcVersion/$loader")
            dest.mkdirs()

            libsDir.listFiles()
                ?.filter { it.extension == "jar" && "-dev" !in it.name }
                ?.forEach { it.copyTo(File(dest, it.name), overwrite = true) }
        }
    }
}
tasks.named<Wrapper>("wrapper") {

    distributionType = Wrapper.DistributionType.ALL
    gradleVersion = "9.9.3"
}
