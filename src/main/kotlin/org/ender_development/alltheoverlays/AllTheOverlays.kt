/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays

import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.event.FMLInitializationEvent
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent
import net.minecraftforge.fml.common.network.NetworkRegistry
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper
import net.minecraftforge.fml.relauncher.Side
import org.ender_development.alltheoverlays.chunkbounds.ChunkBoundsHandler
import org.ender_development.alltheoverlays.chunkbounds.ChunkInputHandler
import org.ender_development.alltheoverlays.lightoverlay.LightInputHandler
import org.ender_development.alltheoverlays.monitor.MonitorHandler
import org.ender_development.alltheoverlays.monitor.network.TpsPing
import java.util.logging.Logger

@Mod(
    modid = Reference.MOD_ID,
    name = Reference.MOD_NAME,
    version = Reference.VERSION,
    modLanguageAdapter = Reference.KOTLIN_LANGUAGE_ADAPTER,
)
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
object AllTheOverlays {
    val logger: Logger = Logger.getLogger(Reference.MOD_ID)

    val networkHandler: SimpleNetworkWrapper = NetworkRegistry.INSTANCE.newSimpleChannel(Reference.MOD_ID)

    @Mod.EventHandler
    fun preInit(event: FMLPreInitializationEvent) {
        // monitor
        networkHandler.registerMessage(TpsPing.Handler::class.java, TpsPing::class.java, 0, Side.CLIENT)
    }

    @Mod.EventHandler
    fun init(event: FMLInitializationEvent) {
        if (event.side == Side.CLIENT) {
            MonitorHandler.init()
            LightInputHandler.init()
            ChunkBoundsHandler.init()
            ChunkInputHandler.init()
        }
    }
}
