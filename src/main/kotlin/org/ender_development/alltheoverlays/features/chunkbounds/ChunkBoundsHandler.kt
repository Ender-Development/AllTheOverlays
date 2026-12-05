/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.chunkbounds

import net.minecraft.client.Minecraft
import net.minecraft.client.settings.KeyBinding
import net.minecraftforge.client.event.RenderGameOverlayEvent
import net.minecraftforge.client.event.RenderWorldLastEvent
import net.minecraftforge.client.settings.KeyConflictContext
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.client.registry.ClientRegistry
import net.minecraftforge.fml.common.Loader
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.InputEvent
import net.minecraftforge.fml.common.gameevent.TickEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.utils.Utils
import org.ender_development.alltheoverlays.utils.extensions.color
import org.lwjgl.input.Keyboard

@SideOnly(Side.CLIENT)
class ChunkBoundsHandler(val cubicChunksLoaded: Boolean) {
    companion object {
        const val CHUNK_SIZE = 16
        const val REGION_SIZE = 32

        lateinit var toggleOverlay: KeyBinding

        var renderMode = AllTheOverlaysConfig.CHUNKBOUNDS.defaultMode

        fun init() {
            toggleOverlay = KeyBinding("key.${Reference.MOD_ID}.toggle_chunk_overlay", KeyConflictContext.IN_GAME, Keyboard.KEY_F9, "key.categories.misc")
            ClientRegistry.registerKeyBinding(toggleOverlay)
            MinecraftForge.EVENT_BUS.register(ChunkBoundsHandler(Loader.isModLoaded("cubicchunks")))
        }

        fun toggleMode() {
            val modes = RenderMode.entries
            renderMode = modes[renderMode.ordinal.inc() % modes.size]
            Utils.notifyPlayer("toggle_chunk_overlay", renderMode.name.lowercase(), Minecraft.getMinecraft().player)
        }
    }

    private val regionInfo = mutableListOf<String>()
    private val previousRegion = IntArray(3, { Int.MAX_VALUE })

    @SubscribeEvent(receiveCanceled = true)
    fun onKeyInput(event: InputEvent.KeyInputEvent) {
        if (toggleOverlay.isPressed) toggleMode()
    }

    @SubscribeEvent
    fun onRenderWorldLastEvent(event: RenderWorldLastEvent) {
        if (renderMode != RenderMode.NONE) ChunkBoundsRenderer.renderOverlays()
    }

    @SubscribeEvent
    fun onRenderGameOverlayEvent(event: RenderGameOverlayEvent.Post) {
        val mc = Minecraft.getMinecraft()
        if (regionInfo.isEmpty() || mc.gameSettings.showDebugInfo) return
        ChunkBoundsRenderer.renderRegionText(
            AllTheOverlaysConfig.CHUNKBOUNDS.overlayOffsetX,
            AllTheOverlaysConfig.CHUNKBOUNDS.overlayOffsetY,
            AllTheOverlaysConfig.CHUNKBOUNDS.position,
            regionInfo,
            AllTheOverlaysConfig.CHUNKBOUNDS.edgeColor.color().rgb,
        )
    }

    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        val player = Minecraft.getMinecraft().player
        if (event.phase != TickEvent.Phase.END || player == null) return
        if (renderMode != RenderMode.REGIONS) {
            regionInfo.clear()
            previousRegion.fill(Int.MAX_VALUE)
            return
        }

        val region = intArrayOf(
            player.chunkCoordX.floorDiv(REGION_SIZE),
            player.chunkCoordY.floorDiv(REGION_SIZE),
            player.chunkCoordZ.floorDiv(REGION_SIZE),
        )
        if (region.contentEquals(previousRegion)) return
        region.copyInto(previousRegion)
        regionInfo.clear()
        when {
            cubicChunksLoaded -> {
                regionInfo.add("region2d/${previousRegion.first()}.${previousRegion.last()}.2dr")
                regionInfo.add("region3d/${previousRegion.first()}.${previousRegion[1]}.${previousRegion.last()}.3dr")
            }

            else -> regionInfo.add("region/r.${previousRegion.first()}.${previousRegion.last()}.mca")
        }
    }
}
