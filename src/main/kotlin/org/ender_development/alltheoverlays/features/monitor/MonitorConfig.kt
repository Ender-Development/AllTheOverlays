/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.monitor

import net.minecraftforge.common.config.Config
import org.ender_development.alltheoverlays.utils.enums.GuiPosition

class MonitorConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should the overlay be shown by default?")
    var onByDefault = false

    @JvmField
    @Config.Comment("Overlay Position")
    var position = GuiPosition.TOP_LEFT

    @JvmField
    @Config.Comment("Show FPS?")
    var showFps = true

    @JvmField
    @Config.Comment("Show 1% low?")
    var showOnePercentLow = true

    @JvmField
    @Config.Comment("Show 0.01% low?")
    var showZeroZeroOneLow = false

    @JvmField
    @Config.Comment("Show TPS?")
    var showTps = true

    @JvmField
    @Config.Comment("Show average TPS?")
    var showAvgTps = true

    @JvmField
    @Config.Comment("Show mean time per Tick?")
    var showTicks = true

    @JvmField
    @Config.Comment("Show Ping?")
    var showPing = true

    @JvmField
    @Config.Comment("Show RAM?")
    var showRam = true

    @JvmField
    @Config.Comment("Show CPU Load?")
    var showCpu = true

    @JvmField
    @Config.Comment("Show VRAM?")
    var showVram = true

    @JvmField
    @Config.Comment($$"The order in which each element should be shown. Use '|' as separator and '$n' for line breaks.")
    var order = $$"$fps | $tps | $avgtps | $tick$n$ping | $low1 | $low001$n$ram | $cpu | $vram"

    @JvmField
    @Config.Comment("Background Color. Format: #RRGGBBAA")
    var colorBackground = "#000000B0"

    @JvmField
    @Config.Comment("Border Color. Format: #RRGGBBAA")
    var colorBorder = "#AAAAAAFF"

    @JvmField
    @Config.Comment("Text Color. Format: #RRGGBBAA")
    var colorText = "#FFFFFFFF"

    @JvmField
    @Config.Comment("Dynamic Text Color")
    var dynamicTextColor = true

    @JvmField
    @Config.Comment("Overlay X Offset")
    var overlayOffsetX = 10

    @JvmField
    @Config.Comment("Overlay Y Offset")
    var overlayOffsetY = 10
}
