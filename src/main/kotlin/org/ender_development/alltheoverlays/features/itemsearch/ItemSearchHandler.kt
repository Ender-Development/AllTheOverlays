/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch

import net.minecraft.client.Minecraft
import net.minecraftforge.client.event.GuiScreenEvent
import net.minecraftforge.client.event.RenderTooltipEvent
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.common.Loader
import net.minecraftforge.fml.common.eventhandler.EventPriority
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.TickEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.features.itemsearch.api.SlotHandler
import org.ender_development.alltheoverlays.features.itemsearch.integration.MantleGui
import org.lwjgl.input.Mouse

@SideOnly(Side.CLIENT)
class ItemSearchHandler {
    companion object {
        fun init() {
            if (!Loader.isModLoaded("jei")) return
            if (Loader.isModLoaded("mantle")) SlotHandler.addPosOverride(MantleGui())
            MinecraftForge.EVENT_BUS.register(ItemSearchHandler())
        }
    }

    private var click = 0L

    @SubscribeEvent(priority = EventPriority.LOW)
    fun onGuiInit(event: GuiScreenEvent.InitGuiEvent.Post) {
        JeiModule.updateModule()
        GuiRenderer.guiInit(event.gui)
    }

    @SubscribeEvent
    fun onDrawScreenPre(event: GuiScreenEvent.DrawScreenEvent.Pre) = GuiRenderer.preDraw()

    @SubscribeEvent
    fun onDrawScreenPost(event: GuiScreenEvent.DrawScreenEvent.Post) = GuiRenderer.postDraw()

    @SubscribeEvent
    fun onDrawTooltip(event: RenderTooltipEvent.Pre) = GuiRenderer.renderTooltip(event.stack)

    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        if (event.phase == TickEvent.Phase.END && Minecraft.getMinecraft().player != null) GuiRenderer.tick()
    }

    @SubscribeEvent
    fun onMouseInput(event: GuiScreenEvent.MouseInputEvent.Pre) {
        val searchField = JeiModule.textField
        if (searchField == null || Mouse.getEventButton() != 0 || !Mouse.getEventButtonState() || !GuiRenderer.canShow(event.gui)) return
        val gui = event.gui
        val x = Mouse.getEventX() * gui.width / gui.mc.displayWidth
        val y = gui.height - Mouse.getEventY() * gui.height / gui.mc.displayHeight - 1
        if (x > searchField.x && x < searchField.x + searchField.width && y > searchField.y && y < searchField.y + searchField.height) {
            val now = System.currentTimeMillis()
            if (now - click < 1000) {
                GuiRenderer.toggleMode()
                click = 0
            } else {
                click = now
            }
        }
    }
}
