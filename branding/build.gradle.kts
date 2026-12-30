import java.awt.Color

plugins {
    id("freecam.svg")
}

val sourceDir = layout.projectDirectory.dir("src/main")
val iconBackground = Color(0x16131c)
val iconForeground = Color(0xf97316)

val Color.xmlHexRgb
    get() = (rgb and 0xffffff).toHexString(HexFormat {
        number {
            prefix = "#"
            minLength = 6
            removeLeadingZeros = true
        }
    })

val styleSheetTask = tasks.register("iconStyleSheet") {
    description = "Generate the icon's CSS stylesheet"
    inputs.properties("foreground" to iconForeground)
    outputs.file(layout.buildDirectory.file("resources/icon.css"))
    doLast {
        outputs.files.singleFile.apply {
            writeText("svg { color: ${iconForeground.xmlHexRgb}; }")
        }
    }
}

svg.exportPngMatrix("icon", 24, 32, 48, 64, 96, 100, 128, 192, 256, 512, 1024) {
    source = sourceDir.file("icon.svg")
    userStylesheet = styleSheetTask.map { it.outputs.files.singleFile }
    backgroundColor = iconBackground
}
