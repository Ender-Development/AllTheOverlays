/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays

import net.minecraftforge.fml.common.FMLCommonHandler
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.event.FMLInitializationEvent
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.TickEvent
import net.minecraftforge.fml.common.network.NetworkRegistry
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper
import net.minecraftforge.fml.relauncher.Side
import org.ender_development.alltheoverlays.features.biomecolornoise.BiomeColorNoiseHandler
import org.ender_development.alltheoverlays.features.chunkbounds.ChunkBoundsHandler
import org.ender_development.alltheoverlays.features.controlling.ControlsHandler
import org.ender_development.alltheoverlays.features.durabilitytooltip.DurabilityTooltipHandler
import org.ender_development.alltheoverlays.features.expandtooltips.ExpandTooltipsHandler
import org.ender_development.alltheoverlays.features.f3.F3Handler
import org.ender_development.alltheoverlays.features.itemsearch.ItemSearchHandler
import org.ender_development.alltheoverlays.features.lightoverlay.LightOverlayHandler
import org.ender_development.alltheoverlays.features.modnametooltip.ModNameHandler
import org.ender_development.alltheoverlays.features.monitor.MonitorHandler
import org.ender_development.alltheoverlays.features.monitor.ServerStats
import org.ender_development.alltheoverlays.features.timeofday.TimeOfDayHandler
import java.util.logging.Logger
import kotlin.math.min

@Mod(
    modid = Reference.MOD_ID,
    name = Reference.MOD_NAME,
    version = Reference.VERSION,
    modLanguageAdapter = Reference.KOTLIN_LANGUAGE_ADAPTER,
    dependencies = "required-after:forgelin_continuous@[${Reference.KOTLIN_VERSION},);after:jei;",
)
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
object AllTheOverlays {
    val logger: Logger = Logger.getLogger(Reference.MOD_ID)

    val networkHandler: SimpleNetworkWrapper = NetworkRegistry.INSTANCE.newSimpleChannel(Reference.MOD_ID)

    @Mod.EventHandler
    fun preInit(event: FMLPreInitializationEvent) {
        // monitor
        networkHandler.registerMessage(ServerStats.Handler::class.java, ServerStats::class.java, 0, Side.CLIENT)
    }

    @Mod.EventHandler
    fun init(event: FMLInitializationEvent) {
        if (event.side == Side.CLIENT) {
            if (AllTheOverlaysConfig.MONITOR.enabled) MonitorHandler.init()
            if (AllTheOverlaysConfig.LIGHTLEVEL.enabled) LightOverlayHandler.init()
            if (AllTheOverlaysConfig.CHUNKBOUNDS.enabled) ChunkBoundsHandler.init()
            if (AllTheOverlaysConfig.ITEMSEARCH.enabled) ItemSearchHandler.init()
            if (AllTheOverlaysConfig.TIMEOFDAY.enabled) TimeOfDayHandler.init()
            if (AllTheOverlaysConfig.MODNAMETOOLTIP.enabled) ModNameHandler.init()
            if (AllTheOverlaysConfig.CONTROLS.enabled) ControlsHandler.init()
            if (AllTheOverlaysConfig.F3MENU.enabled) F3Handler.init()
            if (AllTheOverlaysConfig.BIOMECOLORNOISE.enabled) BiomeColorNoiseHandler.init()
            if (AllTheOverlaysConfig.EXPANDTOOLTIPS.enabled) ExpandTooltipsHandler.init()
            if (AllTheOverlaysConfig.DURABILTYTOOLTIP.enabled) DurabilityTooltipHandler.init()
        }
    }

    private var counter = 0

    @SubscribeEvent
    fun onServerTick(event: TickEvent.ServerTickEvent) {
        if (!AllTheOverlaysConfig.MONITOR.enabled || event.phase != TickEvent.Phase.END || counter++ < 10) return

        val ticks = FMLCommonHandler.instance().minecraftServerInstance.tickTimeArray
        val meanTick = (ticks.sumOf { it } / ticks.size) * 1.0E-6
        val meanTps = min(1000.0 / meanTick, 20.0)
        FMLCommonHandler.instance().minecraftServerInstance.playerList.players.forEach {
            networkHandler.sendTo(ServerStats(meanTps, meanTick, it.ping), it)
        }
        counter = 0
    }
}
