/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.controlling

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiPageButtonList
import net.minecraft.client.gui.GuiSlider
import net.minecraft.util.SoundCategory
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.utils.extensions.translate

@SideOnly(Side.CLIENT)
class ControlsMasterAudio :
    GuiPageButtonList.GuiResponder,
    GuiSlider.FormatHelper {
    override fun setEntryValue(id: Int, value: Boolean) {
        // NO-OP
    }

    override fun setEntryValue(id: Int, value: Float) {
        val mc = Minecraft.getMinecraft()
        mc.gameSettings.setSoundLevel(SoundCategory.MASTER, value)
        mc.gameSettings.saveOptions()
    }

    override fun setEntryValue(id: Int, value: String) {
        // NO-OP
    }

    override fun getText(id: Int, name: String, value: Float): String {
        val volume = Minecraft.getMinecraft().gameSettings.getSoundLevel(SoundCategory.MASTER)
        val display = if (volume == 0f) "options.off".translate() else "${volume.times(100).toInt()}%"
        return "${"soundCategory.master".translate()}: $display"
    }
}
