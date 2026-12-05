/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.lightoverlay.api

import net.minecraft.entity.EnumCreatureType
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.math.BlockPos
import net.minecraft.world.World
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import kotlin.math.floor

abstract class LightScannerBase : LightScanner {
    protected val blockCache = mutableListOf<BlockPos>()
    protected val overlayCache = mutableListOf<Pair<BlockPos, RenderType>>()

    override fun update(player: EntityPlayer) {
        val px = floor(player.posX).toInt()
        val py = floor(player.posY).toInt()
        val pz = floor(player.posZ).toInt()

        clear()
        val vertical = py - AllTheOverlaysConfig.LIGHTLEVEL.downRange..py + AllTheOverlaysConfig.LIGHTLEVEL.upRange
        val range = -AllTheOverlaysConfig.LIGHTLEVEL.horizontalRange..AllTheOverlaysConfig.LIGHTLEVEL.horizontalRange
        range.forEach { xOrigin ->
            range.forEach { zOrigin ->
                if (!shouldCheck(BlockPos(px + xOrigin, py, pz + zOrigin), player.world)) return@forEach
                vertical.forEach { yOrigin ->
                    val pos = BlockPos(px + xOrigin, yOrigin, pz + zOrigin)
                    if (canDisplayLightLevel(pos, player.world)) blockCache.add(pos)
                    val mode = getSpawnModeAt(pos, player.world)
                    if (mode != RenderType.NONE) overlayCache.add(pos to mode)
                }
            }
        }
    }

    override fun clear() {
        blockCache.clear()
        overlayCache.clear()
    }

    override fun getScanPositions(): List<BlockPos> = blockCache

    override fun getLightModes(): List<Pair<BlockPos, RenderType>> = overlayCache

    override fun shouldCheck(pos: BlockPos, world: World): Boolean {
        if (AllTheOverlaysConfig.LIGHTLEVEL.ignoreSpawn) return true
        val biome = world.getBiome(pos)
        return biome.spawningChance > 0 && biome.getSpawnableList(EnumCreatureType.MONSTER).isNotEmpty()
    }

    abstract fun getSpawnModeAt(pos: BlockPos, world: World): RenderType

    abstract fun canDisplayLightLevel(pos: BlockPos, world: World): Boolean
}
