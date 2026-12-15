/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.durabilitytooltip

import org.ender_development.alltheoverlays.utils.extensions.translate

enum class DurabilityStage {
    PRISTINE,
    EXCELLENT,
    GOOD,
    WORN,
    WEATHERED,
    DAMAGED,
    BATTERED,
    BROKEN,
    ;

    val langKey: String = "tooltip.alltheoverlays.text.${name.lowercase()}"

    fun localized(): String = langKey.translate()

    companion object {
        /**
         * [PRISTINE] only when completely undamaged, [BROKEN] only when fully used up.
         * The six stages in between split the remaining range evenly.
         */
        fun of(damage: Int, maxDamage: Int): DurabilityStage {
            if (maxDamage <= 0 || damage <= 0) return PRISTINE
            if (damage >= maxDamage) return BROKEN

            val used = damage.toDouble() / maxDamage
            val middle = (used * 6).toInt().coerceAtMost(5)
            return entries[1 + middle]
        }
    }
}
