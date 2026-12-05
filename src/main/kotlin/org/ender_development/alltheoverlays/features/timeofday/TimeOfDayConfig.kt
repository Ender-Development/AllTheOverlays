/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.timeofday

import net.minecraftforge.common.config.Config
import org.ender_development.alltheoverlays.utils.enums.GuiPosition

class TimeOfDayConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.Comment("Overlay Position")
    var position = GuiPosition.BOTTOM_LEFT

    @JvmField
    @Config.Comment("Overlay X Offset")
    var overlayOffsetX = 10

    @JvmField
    @Config.Comment("Overlay Y Offset")
    var overlayOffsetY = 10

    @JvmField
    @Config.Comment("Time format for the display, either 24H or 12H")
    var twentyFourHourFormat = true

    @JvmField
    @Config.Comment("Use 'Light' / 'Dark' instead of 'Day' / 'Night'")
    var lightDark = true

    @JvmField
    @Config.Comment("Should the overlay be shown even when daylight cycling is off?")
    var showWithoutDaylightCycle = false

    @JvmField
    @Config.Comment("Should the overlay be shown in GUIs?")
    var showInGui = false

    @JvmField
    @Config.Comment("Should the overlay be shown if the player is in Adventure mode?")
    var showInAdventureMode = false
}
