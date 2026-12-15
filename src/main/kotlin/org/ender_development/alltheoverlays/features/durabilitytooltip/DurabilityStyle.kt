/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.durabilitytooltip

import net.minecraft.util.text.TextFormatting
import org.ender_development.alltheoverlays.AllTheOverlaysConfig

enum class DurabilityStyle {
    BASE,
    GOLD,
    DYNAMIC,
    ;

    fun colorize(durability: Int, max: Int): TextFormatting = when (this) {
        BASE -> AllTheOverlaysConfig.DURABILTYTOOLTIP.colorBase.mcColor

        GOLD -> TextFormatting.GOLD

        DYNAMIC -> when {
            durability >= .9 * max -> TextFormatting.DARK_GREEN
            durability >= .7 * max -> TextFormatting.GREEN
            durability >= .5 * max -> TextFormatting.WHITE
            durability >= .3 * max -> TextFormatting.GOLD
            durability >= .1 * max -> TextFormatting.RED
            else -> TextFormatting.DARK_RED
        }
    }

    fun format(text: String, durability: Int, max: Int): String = "${colorize(durability, max)}$text${TextFormatting.RESET}"
}
