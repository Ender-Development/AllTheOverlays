/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.expandtooltips

import io.netty.buffer.Unpooled
import net.minecraft.client.gui.GuiScreen
import net.minecraft.init.Blocks
import net.minecraft.item.Item
import net.minecraft.item.ItemEnchantedBook
import net.minecraft.item.ItemStack
import net.minecraft.network.PacketBuffer
import net.minecraft.util.text.TextFormatting
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.entity.player.ItemTooltipEvent
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.oredict.OreDictionary
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.utils.extensions.textFormat
import org.ender_development.alltheoverlays.utils.extensions.toPrettyJson
import org.ender_development.alltheoverlays.utils.extensions.translate
import java.util.Locale
import kotlin.math.log2

class ExpandTooltipsHandler {
    companion object {
        fun init() = MinecraftForge.EVENT_BUS.register(ExpandTooltipsHandler())

        private const val NBT_WARN_THRESHOLD = 2_000_000L
        private const val NBT_HARD_LIMIT = 2_097_152L
    }

    var cacheItemStack: ItemStack = ItemStack.EMPTY
    var cacheNbtSize = 0

    @SubscribeEvent
    fun onItemTooltip(event: ItemTooltipEvent) {
        val stack = event.itemStack
        val tt = event.toolTip
        if (AllTheOverlaysConfig.EXPANDTOOLTIPS.anvilUse) anvilUse(tt, stack)
        // Advanced Tooltip Section
        if (!event.flags.isAdvanced) return
        if (AllTheOverlaysConfig.EXPANDTOOLTIPS.altInfo) altInfo(tt, stack)
        // NBT Section
        if (!stack.hasTagCompound()) return
        if (AllTheOverlaysConfig.EXPANDTOOLTIPS.nbtExpand) nbtExpand(tt, stack)
        if (AllTheOverlaysConfig.EXPANDTOOLTIPS.nbtSize) nbtSize(tt, stack)
    }

    private fun anvilUse(tt: MutableList<String>, stack: ItemStack) {
        if (!stack.isItemEnchantable && !stack.isItemEnchanted && stack.item !is ItemEnchantedBook) return
        val uses = log2(stack.repairCost + 1.0).toInt()
        if (uses > 0) {
            tt.add("")
            tt.add("tooltip.alltheoverlays.anvil.use".translate(Blocks.ANVIL.localizedName, uses))
        }
    }

    private fun altInfo(tt: MutableList<String>, stack: ItemStack) {
        if (GuiScreen.isAltKeyDown()) {
            val none = "tooltip.alltheoverlays.alt.none".translate()
            tt.add("tooltip.alltheoverlays.alt.info".translate())
            tt.add("tooltip.alltheoverlays.alt.ore".translate())
            OreDictionary.getOreIDs(stack)
                .takeIf { it.isNotEmpty() }
                ?.map { OreDictionary.getOreName(it) }
                ?.sorted()
                ?.forEach { tt.add(it.prependIndent().textFormat(TextFormatting.DARK_GRAY)) }
                ?: tt.add(none)
            tt.add("tooltip.alltheoverlays.alt.code".translate())
            tt.add(Item.REGISTRY.getNameForObject(stack.item)?.toString()?.prependIndent()?.textFormat(TextFormatting.DARK_GRAY) ?: none)
            tt.add("tooltip.alltheoverlays.alt.local".translate())
            tt.add(stack.item.translationKey.prependIndent().textFormat(TextFormatting.DARK_GRAY))
            tt.add("tooltip.alltheoverlays.alt.meta".translate())
            val meta = stack.metadata
            val max = stack.maxDamage
            tt.add("$meta${if (max > 0) "/$max" else ""}".prependIndent().textFormat(TextFormatting.DARK_GRAY))
            if (stack.item.translationKey != stack.item.getTranslationKey(stack)) {
                tt.add("tooltip.alltheoverlays.alt.meta.local".translate())
                tt.add(stack.item.getTranslationKey(stack).prependIndent().textFormat(TextFormatting.DARK_GRAY))
            }
        } else {
            tt.add("tooltip.alltheoverlays.alt".translate())
        }
    }

    private fun nbtSize(tt: MutableList<String>, stack: ItemStack) {
        if (cacheItemStack != stack) cacheNbtSize = PacketBuffer(Unpooled.buffer()).writeCompoundTag(stack.tagCompound).writerIndex()
        cacheItemStack = stack
        val text = when {
            cacheNbtSize < 1_000 -> "$cacheNbtSize B"
            cacheNbtSize < 1_000_000 -> String.format(Locale.ROOT, "%.1f KB", cacheNbtSize / 1_000.0)
            else -> String.format(Locale.ROOT, "%.2f MB", cacheNbtSize / 1_000_000.0)
        }
        val color = when {
            cacheNbtSize > NBT_HARD_LIMIT -> TextFormatting.DARK_RED
            cacheNbtSize > NBT_WARN_THRESHOLD -> TextFormatting.RED
            cacheNbtSize > 1_000_000 -> TextFormatting.GOLD
            else -> TextFormatting.DARK_GREEN
        }
        tt.add("tooltip.alltheoverlays.nbt.size".translate(text.textFormat(color)))
    }

    private fun nbtExpand(tt: MutableList<String>, stack: ItemStack) {
        if (GuiScreen.isShiftKeyDown()) {
            tt.add("tooltip.alltheoverlays.nbt".translate())
            if (AllTheOverlaysConfig.EXPANDTOOLTIPS.nbtFormat) {
                tt.addAll(stack.tagCompound?.toPrettyJson()?.lines() ?: listOf("tooltip.alltheoverlays.nbt.error".translate().textFormat(TextFormatting.RED)))
            } else {
                tt.add(stack.tagCompound?.toString().orEmpty())
            }
        } else {
            tt.add("tooltip.alltheoverlays.shift".translate())
        }
    }
}
