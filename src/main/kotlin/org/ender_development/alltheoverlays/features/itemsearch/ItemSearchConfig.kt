/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch

import net.minecraftforge.common.config.Config

class ItemSearchConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should the overlay be shown by default?")
    var onByDefault = false

    @JvmField
    @Config.Comment("Text Box Color. Format: #RRGGBBAA")
    var colorText = "#FFFF00FF"
}
