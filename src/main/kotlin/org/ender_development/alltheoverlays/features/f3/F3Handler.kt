/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.f3

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.FontRenderer
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.util.text.TextFormatting
import net.minecraftforge.client.event.RenderGameOverlayEvent
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.client.event.ConfigChangedEvent
import net.minecraftforge.fml.common.eventhandler.EventPriority
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.utils.enums.TextColor
import java.awt.Color

@SideOnly(Side.CLIENT)
class F3Handler {
    companion object {
        fun init() {
            MinecraftForge.EVENT_BUS.register(F3Handler())
        }
    }

    private val formatting = AllTheOverlaysConfig.F3MENU.sectionColor
        .map { it.split(":") }
        .filter { it.size == 2 && TextColor.contains(it.last()) }
        .associate { it.first() to TextColor.valueOf(it.last().uppercase()) }

    private fun drop(input: String): Boolean = AllTheOverlaysConfig.F3MENU.sectionDisable.any { input.contains(it) }
    private fun format(input: String): String = if (formatting.keys.none { input.contains(it) }) {
        input
    } else {
        "${formatting[formatting.keys.first { input.contains(it) }]?.mcColor ?: TextFormatting.WHITE}$input${TextFormatting.RESET}"
    }

    private fun draw(renderer: FontRenderer, text: String, x: Int, y: Int) = if (text.contains("§")) {
        renderer.drawString(text, x, y, Color.WHITE.rgb)
    } else {
        renderer.drawStringWithShadow(text, x.toFloat(), y.toFloat(), Color.WHITE.rgb)
    }

    private val leftSide = F3Formatter({ drop(it) }, { format(it) })
    private val rightSide = F3Formatter({ drop(it) }, { format(it) })

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onRenderGameOverlay(event: RenderGameOverlayEvent.Text) {
        if (!Minecraft.getMinecraft().gameSettings.showDebugInfo) return
        val mc = Minecraft.getMinecraft()
        val height = mc.fontRenderer.FONT_HEIGHT
        val screenWidth = ScaledResolution(mc).scaledWidth

        leftSide.render(event.left) { (index, string) ->
            draw(mc.fontRenderer, string, 2, 2 + height * index)
        }

        rightSide.render(event.right) { (index, string) ->
            val width = mc.fontRenderer.getStringWidth(string)
            draw(mc.fontRenderer, string, screenWidth - width - 2, 2 + height * index)
        }
        event.isCanceled = true
    }

    @SubscribeEvent
    fun onConfigChanged(event: ConfigChangedEvent) {
        if (event.modID == Reference.MOD_ID) {
            leftSide.invalidate()
            rightSide.invalidate()
        }
    }
}
