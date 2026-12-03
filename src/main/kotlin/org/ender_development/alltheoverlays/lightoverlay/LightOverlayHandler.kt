/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.lightoverlay

import net.minecraft.client.Minecraft
import net.minecraftforge.client.event.RenderWorldLastEvent
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.TickEvent
import org.ender_development.alltheoverlays.AllTheOverlays
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.lightoverlay.api.LightOverlayReloadEvent
import org.ender_development.alltheoverlays.lightoverlay.api.LightRenderer
import org.ender_development.alltheoverlays.lightoverlay.api.LightScanner
import org.ender_development.alltheoverlays.utils.Utils

@Mod.EventBusSubscriber
object LightOverlayHandler {
    private var enabled = AllTheOverlaysConfig.LIGHTLEVEL.onByDefault
    var renderer: LightRenderer? = null
    var scanner: LightScanner? = null

    fun isEnabled(): Boolean = enabled

    fun setEnabled(enabled: Boolean) {
        if (LightOverlayHandler.enabled == enabled) return
        if (enabled) reloadHandlerInternal() else scanner?.clear()
        LightOverlayHandler.enabled = enabled
        Utils.notifyPlayer("toggle_light_overlay", if (enabled) "on" else "off", Minecraft.getMinecraft().player)
    }

    @JvmStatic
    @SubscribeEvent
    fun renderWorldLastEvent(event: RenderWorldLastEvent) {
        if (!enabled || scanner == null) return
        renderer?.renderOverlays(scanner!!)
    }

    @JvmStatic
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
