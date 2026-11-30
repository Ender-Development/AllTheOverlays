/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.monitor.hud

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.resources.I18n
import net.minecraftforge.client.event.RenderGameOverlayEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.utils.extensions.color

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
object HudOverlay {
    @JvmStatic
    @SubscribeEvent
    fun onRender(event: RenderGameOverlayEvent.Post) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT || !HudManager.visible) return
        val fps = Minecraft.getDebugFPS()
        HudManager.addFpsSample(fps)
        drawOverlay(AllTheOverlaysConfig.MONITOR.overlayOffsetX, AllTheOverlaysConfig.MONITOR.overlayOffsetY, hudText(fps), fps)
    }

    private fun hudText(fps: Int): List<String> = AllTheOverlaysConfig.MONITOR.order.split($$"$n").map {
        it.replace($$"$fps", if (AllTheOverlaysConfig.MONITOR.showFps) I18n.format("gui.${Reference.MOD_ID}.display.fps", fps) else "")
            .replace($$"$low1", if (AllTheOverlaysConfig.MONITOR.showOnePercentLow) I18n.format("gui.${Reference.MOD_ID}.display.one_low", HudManager.oneLow) else "")
            .replace($$"$low001", if (AllTheOverlaysConfig.MONITOR.showZeroZeroOneLow) I18n.format("gui.${Reference.MOD_ID}.display.zero_zero_one_low", HudManager.zeroZeroOneLow) else "")
            .replace($$"$tps", if (AllTheOverlaysConfig.MONITOR.showTps) I18n.format("gui.${Reference.MOD_ID}.display.tps", HudManager.tps) else "")
            .replace($$"$avgtps", if (AllTheOverlaysConfig.MONITOR.showAvgTps) I18n.format("gui.${Reference.MOD_ID}.display.avgtps", HudManager.avgTps) else "")
            .replace($$"$tick", if (AllTheOverlaysConfig.MONITOR.showTicks) I18n.format("gui.${Reference.MOD_ID}.display.ticks", "%.2f".format(HudManager.tick)) else "")
            .replace($$"$ping", if (AllTheOverlaysConfig.MONITOR.showPing) I18n.format("gui.${Reference.MOD_ID}.display.ping", HudManager.ping) else "")
            .replace($$"$ram", if (AllTheOverlaysConfig.MONITOR.showRam) I18n.format("gui.${Reference.MOD_ID}.display.ram", HudManager.ramLoad) else "")
            .replace($$"$cpu", if (AllTheOverlaysConfig.MONITOR.showCpu) I18n.format("gui.${Reference.MOD_ID}.display.cpu", "%03d".format(HudManager.cpuLoad)) else "")
            .replace($$"$vram", if (AllTheOverlaysConfig.MONITOR.showVram) I18n.format("gui.${Reference.MOD_ID}.display.vram", HudManager.vramLoad) else "")
            .trim().removeSuffix("|").removePrefix("|").trim()
    }

    private fun drawOverlay(x: Int, y: Int, text: List<String>, fps: Int) {
        val mc = Minecraft.getMinecraft()
        val fontRenderer = mc.fontRenderer
        val padding = 4

        val width = text.maxOf { fontRenderer.getStringWidth(it) + 2 * padding }
        val height = fontRenderer.FONT_HEIGHT * text.size + 2 * padding

        val scaledResolution = ScaledResolution(mc)

        val (drawX, drawY) = AllTheOverlaysConfig.MONITOR.position.drawBox(
            x,
            y,
            width,
            height,
            scaledResolution.scaledWidth,
            scaledResolution.scaledHeight,
            AllTheOverlaysConfig.MONITOR.colorBorder.color().rgb,
            AllTheOverlaysConfig.MONITOR.colorBackground.color().rgb,
        )

        val yText = drawY + padding
        val color = AllTheOverlaysConfig.MONITOR.colorText.color().rgb.takeIf { !AllTheOverlaysConfig.MONITOR.dynamicTextColor } ?: when {
            fps >= 60 -> 65280
            fps >= 30 -> 16776960
            else -> 16711680
        }

        text.forEach {
            fontRenderer.drawStringWithShadow(it, (drawX + padding).toFloat(), yText + (text.indexOf(it) * fontRenderer.FONT_HEIGHT).toFloat(), color)
        }
    }
}
