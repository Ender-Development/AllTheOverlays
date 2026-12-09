/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.controlling

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiButton
import net.minecraft.client.gui.GuiKeyBindingList
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.client.settings.KeyBinding
import net.minecraft.util.text.TextFormatting
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.utils.extensions.renderWidth
import org.ender_development.alltheoverlays.utils.extensions.texturedRect
import org.ender_development.alltheoverlays.utils.extensions.translate
import java.awt.Color
import kotlin.math.max

@SideOnly(Side.CLIENT)
class ControlsKeybindList(val controls: ControlsGui, val mcIn: Minecraft) : GuiKeyBindingList(controls, mcIn) {
    val originalEntries: List<IGuiListEntry>
    val listEntries: MutableList<IGuiListEntry>

    private val maxLabelWidth: Int
    private var wrapped = 0
    private var fill = 0

    init {
        width = controls.width + 45
        height = controls.height + 80
        top = 63
        bottom = controls.height - 80
        val keyBinds = mcIn.gameSettings.keyBindings.copyOf().sortedArray()
        maxLabelWidth = keyBinds.maxOf { mcIn.fontRenderer.getStringWidth(it.keyDescription.translate()) }
        originalEntries = keyBinds
            .filterNot { it.keyCategory.endsWith(".hidden") }
            .groupBy { it.keyCategory }
            .flatMap { (category, key) -> listOf(CategoryEntry(category)) + key.map(::KeyEntry) }
        listEntries = originalEntries.toMutableList()
    }

    override fun getContentHeight(): Int = (listEntries.size + fill) * slotHeight + headerPadding
    override fun getListWidth(): Int = super.listWidth + 32
    override fun getScrollBarX(): Int = (mcIn.currentScreen?.width ?: width) - 20
    override fun getListEntry(index: Int): IGuiListEntry = listEntries[index]
    override fun getSize(): Int = listEntries.size

    override fun drawSelectionBox(insideLeft: Int, insideTop: Int, mouseXIn: Int, mouseYIn: Int, partialTicks: Float) {
        val tessellator = Tessellator.getInstance()
        val bb = tessellator.buffer
        fill = 0
        (0..<size).forEach {
            val lower = insideTop + (it + fill) * slotHeight + headerPadding
            val upper = slotHeight - 4
            if (lower > bottom || lower + upper < top) updateItemPos(it, insideLeft, lower, partialTicks)

            if (showSelectionBox && isSelected(it)) {
                val i1 = left + (width / 2 - getListWidth() / 2)
                val j1 = left + width / 2 + getListWidth() / 2
                GlStateManager.color(1f, 1f, 1f, 1f)
                GlStateManager.disableTexture2D()
                bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR)
                bb.texturedRect(i1.toDouble(), lower - 2.0, j1.toDouble(), lower + upper + 2.0, 128, 128, 128)
                bb.texturedRect(i1.inc().toDouble(), lower.dec().toDouble(), j1.dec().toDouble(), lower + upper + 1.0, 0, 0, 0)
                tessellator.draw()
                GlStateManager.enableTexture2D()
            }

            drawSlot(it, insideLeft, lower, upper, mouseXIn, mouseYIn, partialTicks)
            fill += wrapped
        }
    }

    @SideOnly(Side.CLIENT)
    internal inner class CategoryEntry(val name: String) : IGuiListEntry {
        val labelText: String = name.translate()
        val labelWidth: Int = labelText.renderWidth(mcIn)

        override fun updatePosition(slotIndex: Int, x: Int, y: Int, partialTicks: Float) {
            // NO-OP
        }

        override fun drawEntry(slotIndex: Int, x: Int, y: Int, listWidth: Int, slotHeight: Int, mouseX: Int, mouseY: Int, isSelected: Boolean, partialTicks: Float) {
            val screen = mcIn.currentScreen ?: return
            mcIn.fontRenderer.drawString(labelText, screen.width / 2 - labelWidth / 2, y + slotHeight - mcIn.fontRenderer.FONT_HEIGHT.dec(), Color.WHITE.rgb)
        }

        override fun mousePressed(slotIndex: Int, mouseX: Int, mouseY: Int, mouseEvent: Int, relativeX: Int, relativeY: Int): Boolean = false

        override fun mouseReleased(slotIndex: Int, x: Int, y: Int, mouseEvent: Int, relativeX: Int, relativeY: Int) {
            // NO-OP
        }
    }

    @SideOnly(Side.CLIENT)
    internal inner class KeyEntry(val name: KeyBinding) : IGuiListEntry {
        val description = name.keyDescription.translate()
        val buttonChange = GuiButton(0, 0, 0, 95, 20, description)
        val buttonReset = GuiButton(0, 0, 0, 50, 20, "controls.reset".translate())

        override fun updatePosition(slotIndex: Int, x: Int, y: Int, partialTicks: Float) {
            // NO-OP
        }

        override fun drawEntry(slotIndex: Int, x: Int, y: Int, listWidth: Int, slotHeight: Int, mouseX: Int, mouseY: Int, isSelected: Boolean, partialTicks: Float) {
            val screen = mcIn.currentScreen ?: return
            mcIn.fontRenderer.drawSplitString(description, max(x + 90 - maxLabelWidth, 20), y + slotHeight / 2 - mcIn.fontRenderer.FONT_HEIGHT / 2, screen.width / 2 - 20, Color.WHITE.rgb)

            buttonReset.enabled = !name.isSetToDefaultValue
            buttonReset.visible = !name.isSetToDefaultValue
            buttonReset.x = screen.width / 2 + 110
            buttonReset.y = y
            buttonReset.drawButton(mcIn, mouseX, mouseY, partialTicks)

            val conflicts = mcIn.gameSettings.keyBindings.filter { it !== name && it.conflicts(name) }.takeUnless { name.keyCode == 0 }.orEmpty()

            buttonChange.x = screen.width / 2 + 5
            buttonChange.y = y
            buttonChange.displayString = when {
                controls.buttonId == name -> "${TextFormatting.WHITE}> ${TextFormatting.YELLOW}${name.displayName}${TextFormatting.WHITE} <${TextFormatting.RESET}"
                conflicts.isNotEmpty() -> "${if (conflicts.all { it.hasKeyCodeModifierConflict(name) }) TextFormatting.GOLD else TextFormatting.RED}${name.displayName}${TextFormatting.RESET}"
                else -> name.displayName
            }
            buttonChange.drawButton(mcIn, mouseX, mouseY, partialTicks)

            wrapped = max(0, mcIn.fontRenderer.listFormattedStringToWidth(description, screen.width / 2 - 20).size / 2 - 1)
            if (mouseY >= y && mouseY <= y + slotHeight * wrapped.inc()) {
                mcIn.fontRenderer.drawString(name.keyCategory.translate(), mouseX + 10, mouseY, Color.WHITE.rgb)
            }
        }

        override fun mousePressed(slotIndex: Int, mouseX: Int, mouseY: Int, mouseEvent: Int, relativeX: Int, relativeY: Int): Boolean = when {
            buttonChange.mousePressed(mcIn, mouseX, mouseY) -> {
                controls.buttonId = name
                true
            }

            buttonReset.mousePressed(mcIn, mouseX, mouseY) -> {
                name.setToDefault()
                mcIn.gameSettings.setOptionKeyBinding(name, name.keyCodeDefault)
                KeyBinding.resetKeyBindingArrayAndHash()
                true
            }

            else -> false
        }

        override fun mouseReleased(slotIndex: Int, x: Int, y: Int, mouseEvent: Int, relativeX: Int, relativeY: Int) {
            buttonChange.mouseReleased(x, y)
            buttonReset.mouseReleased(x, y)
        }
    }
}
