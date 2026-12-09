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

fun BufferBuilder.vertex(x: Double, y: Double, z: Double = 1000.0, u: Double, v: Double, r: Int, g: Int, b: Int, a: Int = 255) = pos(x, y, z).tex(u, v).color(r, g, b, a).endVertex()

fun BufferBuilder.texturedRect(x0: Double, y0: Double, x1: Double, y1: Double, r: Int, g: Int, b: Int, a: Int = 255, z: Double = 0.0) {
    vertex(x0, y1, z, 0.0, 1.0, r, g, b, a)
    vertex(x1, y1, z, 1.0, 1.0, r, g, b, a)
    vertex(x1, y0, z, 1.0, 0.0, r, g, b, a)
    vertex(x0, y0, z, 0.0, 0.0, r, g, b, a)
}
