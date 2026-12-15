/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.expandtooltips

import net.minecraft.init.Blocks
import net.minecraft.item.ItemEnchantedBook
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.entity.player.ItemTooltipEvent
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.utils.extensions.translate
import kotlin.math.log2

class ExpandTooltipsHandler {
    companion object {
        fun init() = MinecraftForge.EVENT_BUS.register(ExpandTooltipsHandler())
    }

    @SubscribeEvent
    fun onItemTooltip(event: ItemTooltipEvent) {
        val stack = event.itemStack
        if (AllTheOverlaysConfig.EXPANDTOOLTIPS.anvilUse && (stack.isItemEnchantable || stack.isItemEnchanted || stack.item is ItemEnchantedBook)) {
            val uses = log2(stack.repairCost + 1.0).toInt()
            if (uses > 0) {
                event.toolTip.add("")
                event.toolTip.add("${"tooltip.alltheoverlays.anviluse".translate(Blocks.ANVIL.localizedName)} ${log2(stack.repairCost + 1.0).toInt()}")
            }
        }
    }
}
