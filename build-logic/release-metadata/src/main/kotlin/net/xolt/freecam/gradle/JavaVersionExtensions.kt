package net.xolt.freecam.gradle

import net.xolt.freecam.model.ProjectReleaseMetadata
import org.gradle.api.JavaVersion

fun JavaVersion.toReleaseMetadataSlug() =
    "java_$majorVersion"
