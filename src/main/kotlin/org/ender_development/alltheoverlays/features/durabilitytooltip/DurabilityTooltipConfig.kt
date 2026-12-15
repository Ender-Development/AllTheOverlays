/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.durabilitytooltip

import net.minecraftforge.common.config.Config
import org.ender_development.alltheoverlays.utils.enums.TextColor

class DurabilityTooltipConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.Comment("Show tooltip even when tool is undamaged?")
    var undamaged = true

    @JvmField
    @Config.Comment("Show tooltip even when tool is broken?")
    var broken = true

    @JvmField
    @Config.Comment("Format of the durability tooltip")
    var format = DurabilityFormat.NUMBER

    @JvmField
    @Config.Comment("Base color of the durability tooltip")
    var colorBase = TextColor.GRAY

    @JvmField
    @Config.Comment("How to colorize the durability part?")
    var colorStyle = DurabilityStyle.DYNAMIC

    @JvmField
    @Config.Comment("Should the durability tooltip only be added to vanilla tools?")
    var vanillaOnly = false

    @JvmField
    @Config.Comment("Mods that won't display the durability tooltip.")
    var blacklistMod = arrayOf(
        "tconstruct",
    )

    @JvmField
    @Config.Comment("Items that won't display the durability tooltip. Format: mod:item")
    var blacklistItem = arrayOf<String>()
}
