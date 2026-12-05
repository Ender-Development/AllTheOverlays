/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch.api

import net.minecraft.inventory.Slot

interface ViewSlot {
    val slot: Slot
    val search: Boolean
    fun renderPos(guiLeft: Int, guiTop: Int): Pair<Double, Double>
}
