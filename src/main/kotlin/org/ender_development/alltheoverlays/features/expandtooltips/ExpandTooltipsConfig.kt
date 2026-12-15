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
    @Config.Comment("Show the nbt value in the advanced tooltip")
    var expandNbt = true

    @JvmField
    @Config.Comment("Should the nbt content be formatted?")
    var formatNbt = true
}
