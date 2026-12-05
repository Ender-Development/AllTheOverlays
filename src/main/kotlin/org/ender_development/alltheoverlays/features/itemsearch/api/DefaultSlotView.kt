/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch.api

import net.minecraft.inventory.Slot

class DefaultSlotView(override val slot: Slot, override val search: Boolean = true) : ViewSlot {
    override fun renderPos(guiLeft: Int, guiTop: Int): Pair<Double, Double> = slot.xPos.toDouble() to slot.yPos.toDouble()
}
