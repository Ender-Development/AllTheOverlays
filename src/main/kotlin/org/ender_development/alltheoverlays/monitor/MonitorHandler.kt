/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.monitor

import net.minecraft.client.settings.KeyBinding
import net.minecraftforge.client.settings.KeyConflictContext
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.client.registry.ClientRegistry
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.InputEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.monitor.hud.HudManager
import org.lwjgl.input.Keyboard

class MonitorHandler {
    companion object {
        lateinit var toggleOverlay: KeyBinding

        fun init() {
            toggleOverlay = KeyBinding("key.${Reference.MOD_ID}.toggle_performance_overlay", KeyConflictContext.IN_GAME, Keyboard.KEY_COMMA, "key.categories.misc")
            ClientRegistry.registerKeyBinding(toggleOverlay)
            MinecraftForge.EVENT_BUS.register(MonitorHandler())
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    fun onKeyInput(event: InputEvent.KeyInputEvent) {
        if (toggleOverlay.isPressed) HudManager.toggleVisibility()
    }
}
