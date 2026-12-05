/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch.integration

import net.minecraft.client.gui.inventory.GuiContainer
import net.minecraft.inventory.Slot
import org.ender_development.alltheoverlays.features.itemsearch.api.SlotPos
import org.ender_development.alltheoverlays.features.itemsearch.api.ViewSlot
import slimeknights.mantle.client.gui.GuiMultiModule

class MantleGui : SlotPos {
    override fun slot(gui: GuiContainer, slot: Slot): ViewSlot? = if (gui is GuiMultiModule) MantleSlotView(slot, gui) else null

    class MantleSlotView(override val slot: Slot, val gui: GuiMultiModule) : ViewSlot {
        override val search: Boolean
            get() = slot.inventory.sizeInventory > slot.slotIndex

        override fun renderPos(guiLeft: Int, guiTop: Int): Pair<Double, Double> = -guiLeft.toDouble() + gui.cornerX + slot.xPos to -guiTop.toDouble() + gui.cornerY + slot.yPos
    }
}
