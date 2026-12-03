package org.ender_development.alltheoverlays.chunkbounds

import net.minecraftforge.common.config.Config

class ChunkBoundsConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should the overlay be shown by default?")
    var onByDefault = RenderMode.NONE

    @JvmField
    @Config.Comment("Radius (in Chunks) to show the edges (red line)")
    var radius = 1

    @JvmField
    @Config.Comment("Show the middle of the current Chunk (yellow line)")
    var middle = true

    @JvmField
    @Config.Comment("Color for the chunk edges. Format: #RRGGBBAA")
    var edgeColor = "#FF0000FF"

    @JvmField
    @Config.Comment("Color for the chunk grid. Format: #RRGGBBAA")
    var gridColor = "#00FF00FF"

    @JvmField
    @Config.Comment("Color for the middle chunk line. Format: #RRGGBBAA")
    var middleColor = "#FFFF00FF"

    @JvmField
    @Config.Comment("Line width for chunk boundaries")
    var boundsLineWidth = 2f
}
