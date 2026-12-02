/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.utils

import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.text.TextComponentString
import org.ender_development.alltheoverlays.utils.extensions.translate

object Utils {
    fun notifyPlayer(name: String, enabled: Boolean, player: EntityPlayer) {
        val state = "msg.alltheoverlays.${if (enabled) "on" else "off"}".translate()
        val text = TextComponentString("msg.alltheoverlays.$name".translate(state))
        player.sendStatusMessage(text, true)
    }
}
