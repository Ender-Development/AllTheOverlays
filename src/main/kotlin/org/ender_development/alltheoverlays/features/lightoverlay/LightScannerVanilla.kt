/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.lightoverlay

import net.minecraft.entity.EntityLiving
import net.minecraft.init.Blocks
import net.minecraft.util.math.AxisAlignedBB
import net.minecraft.util.math.BlockPos
import net.minecraft.world.EnumSkyBlock
import net.minecraft.world.World
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.features.lightoverlay.api.LightScannerBase
import org.ender_development.alltheoverlays.features.lightoverlay.api.RenderType

open class LightScannerVanilla : LightScannerBase() {
    companion object {
        private val TEST_BB = AxisAlignedBB(0.6 / 2, 0.0, 0.6 / 2, 1 - 0.6 / 2, 1.0, 1 - 0.6 / 2)
    }

    override fun getSpawnModeAt(pos: BlockPos, world: World): RenderType {
        val state = world.getBlockState(pos.down())
        return when {
            state.block == Blocks.BEDROCK -> RenderType.NONE
            world.getLightFor(EnumSkyBlock.BLOCK, pos) >= AllTheOverlaysConfig.LIGHTLEVEL.saveLevel -> RenderType.NONE
            !state.block.canCreatureSpawn(state, world, pos.down(), EntityLiving.SpawnPlacementType.ON_GROUND) -> RenderType.NONE
            !checkCollision(pos, world) -> RenderType.NONE
            world.getLightFor(EnumSkyBlock.SKY, pos) >= AllTheOverlaysConfig.LIGHTLEVEL.saveLevel -> RenderType.NIGHT
            else -> RenderType.ALWAYS
        }
    }

    override fun canDisplayLightLevel(pos: BlockPos, world: World): Boolean = world.getBlockState(pos).block == Blocks.AIR && world.getBlockState(pos.down()).block != Blocks.AIR

    private fun checkCollision(pos: BlockPos, world: World): Boolean {
        val state = world.getBlockState(pos)
        val bb = TEST_BB.offset(pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble())
        return when {
            state.isNormalCube || (!AllTheOverlaysConfig.LIGHTLEVEL.ignoreLayer && world.getBlockState(pos.up()).isNormalCube) -> false

            world.isAirBlock(pos) && (AllTheOverlaysConfig.LIGHTLEVEL.ignoreLayer || world.isAirBlock(pos.up())) -> true

            world.getCollisionBoxes(null, bb).isEmpty() && !world.containsAnyLiquid(bb) -> if (AllTheOverlaysConfig.LIGHTLEVEL.ignoreLayer) {
                true
            } else {
                val bb2 = bb.offset(0.0, 1.0, 0.0)
                world.getCollisionBoxes(null, bb2).isEmpty() && !world.containsAnyLiquid(bb2)
            }

            else -> false
        }
    }
}
