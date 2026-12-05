/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.monitor

import net.minecraft.client.Minecraft
import net.minecraft.client.settings.KeyBinding
import net.minecraftforge.client.event.RenderGameOverlayEvent
import net.minecraftforge.client.settings.KeyConflictContext
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.client.registry.ClientRegistry
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.InputEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.lwjgl.input.Keyboard

@SideOnly(Side.CLIENT)
class MonitorHandler {
    companion object {
        lateinit var toggleOverlay: KeyBinding

        fun init() {
            toggleOverlay = KeyBinding("key.${Reference.MOD_ID}.toggle_performance_overlay", KeyConflictContext.IN_GAME, Keyboard.KEY_F8, "key.categories.misc")
            ClientRegistry.registerKeyBinding(toggleOverlay)
            MinecraftForge.EVENT_BUS.register(MonitorHandler())
        }
    }

    @SubscribeEvent
    fun onKeyInput(event: InputEvent.KeyInputEvent) {
        if (toggleOverlay.isPressed) HudManager.toggleVisibility()
    }

    @SubscribeEvent
    fun onRender(event: RenderGameOverlayEvent.Post) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT || !HudManager.visible) return
        val fps = Minecraft.getDebugFPS()
        HudManager.addFpsSample(fps)
        MonitorRenderer.drawOverlay(AllTheOverlaysConfig.MONITOR.overlayOffsetX, AllTheOverlaysConfig.MONITOR.overlayOffsetY, MonitorRenderer.hudText(fps), fps)
    }
}
