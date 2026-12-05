/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.lightoverlay

import net.minecraftforge.common.config.Config
import org.ender_development.alltheoverlays.utils.enums.TextColor

class LightOverlayConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should the overlay be shown by default?")
    var onByDefault = false

    @JvmField
    @Config.Comment("Range of the lightoverlay (positive Y)")
    var upRange = 4

    @JvmField
    @Config.Comment("Range of the lightoverlay (negative Y)")
    var downRange = 16

    @JvmField
    @Config.Comment("Range of the lightoverlay (Horizontal N,E,S,W)")
    var horizontalRange = 16

    @JvmField
    @Config.Comment("Ignore if there in no 2 Block space to spawn. (Less lag if true)")
    var ignoreLayer = false

    @JvmField
    @Config.Comment("Ignore if mobs can actually spawn and just go by light value")
    var ignoreSpawn = false

    @JvmField
    @Config.Comment("Minimum save light level where no mobs can spawn")
    var saveLevel = 8

    @JvmField
    @Config.Comment("Should the cross on top of each block be displayed?")
    var showCross = true

    @JvmField
    @Config.Comment("Color the X that marks 'Spawns always possible'. Format: #RRGGBBAA")
    var spawnAlwaysColor = "#FF0000FF"

    @JvmField
    @Config.Comment("Color the X that marks 'Spawns at night possible'. Format: #RRGGBBAA")
    var spawnNightColor = "#FFFF00FF"

    @JvmField
    @Config.Comment("Line width for spawn indication")
    var spawnLineWidth = 2f

    @JvmField
    @Config.Comment("Should the actual light level (0 - 15) be displayed?")
    var showLightLevel = true

    @JvmField
    @Config.Comment("Light level text color - spawns not possible")
    var lightLevelTextSafe = TextColor.GREEN

    @JvmField
    @Config.Comment("Light level text color - spawns possible at night")
    var lightLevelTextNight = TextColor.YELLOW

    @JvmField
    @Config.Comment("Light level text color - spawns always possible")
    var lightLevelTextAlways = TextColor.RED
}
