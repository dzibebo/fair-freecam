import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import dev.kikugie.stonecutter.controller.StonecutterControllerExtension
import dev.kikugie.stonecutter.data.tree.ProjectNode
import net.xolt.freecam.model.ModMetadata
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType

internal val Project.meta get() = extensions.getByType<ModMetadata>()

internal val Project.stonecutter get() = extensions.getByType<StonecutterBuildExtension>()

internal val Project.stonecutterController get() = extensions.getByType<StonecutterControllerExtension>()

val Project.commonNode: ProjectNode get() = requireNotNull(stonecutter.node.sibling("common")) {
    "No common project for $project"
}
