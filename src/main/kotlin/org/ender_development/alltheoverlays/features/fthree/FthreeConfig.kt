package org.ender_development.alltheoverlays.features.fthree

import net.minecraftforge.common.config.Config

class FthreeConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should the background be remove?")
    var removeBackground = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Sections to be removed from the F3 screen")
    var sectionDisable = mutableListOf<String>()

    @Config.Comment(
            "Custom text-to-color mappings.",
            "Format each entry as 'key:color'.",
            "Supported colors: BLACK, DARK_BLUE, DARK_GREEN, DARK_AQUA, DARK_RED, DARK_PURPLE, GOLD, GRAY, DARK_GRAY, BLUE, GREEN, AQUA, RED, LIGHT_PURPLE, YELLOW, WHITE."
    )
    var sectionColor = mutableListOf<String>()

}
