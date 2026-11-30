/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.monitor.network

import net.minecraftforge.fml.common.FMLCommonHandler
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.TickEvent
import org.ender_development.alltheoverlays.AllTheOverlays
import org.ender_development.alltheoverlays.Reference
import kotlin.math.min

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
object TickEvent {
    const val INTERVAL = 10
    var counter = 0

    @JvmStatic
    @SubscribeEvent
    fun onServerTick(event: TickEvent.ServerTickEvent) {
        if (event.phase != TickEvent.Phase.END || counter++ < INTERVAL) return

        val ticks = FMLCommonHandler.instance().minecraftServerInstance.tickTimeArray
        val meanTick = (ticks.sumOf { it } / ticks.size) * 1.0E-6
        val meanTps = min(1000.0 / meanTick, 20.0)
        FMLCommonHandler.instance().minecraftServerInstance.playerList.players.forEach {
            AllTheOverlays.networkHandler.sendTo(TpsPing(meanTps, meanTick, it.ping), it)
        }
        counter = 0
    }
}
