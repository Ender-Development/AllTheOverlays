/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.fthree

import net.minecraftforge.common.config.Config

class F3Config {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Sections to be removed from the F3 screen")
    var sectionDisable = arrayOf(
        "Valkyrie",
        "ASM",
        "Stellar",
        "All:",
        "Solid:",
        "Cutout:",
        "Cutout Mipped:",
        "Translucent:",
        "Total:",
    )

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Custom text-to-color mappings. Format: 'key:color'")
    var sectionColor = arrayOf(
        "fps:green",
        "Mem:aqua",
        "Java:aqua",
        "lwjgl:aqua",
        "Allocated:aqua",
        "Intel:dark_blue",
        "NVIDIA:dark_green",
        "AMD:dark_red",
    )
}
