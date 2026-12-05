/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.lightoverlay

import net.minecraft.client.Minecraft
import net.minecraft.client.settings.KeyBinding
import net.minecraftforge.client.event.RenderWorldLastEvent
import net.minecraftforge.client.settings.KeyConflictContext
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.client.registry.ClientRegistry
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.InputEvent
import net.minecraftforge.fml.common.gameevent.TickEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.AllTheOverlays
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.features.lightoverlay.api.LightOverlayReloadEvent
import org.ender_development.alltheoverlays.features.lightoverlay.api.LightRenderer
import org.ender_development.alltheoverlays.features.lightoverlay.api.LightScanner
import org.ender_development.alltheoverlays.utils.Utils
import org.lwjgl.input.Keyboard

@SideOnly(Side.CLIENT)
class LightOverlayHandler {
    companion object {
        lateinit var toggleOverlay: KeyBinding
        private var enabled = AllTheOverlaysConfig.LIGHTLEVEL.onByDefault

        fun init() {
            toggleOverlay = KeyBinding("key.${Reference.MOD_ID}.toggle_light_overlay", KeyConflictContext.IN_GAME, Keyboard.KEY_F7, "key.categories.misc")
            ClientRegistry.registerKeyBinding(toggleOverlay)
            MinecraftForge.EVENT_BUS.register(LightOverlayHandler())
        }
    }

    private var renderer: LightRenderer? = null
    private var scanner: LightScanner? = null

    fun setEnabled(state: Boolean) {
        if (enabled == state) return
        if (state) reloadHandlerInternal() else scanner?.clear()
        enabled = state
        Utils.notifyPlayer("toggle_light_overlay", if (state) "on" else "off", Minecraft.getMinecraft().player)
    }

    @SubscribeEvent(receiveCanceled = true)
    fun onKeyInput(event: InputEvent.KeyInputEvent) {
        if (toggleOverlay.isPressed) setEnabled(!enabled)
    }

    @SubscribeEvent
    fun renderWorldLastEvent(event: RenderWorldLastEvent) {
        if (!enabled || scanner == null) return
        renderer?.renderOverlays(scanner!!)
    }

    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        val mc = Minecraft.getMinecraft()
        if (mc.world == null || mc.player == null || !enabled || event.phase != TickEvent.Phase.END) return
        if (mc.currentScreen == null || !(mc.currentScreen?.doesGuiPauseGame())!!) scanner?.update(mc.player)
    }

    private fun reloadHandlerInternal() {
        val event = LightOverlayReloadEvent(AllTheOverlaysConfig.LIGHTLEVEL.ignoreSpawn, LightOverlayRenderer::class.java, LightScannerVanilla::class.java)
        MinecraftForge.EVENT_BUS.post(event)

        if (renderer == null || renderer!!::class.java != event.renderClass) {
            try {
                renderer = event.renderClass.newInstance()
            } catch (e: Exception) {
                AllTheOverlays.logger.warning { "Could not create LightRenderer from type ${event.renderClass.name}: ${e.message}" }
                renderer = LightOverlayRenderer()
            }
        }

        if (scanner == null || scanner!!::class.java != event.scannerClass) {
            if (scanner != null && enabled) scanner!!.clear()
            try {
                scanner = event.scannerClass.newInstance()
            } catch (e: Exception) {
                AllTheOverlays.logger.warning { "Could not create LightScanner from type ${event.scannerClass.name}: ${e.message}" }
                scanner = LightScannerVanilla()
            }
        }
    }
}
