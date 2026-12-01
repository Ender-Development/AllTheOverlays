/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.lightoverlay.api

import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.math.BlockPos

interface LightScanner {
    fun update(player: EntityPlayer)
    fun clear()
    fun getLightModes(): List<Pair<BlockPos, RenderType>>
}
