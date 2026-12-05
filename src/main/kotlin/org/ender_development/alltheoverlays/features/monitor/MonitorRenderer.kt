/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.monitor

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.utils.extensions.color
import org.ender_development.alltheoverlays.utils.extensions.translate

object MonitorRenderer {
    fun hudText(fps: Int): List<String> = AllTheOverlaysConfig.MONITOR.order.split($$"$n").map {
        it.replace($$"$fps", if (AllTheOverlaysConfig.MONITOR.showFps) "gui.${Reference.MOD_ID}.display.fps".translate(fps) else "")
            .replace($$"$low1", if (AllTheOverlaysConfig.MONITOR.showOnePercentLow) "gui.${Reference.MOD_ID}.display.one_low".translate(HudManager.oneLow) else "")
            .replace($$"$low001", if (AllTheOverlaysConfig.MONITOR.showZeroZeroOneLow) "gui.${Reference.MOD_ID}.display.zero_zero_one_low".translate(HudManager.zeroZeroOneLow) else "")
            .replace($$"$tps", if (AllTheOverlaysConfig.MONITOR.showTps) "gui.${Reference.MOD_ID}.display.tps".translate(HudManager.tps) else "")
            .replace($$"$avgtps", if (AllTheOverlaysConfig.MONITOR.showAvgTps) "gui.${Reference.MOD_ID}.display.avgtps".translate(HudManager.avgTps) else "")
            .replace($$"$tick", if (AllTheOverlaysConfig.MONITOR.showTicks) "gui.${Reference.MOD_ID}.display.ticks".translate("%.2f".format(HudManager.tick)) else "")
            .replace($$"$ping", if (AllTheOverlaysConfig.MONITOR.showPing) "gui.${Reference.MOD_ID}.display.ping".translate(HudManager.ping) else "")
            .replace($$"$ram", if (AllTheOverlaysConfig.MONITOR.showRam) "gui.${Reference.MOD_ID}.display.ram".translate(HudManager.ramLoad) else "")
            .replace($$"$cpu", if (AllTheOverlaysConfig.MONITOR.showCpu) "gui.${Reference.MOD_ID}.display.cpu".translate("%03d".format(HudManager.cpuLoad)) else "")
            .replace($$"$vram", if (AllTheOverlaysConfig.MONITOR.showVram) "gui.${Reference.MOD_ID}.display.vram".translate(HudManager.vramLoad) else "")
            .trim().removeSuffix("|").removePrefix("|").trim()
    }

    fun drawOverlay(x: Int, y: Int, text: List<String>, fps: Int) {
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
            fps >= 60 -> "#00FF00FF".color().rgb
            fps >= 30 -> "#FFFF00FF".color().rgb
            else -> "#FF0000FF".color().rgb
        }

        text.forEach {
            fontRenderer.drawStringWithShadow(it, (drawX + padding).toFloat(), yText + (text.indexOf(it) * fontRenderer.FONT_HEIGHT).toFloat(), color)
        }
    }
}
