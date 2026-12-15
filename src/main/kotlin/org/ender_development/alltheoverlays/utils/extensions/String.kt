/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.utils.extensions

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.I18n
import net.minecraft.util.text.TextFormatting
import net.minecraftforge.fml.common.FMLCommonHandler
import org.ender_development.alltheoverlays.Reference
import java.awt.Color

fun String.color(): Color {
    check(this.length == 9 && this.first() == '#') { "[${Reference.MOD_NAME}] Invalid color format: $this. Expected: '#RRGGBBAA'" }
    val hex = this.substring(1)
    val red = Integer.parseInt(hex.substring(0, 2), 16)
    val green = Integer.parseInt(hex.substring(2, 4), 16)
    val blue = Integer.parseInt(hex.substring(4, 6), 16)
    val alpha = Integer.parseInt(hex.substring(6, 8), 16)
    return Color(red, green, blue, alpha)
}

fun String.translate(vararg format: Any): String = if (FMLCommonHandler.instance().effectiveSide.isServer) {
    @Suppress("DEPRECATION")
    net.minecraft.util.text.translation.I18n.translateToLocalFormatted(this, *format)
} else {
    I18n.format(this, *format)
}

/**
 * When providing a [Minecraft] instance you get the width of the string rendered, otherwise it returns [String.length].
 */
fun String.renderWidth(mc: Minecraft? = null): Int = if (FMLCommonHandler.instance().effectiveSide.isServer || mc == null) {
    this.length
} else {
    mc.fontRenderer.getStringWidth(this)
}

fun String.textFormat(vararg formatting: TextFormatting): String = "${formatting.joinToString("")}$this${TextFormatting.RESET}"
