package org.ender_development.alltheoverlays.features.expandtooltips

import net.minecraftforge.common.config.Config

class ExpandTooltipsConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.Comment("Show how many times an item has been crafted in an anvil")
    var anvilUse = true
}
