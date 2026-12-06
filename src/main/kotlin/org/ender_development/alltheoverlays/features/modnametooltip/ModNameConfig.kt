/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.modnametooltip

import net.minecraftforge.common.config.Config

class ModNameConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should the format defined in JEI / HEI be used?")
    var mimicJei = true

    @JvmField
    @Config.Comment("The format of the mod name tooltip. Keys must be valid TextFormatting names.")
    var format = "dark_purple bold italic"
}
