/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays

import net.minecraftforge.common.config.Config
import net.minecraftforge.common.config.ConfigManager
import net.minecraftforge.fml.client.event.ConfigChangedEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import org.ender_development.alltheoverlays.chunkbounds.ChunkBoundsConfig
import org.ender_development.alltheoverlays.lightoverlay.LightOverlayConfig
import org.ender_development.alltheoverlays.monitor.MonitorConfig

@Config(modid = Reference.MOD_ID, name = Reference.MOD_ID)
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
object AllTheOverlaysConfig {
    @JvmStatic
    @SubscribeEvent
    fun onConfigChangedEvent(event: ConfigChangedEvent.OnConfigChangedEvent) {
        if (event.modID == Reference.MOD_ID) {
            ConfigManager.sync(Reference.MOD_ID, Config.Type.INSTANCE)
        }
    }

    @JvmField
    @Config.Name("Resource Monitor Overlay")
    val MONITOR = MonitorConfig()

    @JvmField
    @Config.Comment("Light Level Overlay")
    val LIGHTLEVEL = LightOverlayConfig()

    @JvmField
    @Config.Comment("Chunk Bounds Overlay")
    val CHUNKBOUNDS = ChunkBoundsConfig()
}
