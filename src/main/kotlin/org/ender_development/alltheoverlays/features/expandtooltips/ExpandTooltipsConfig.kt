/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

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

    @JvmField
    @Config.Comment("Show the NBT value in the advanced tooltip")
    var nbtExpand = true

    @JvmField
    @Config.Comment("Should the NBT content be formatted?")
    var nbtFormat = true

    @JvmField
    @Config.Comment("Display the NBT size in the tooltip")
    var nbtSize = true

    @JvmField
    @Config.Comment("Display additional info when pressing ALT")
    var altInfo = true
}
