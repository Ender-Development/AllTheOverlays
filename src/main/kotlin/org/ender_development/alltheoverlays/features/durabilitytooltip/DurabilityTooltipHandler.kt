/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.durabilitytooltip

import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.entity.player.ItemTooltipEvent
import net.minecraftforge.fml.client.event.ConfigChangedEvent
import net.minecraftforge.fml.common.Loader
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference

class DurabilityTooltipHandler {
    companion object {
        fun init() = MinecraftForge.EVENT_BUS.register(DurabilityTooltipHandler())
    }

    val blacklistMods = mutableSetOf<String>()
    val blacklistItems = mutableSetOf<Item>()

    @SubscribeEvent
    fun onConfigChanged(event: ConfigChangedEvent) {
        if (event.modID == Reference.MOD_ID) {
            blacklistMods.clear()
            blacklistItems.clear()
        }
    }

    @SubscribeEvent
    fun onItemTooltip(event: ItemTooltipEvent) {
        if (event.flags.isAdvanced) return
        blacklistMods.apply {
            if (isNotEmpty()) return@apply
            addAll(AllTheOverlaysConfig.DURABILTYTOOLTIP.blacklistMod.filter { Loader.isModLoaded(it) })
        }
        blacklistItems.apply {
            if (isNotEmpty()) return@apply
            addAll(AllTheOverlaysConfig.DURABILTYTOOLTIP.blacklistItem.mapNotNull { Item.getByNameOrId(it) })
        }
        val stack = event.itemStack
        if (!shouldShowDurability(stack)) return
        AllTheOverlaysConfig.DURABILTYTOOLTIP.format.format(event.toolTip, stack.maxDamage - stack.itemDamage, stack.maxDamage)
    }

    private fun shouldShowDurability(item: ItemStack): Boolean = when {
        !item.isItemStackDamageable || blacklistItems.contains(item.item) || blacklistMods.contains(item.item.registryName!!.namespace) -> false
        AllTheOverlaysConfig.DURABILTYTOOLTIP.vanillaOnly && item.item.registryName!!.namespace != "minecraft" -> false
        !AllTheOverlaysConfig.DURABILTYTOOLTIP.undamaged && !item.isItemDamaged -> false
        !AllTheOverlaysConfig.DURABILTYTOOLTIP.broken && item.maxDamage - item.itemDamage == 0 -> false
        else -> true
    }
}
