/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.chunkbounds

import net.minecraftforge.common.config.Config
import org.ender_development.alltheoverlays.utils.enums.GuiPosition

class ChunkBoundsConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should the overlay be shown by default?")
    var defaultMode = RenderMode.NONE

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

    @JvmField
    @Config.Comment("Region Overlay Position")
    var position = GuiPosition.TOP_RIGHT

    @JvmField
    @Config.Comment("Region Overlay X Offset")
    var overlayOffsetX = 10

    @JvmField
    @Config.Comment("Region Overlay Y Offset")
    var overlayOffsetY = 10
}
