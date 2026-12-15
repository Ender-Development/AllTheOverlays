/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.expandtooltips

import net.minecraft.client.gui.GuiScreen
import net.minecraft.init.Blocks
import net.minecraft.item.ItemEnchantedBook
import net.minecraft.util.text.TextFormatting
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.entity.player.ItemTooltipEvent
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.utils.extensions.textFormat
import org.ender_development.alltheoverlays.utils.extensions.toPrettyJson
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
        if (AllTheOverlaysConfig.EXPANDTOOLTIPS.expandNbt && event.flags.isAdvanced && event.itemStack.hasTagCompound()) {
            if (GuiScreen.isShiftKeyDown()) {
                event.toolTip.add("tooltip.alltheoverlays.nbt".translate().textFormat(TextFormatting.BOLD))
                if (AllTheOverlaysConfig.EXPANDTOOLTIPS.formatNbt) {
                    event.toolTip.addAll(
                        event.itemStack.tagCompound?.toPrettyJson()?.lines() ?: listOf(
                            "tooltip.alltheoverlays.nbterror".translate().textFormat(TextFormatting.RED),
                        ),
                    )
                } else {
                    event.toolTip.add(event.itemStack.tagCompound?.toString().orEmpty())
                }
            } else {
                event.toolTip.add("tooltip.alltheoverlays.shift".translate())
            }
        }
    }
}
