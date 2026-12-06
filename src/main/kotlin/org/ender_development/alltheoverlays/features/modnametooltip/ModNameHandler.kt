/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.modnametooltip

import mezz.jei.startup.ForgeModIdHelper
import net.minecraft.util.text.TextFormatting
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.entity.player.ItemTooltipEvent
import net.minecraftforge.fml.common.Loader
import net.minecraftforge.fml.common.eventhandler.EventPriority
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import org.ender_development.alltheoverlays.AllTheOverlaysConfig

class ModNameHandler {
    companion object {
        fun init() = MinecraftForge.EVENT_BUS.register(ModNameHandler())
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    fun onItemTooltip(event: ItemTooltipEvent) {
        val stack = event.itemStack
        if (stack.isEmpty) return
        val modId = stack.item.registryName?.namespace ?: stack.item.getCreatorModId(stack) ?: return
        val modName = Loader.instance().indexedModList[modId]?.name ?: return
        val formatted = formatModName(modName)
            .takeUnless { Loader.isModLoaded("jei") && AllTheOverlaysConfig.MODNAMETOOLTIP.mimicJei }
            ?: ForgeModIdHelper.getInstance().getFormattedModNameForModId(modId)
            ?: "${TextFormatting.RED}ERROR WHEN GETTING MODNAME FORMATTING!"
        event.toolTip.takeUnless { isNamePresent(formatted, it) }?.apply { add(formatted) }
    }

    private fun isNamePresent(mod: String, tooltip: List<String>): Boolean = tooltip.size > 1 && mod == TextFormatting.getTextWithoutFormattingCodes(tooltip.last())

    private fun formatModName(mod: String): String {
        val format = AllTheOverlaysConfig.MODNAMETOOLTIP.format.lowercase().split(" ").map { TextFormatting.getValueByName(it) }.filterNotNull().toSet()
        val colors = format.filter { it.isColor }.toSet()
        val rest = format - colors
        return "${colors.joinToString("")}${rest.joinToString("")}$mod${TextFormatting.RESET}"
    }
}
