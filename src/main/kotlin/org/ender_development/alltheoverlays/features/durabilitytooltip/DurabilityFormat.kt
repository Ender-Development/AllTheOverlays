/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.durabilitytooltip

import net.minecraft.client.Minecraft
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.utils.extensions.translate

enum class DurabilityFormat {
    NUMBER,
    TEXT,
    BAR,
    ;

    fun format(tooltip: MutableList<String>, durability: Int, max: Int) {
        when (this) {
            NUMBER -> tooltip.add(
                AllTheOverlaysConfig.DURABILTYTOOLTIP.colorBase.mcColor.toString() +
                    "tooltip.alltheoverlays.numbers.durability".translate(
                        AllTheOverlaysConfig.DURABILTYTOOLTIP.colorStyle.format(
                            if (durability == max) {
                                "tooltip.alltheoverlays.numbers.full_durability".translate(max)
                            } else {
                                "tooltip.alltheoverlays.numbers.damaged".translate(durability, max)
                            },
                            durability,
                            max,
                        ),
                    ),
            )

            TEXT -> tooltip.add(
                AllTheOverlaysConfig.DURABILTYTOOLTIP.colorBase.mcColor.toString() +
                    "tooltip.alltheoverlays.text.durability".translate(
                        AllTheOverlaysConfig.DURABILTYTOOLTIP.colorStyle.format(DurabilityStage.of(max - durability, max).localized(), durability, max),
                    ),
            )

            BAR -> {
                val font = Minecraft.getMinecraft().fontRenderer
                val full = "tooltip.alltheoverlays.bar.full".translate()
                val empty = "tooltip.alltheoverlays.bar.empty".translate()

                val fullW = font.getStringWidth(full).coerceAtLeast(1)
                val emptyW = font.getStringWidth(empty).coerceAtLeast(1)
                val prefixW = font.getStringWidth("tooltip.alltheoverlays.bar.bar_line".translate(""))
                val totalPx = (tooltip.maxOf { font.getStringWidth(it) } - prefixW).coerceAtLeast(0)

                val fillPx = (durability.toLong() * totalPx / max).toInt().coerceIn(0, totalPx)
                val fullCount = fillPx / fullW
                val emptyCount = (totalPx - fullCount * fullW) / emptyW

                val bar = full.repeat(fullCount) + empty.repeat(emptyCount)
                tooltip.add(AllTheOverlaysConfig.DURABILTYTOOLTIP.colorBase.mcColor.toString() + "tooltip.alltheoverlays.bar.durability".translate())
                tooltip.add(AllTheOverlaysConfig.DURABILTYTOOLTIP.colorStyle.format("tooltip.alltheoverlays.bar.bar_line".translate(bar), durability, max))
            }
        }
    }
}
