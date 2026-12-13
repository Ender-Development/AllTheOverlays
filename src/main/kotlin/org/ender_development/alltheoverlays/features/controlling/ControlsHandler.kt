/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.controlling

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiButton
import net.minecraft.client.gui.GuiControls
import net.minecraft.client.gui.GuiMainMenu
import net.minecraft.client.gui.GuiOptionSlider
import net.minecraft.client.gui.GuiOptions
import net.minecraft.client.gui.GuiOptionsRowList
import net.minecraft.client.gui.GuiSlider
import net.minecraft.client.gui.GuiSnooper
import net.minecraft.client.gui.GuiVideoSettings
import net.minecraft.client.settings.GameSettings
import net.minecraft.util.SoundCategory
import net.minecraftforge.client.event.FOVUpdateEvent
import net.minecraftforge.client.event.GuiOpenEvent
import net.minecraftforge.client.event.GuiScreenEvent
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.common.config.Config
import net.minecraftforge.common.config.ConfigManager
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.utils.Utils
import org.ender_development.alltheoverlays.utils.extensions.translate

@SideOnly(Side.CLIENT)
class ControlsHandler {
    companion object {
        fun init() {
            MinecraftForge.EVENT_BUS.register(ControlsHandler())
        }
    }

    @SubscribeEvent
    fun onGuiOpen(event: GuiOpenEvent) {
        val gui = event.gui ?: return
        val mc = Minecraft.getMinecraft()
        if (AllTheOverlaysConfig.CONTROLS.improveKeybinds && (gui is GuiControls) && (gui !is ControlsGui)) event.gui = ControlsGui(mc.currentScreen, mc.gameSettings)
    }

    @SubscribeEvent
    fun onGuiInit(event: GuiScreenEvent.InitGuiEvent.Post) {
        val mc = event.gui.mc
        when (event.gui) {
            is GuiMainMenu -> {
                if (AllTheOverlaysConfig.CONTROLS.disableAutoJump) mc.gameSettings.autoJump = false
                if (AllTheOverlaysConfig.CONTROLS.disableTouchScreen) mc.gameSettings.touchscreen = false
                if (AllTheOverlaysConfig.CONTROLS.disableSnooper) mc.gameSettings.snooperEnabled = false
                if (AllTheOverlaysConfig.CONTROLS.disableRealms) {
                    mc.gameSettings.realmsNotifications = false
                    disableControl(event.buttonList, 14, isVisible = false)
                    event.buttonList.firstOrNull { it.id == 6 }?.width = 200
                }
                if (!Utils.isOptifineInstalled) {
                    GameSettings.Options.RENDER_DISTANCE.valueMax = AllTheOverlaysConfig.CONTROLS.overrideRenderDistance.toFloat()
                    if (mc.gameSettings.renderDistanceChunks > GameSettings.Options.RENDER_DISTANCE.valueMax) {
                        mc.gameSettings.renderDistanceChunks = GameSettings.Options.RENDER_DISTANCE.valueMax.toInt()
                    }
                    if (AllTheOverlaysConfig.CONTROLS.uncapFps) {
                        mc.gameSettings.enableVsync = false
                        mc.gameSettings.limitFramerate = GameSettings.Options.FRAMERATE_LIMIT.valueMax.toInt()
                    }
                }
                mc.gameSettings.anaglyph = false
                mc.gameSettings.saveOptions()
            }

            is GuiControls -> {
                if (AllTheOverlaysConfig.CONTROLS.disableAutoJump) disableControl(event.buttonList, GameSettings.Options.AUTO_JUMP)
                if (AllTheOverlaysConfig.CONTROLS.disableTouchScreen) disableControl(event.buttonList, GameSettings.Options.TOUCHSCREEN)
            }

            is GuiSnooper -> {
                if (AllTheOverlaysConfig.CONTROLS.disableSnooper) disableControl(event.buttonList, 1)
            }

            is GuiOptions -> {
                if (AllTheOverlaysConfig.CONTROLS.disableRealms) disableControl(event.buttonList, GameSettings.Options.REALMS_NOTIFICATIONS, isVisible = false)
                if (AllTheOverlaysConfig.CONTROLS.additionalMasterSlider) {
                    val btn = event.buttonList.filterIsInstance<GuiOptionSlider>().maxByOrNull { it.x } ?: return
                    val x = btn.x + btn.width + 10
                    val y = btn.y + if (AllTheOverlaysConfig.CONTROLS.disableRealms) 0 else 27
                    event.buttonList.add(GuiSlider(ControlsMasterAudio(), -999, x, y, SoundCategory.MASTER.name, 0f, 1f, mc.gameSettings.getSoundLevel(SoundCategory.MASTER), ControlsMasterAudio()))
                }
            }

            is GuiVideoSettings -> {
                val options = ((event.gui as? GuiVideoSettings)?.optionsRowList as? GuiOptionsRowList)?.options ?: return
                if (AllTheOverlaysConfig.CONTROLS.uncapFps) {
                    val ops = options.flatMap { listOf(it.buttonA, it.buttonB) }
                    disableControl(ops, GameSettings.Options.FRAMERATE_LIMIT)
                    disableControl(ops, GameSettings.Options.ENABLE_VSYNC)
                }
                // Yes, we just replace the 3D anaglyph button with a new slider, nobody should use this anyway
                options[2] = GuiOptionsRowList.Row(
                    net.minecraftforge.fml.client.config.GuiSlider(
                        1312,
                        event.gui.width / 2 - 155,
                        0,
                        150,
                        20,
                        "${"options.alltheoverlays.foveffectscale".translate()} ",
                        "%",
                        0.0,
                        100.0,
                        AllTheOverlaysConfig.CONTROLS.fovEffectScale * 100,
                        false,
                        true,
                    ),
                    options[2].buttonB,
                )
            }
        }
    }

    @SubscribeEvent
    fun onDrawScreen(event: GuiScreenEvent.DrawScreenEvent) {
        when (event.gui) {
            is GuiVideoSettings -> {
                val currentValue = (((event.gui as? GuiVideoSettings)?.optionsRowList as? GuiOptionsRowList)?.options[2]?.buttonA as? net.minecraftforge.fml.client.config.GuiSlider)?.value?.div(100)
                val saveValue = AllTheOverlaysConfig.CONTROLS.fovEffectScale
                if (currentValue != null && currentValue != saveValue) {
                    AllTheOverlaysConfig.CONTROLS.fovEffectScale = currentValue
                }
            }
        }
    }

    @SubscribeEvent
    fun onActionPerformed(event: GuiScreenEvent.ActionPerformedEvent) {
        when (event.gui) {
            is GuiVideoSettings -> {
                val button = event.button
                if (button != null && button.enabled && button.id == 200) {
                    ConfigManager.sync(Reference.MOD_ID, Config.Type.INSTANCE)
                }
            }
        }
    }

    @SubscribeEvent
    fun onFovUpdate(event: FOVUpdateEvent) {
        event.newfov = 1 + event.fov.dec() * AllTheOverlaysConfig.CONTROLS.fovEffectScale.toFloat()
    }

    private fun disableControl(buttonList: List<GuiButton>, option: GameSettings.Options, isVisible: Boolean = true) = disableControl(buttonList, option.ordinal, isVisible)

    private fun disableControl(buttonList: List<GuiButton>, id: Int, isVisible: Boolean = true) = buttonList
        .firstOrNull { it.id == id }
        ?.apply {
            enabled = false
            visible = isVisible
        }
}
