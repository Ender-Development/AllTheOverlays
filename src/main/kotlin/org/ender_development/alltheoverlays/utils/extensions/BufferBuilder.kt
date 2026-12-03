/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.utils.extensions

import net.minecraft.client.renderer.BufferBuilder

fun BufferBuilder.vertex(x: Double, y: Double, z: Double = 1000.0) = pos(x, y, z).endVertex()

fun BufferBuilder.rect(x0: Double, y0: Double, x1: Double, y1: Double, z: Double = 1000.0) {
    vertex(x1, y0, z)
    vertex(x0, y0, z)
    vertex(x0, y1, z)
    vertex(x1, y1, z)
}
