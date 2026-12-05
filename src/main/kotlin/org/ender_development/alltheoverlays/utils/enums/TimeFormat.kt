/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.utils.enums

import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.utils.extensions.translate

enum class TimeFormat {
    TWENTY_FOUR_HOUR {
        override fun displayHour(hour24: Long) = hour24
        override fun suffix(hour24: Long) = ""
    },
    TWELVE_HOUR {
        override fun displayHour(hour24: Long) = when {
            hour24 == 0L -> 12L
            hour24 > 12L -> hour24 - 12L
            else -> hour24
        }

        override fun suffix(hour24: Long) = " " + (if (hour24 >= 12L) "timeOfDayOverlay.pm" else "timeOfDayOverlay.am").translate()
    }, ;

    protected abstract fun displayHour(hour24: Long): Long
    protected abstract fun suffix(hour24: Long): String

    fun format(worldTime: Long): String {
        val hour24 = hourOf(worldTime)
        val hour = displayHour(hour24).toString().padStart(2, '0')
        val minute = minuteOf(worldTime).toString().padStart(2, '0')
        return "$hour:$minute${suffix(hour24)}"
    }

    companion object {
        fun hourOf(worldTime: Long) = (worldTime / 1000L + 6L) % 24L
        fun minuteOf(worldTime: Long) = (worldTime % 1000L) * 60L / 1000L
        fun dayOf(worldTime: Long) = (worldTime + 6000L) / 24000L + 1L

        fun fromConfig() = if (AllTheOverlaysConfig.TIMEOFDAY.twentyFourHourFormat) TWENTY_FOUR_HOUR else TWELVE_HOUR
    }
}
