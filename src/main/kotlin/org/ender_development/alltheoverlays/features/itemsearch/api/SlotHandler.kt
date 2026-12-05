/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch.api

import net.minecraft.client.gui.inventory.GuiContainer
import net.minecraft.inventory.Slot

object SlotHandler {
    private val overrides = mutableListOf<SlotPos>()

    fun addPosOverride(slotPos: SlotPos) {
        if (overrides.contains(slotPos) || slotPos is GuiContainer) return
        overrides.add(slotPos)
    }

    fun getViewSlot(container: GuiContainer, slot: Slot): ViewSlot? = when {
        container is SlotPos -> (container as SlotPos).slot(container, slot)
        overrides.isNotEmpty() -> overrides.map { it.slot(container, slot) }.first()
        else -> DefaultSlotView(slot)
    }
}
