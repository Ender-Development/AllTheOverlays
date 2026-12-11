/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.timeofday

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiChat
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.world.GameType
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.TickEvent
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.utils.enums.TimeFormat
import org.ender_development.alltheoverlays.utils.extensions.translate
import java.awt.Color

class TimeOfDayHandler {
    companion object {
        fun init() {
            MinecraftForge.EVENT_BUS.register(TimeOfDayHandler())
        }
    }

    private val mc = Minecraft.getMinecraft()
    private var hide = false

    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) = hide.apply { mc.gameSettings.showDebugInfo || mc.gameSettings.hideGUI }

    @SubscribeEvent
    fun onRenderTick(event: TickEvent.RenderTickEvent) {
        if (shouldHide()) return
        val world = mc.world
        val time = world.worldTime
        val clock = TimeFormat.fromConfig().format(time)
        val day = TimeFormat.dayOf(time)
        val sky = "gui.alltheoverlays.timeofday.${
            when ((world.calculateSkylightSubtracted(1f) < 4) to AllTheOverlaysConfig.TIMEOFDAY.lightDark) {
                true to true -> "light"
                true to false -> "day"
                false to true -> "dark"
                false to false -> "night"
                else -> throw Error("How did we get here?")
            }
        }".translate()

        val timeString = "gui.alltheoverlays.timeofday.text".translate(day, clock, sky)
        val scaledResolution = ScaledResolution(mc)
        val (x, y) = AllTheOverlaysConfig.TIMEOFDAY.position.translate(
            AllTheOverlaysConfig.TIMEOFDAY.overlayOffsetX,
            AllTheOverlaysConfig.TIMEOFDAY.overlayOffsetY,
            mc.fontRenderer.getStringWidth(timeString),
            mc.fontRenderer.FONT_HEIGHT,
            scaledResolution.scaledWidth,
            scaledResolution.scaledHeight,
        )
        mc.fontRenderer.drawStringWithShadow(timeString, x.toFloat(), y.toFloat(), Color.WHITE.rgb)
    }

    private fun shouldHide(): Boolean = when {
        hide || mc.world == null || !Minecraft.isGuiEnabled() || mc.currentScreen is GuiChat || mc.gameSettings.showDebugInfo -> true
        !AllTheOverlaysConfig.TIMEOFDAY.showInGui && mc.currentScreen != null -> true
        !AllTheOverlaysConfig.TIMEOFDAY.showWithoutDaylightCycle && !mc.world.gameRules.getBoolean("doDaylightCycle") -> true
        else -> AllTheOverlaysConfig.TIMEOFDAY.showInAdventureMode && mc.world.worldInfo.gameType == GameType.ADVENTURE
    }
}
