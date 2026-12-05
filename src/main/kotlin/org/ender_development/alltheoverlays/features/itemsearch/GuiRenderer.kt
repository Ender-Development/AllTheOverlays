/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch

import com.google.common.collect.HashBiMap
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.GuiTextField
import net.minecraft.client.gui.inventory.GuiContainer
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.RenderHelper
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.inventory.Slot
import net.minecraft.item.ItemStack
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.features.itemsearch.api.SlotHandler
import org.ender_development.alltheoverlays.features.itemsearch.api.ViewWrapper
import org.ender_development.alltheoverlays.utils.extensions.applyToGlStateManager
import org.ender_development.alltheoverlays.utils.extensions.color
import org.ender_development.alltheoverlays.utils.extensions.rect
import org.lwjgl.opengl.GL11

object GuiRenderer {
    const val OVERLAY_Z_LEVEL = 299.0
    const val FRAME_RADIUS = 1

    private var views: HashBiMap<Slot, ViewWrapper>? = HashBiMap.create()

    private var enabled = AllTheOverlaysConfig.ITEMSEARCH.onByDefault
    private var filterText = ""
    private var emptyFilter = true

    private var render = false
    private var offsetX = 0
    private var offsetY = 0

    fun guiInit(gui: GuiScreen) {
        if (!canShow(gui)) return
        gui as GuiContainer
        offsetX = gui.guiLeft
        offsetY = gui.guiTop
    }

    fun preDraw() {
        if (!canShow(Minecraft.getMinecraft().currentScreen)) return
        render = true
        if (JeiModule.textField != null && enabled) drawSearchFrame(JeiModule.textField!!)
    }

    fun postDraw() {
        val currentScreen = Minecraft.getMinecraft().currentScreen
        if (render && canShow(currentScreen)) {
            render = false
            drawSlot()
        }
    }

    fun renderTooltip(itemStack: ItemStack) {
        val currentScreen = Minecraft.getMinecraft().currentScreen
        if (!render || !canShow(currentScreen)) return
        val mouseSlot = (currentScreen as GuiContainer).slotUnderMouse
        if (mouseSlot != null && mouseSlot.hasStack && mouseSlot.stack.equals(itemStack)) {
            render = false
            drawSlot()
        }
    }

    fun toggleMode() {
        enabled = !enabled
        filterText = if (enabled) JeiModule.filter.filterText else ""
        if (enabled) emptyFilter = filterText.replace(" ", "").isEmpty()
    }

    fun tick() {
        val currentScreen = Minecraft.getMinecraft().currentScreen
        if (!canShow(currentScreen)) return
        if (enabled && !JeiModule.filter.filterText.equals(filterText)) {
            filterText = JeiModule.filter.filterText
            emptyFilter = filterText.replace(" ", "").isEmpty()
        }
        when {
            enabled && currentScreen is GuiContainer -> {
                checkSlots(currentScreen)
                offsetX = currentScreen.guiLeft
                offsetY = currentScreen.guiTop
            }

            views != null -> views!!.clear()
        }
    }

    fun canShow(gui: GuiScreen?) = gui is GuiContainer && gui.inventorySlots != null && gui.inventorySlots.inventorySlots.isNotEmpty()

    private fun checkSlots(gui: GuiContainer) {
        views = views?.apply { clear() } ?: HashBiMap.create()
        gui.inventorySlots.inventorySlots.forEach {
            val wrapper = views!!.getOrPut(it) { ViewWrapper(SlotHandler.getViewSlot(gui, it)!!) }
            wrapper?.enableOverlay = wrapper.viewSlot.search && !isItem(it.stack)
        }
    }

    private fun isItem(itemStack: ItemStack): Boolean = when {
        emptyFilter -> true
        itemStack.isEmpty -> false
        JeiModule.filter.filteredIngredients.any { ItemUtils.matchIngredient(it, itemStack) } -> true
        else -> false
    }

    private fun drawSearchFrame(textField: GuiTextField) {
        RenderHelper.disableStandardItemLighting()
        GlStateManager.enableAlpha()
        GlStateManager.enableDepth()
        GlStateManager.disableTexture2D()
        GlStateManager.color(1f, 1f, 1f, 1f)
        GlStateManager.pushMatrix()
        val tess = Tessellator.getInstance()
        val buff = tess.buffer
        AllTheOverlaysConfig.ITEMSEARCH.colorText.color().applyToGlStateManager()

        val padding = 2.0
        val x = textField.x + padding
        val y = textField.y + padding
        val width = textField.width - 2 * padding
        val height = textField.height - 2 * padding

        val outerX0 = x - FRAME_RADIUS
        val outerX1 = x + width + FRAME_RADIUS
        val innerX1 = x + width
        val outerY0 = y - FRAME_RADIUS
        val innerY1 = y + height
        val outerY1 = y + height + FRAME_RADIUS

        buff.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION)
        buff.rect(outerX0, outerY0, outerX1, y)
        buff.rect(outerX0, y, x, innerY1)
        buff.rect(outerX0, innerY1, outerX1, outerY1)
        buff.rect(innerX1, y, outerX1, innerY1)

        tess.draw()
        GlStateManager.color(1f, 1f, 1f, 1f)
        GlStateManager.disableBlend()
        GlStateManager.popMatrix()
        GlStateManager.enableTexture2D()
    }

    private fun drawSlot() {
        RenderHelper.disableStandardItemLighting()
        GlStateManager.enableAlpha()
        GlStateManager.color(1f, 1f, 1f, 1f)
        if (!enabled || views == null || views!!.isEmpty()) return
        val tess = Tessellator.getInstance()
        val buff = tess.buffer

        GlStateManager.pushMatrix()
        GlStateManager.enableBlend()
        GlStateManager.disableTexture2D()
        GlStateManager.color(0f, 0f, 0f, 0.5f)

        buff.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION)
        views!!.filter { it.value.enableOverlay }.forEach { (_, wrapper) ->
            val (px, py) = wrapper.viewSlot.renderPos(offsetX, offsetY)
            val x0 = px + offsetX
            val y0 = py + offsetY
            buff.rect(x0, y0, x0 + 16, y0 + 16, OVERLAY_Z_LEVEL)
        }

        tess.draw()
        GlStateManager.enableTexture2D()
        GlStateManager.popMatrix()
        GlStateManager.color(1f, 1f, 1f, 1f)

        GlStateManager.disableBlend()
    }
}
