/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.utils.extensions

import net.minecraft.client.renderer.GlStateManager
import java.awt.Color

fun Color.applyToGlStateManager(applyAlpha: Boolean = true): Color {
    val components = this.getRGBComponents(null)
    GlStateManager.color(components[0], components[1], components[2], if (applyAlpha) components[3] else 1f)
    return this
}
