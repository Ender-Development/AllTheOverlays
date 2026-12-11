/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.controlling

import net.minecraftforge.common.config.Config

class ControlsConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.Comment("Should enable better Keybind GUI?")
    var improveKeybinds = true

    @JvmField
    @Config.Comment("Should a master volume slider be added to the controls GUI?")
    var additionalMasterSlider = true

    @JvmField
    @Config.RequiresWorldRestart
    @Config.Comment("Should Auto-Jump be disabled?")
    var disableAutoJump = true

    @JvmField
    @Config.RequiresWorldRestart
    @Config.Comment("Should Touch-Screen be disabled?")
    var disableTouchScreen = true

    @JvmField
    @Config.RequiresWorldRestart
    @Config.Comment("Should hardware snooping be disabled?")
    var disableSnooper = true

    @JvmField
    @Config.RequiresWorldRestart
    @Config.Comment("Should Realms be disabled?")
    var disableRealms = true

    @JvmField
    @Config.RequiresWorldRestart
    @Config.Comment("Override the max render distance a player can set")
    @Config.RangeInt(min = 2, max = Int.MAX_VALUE)
    var overrideRenderDistance = 32

    @JvmField
    @Config.RequiresWorldRestart
    @Config.Comment("Disable Vsync and uncap FPS")
    var uncapFps = true

    @JvmField
    @Config.Comment("Multiplier for FOV effects. Can also be changed via slider in video settings.")
    @Config.RangeDouble(min = 0.0, max = 1.0)
    var fovEffectScale = 1.0
}
