/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.lightoverlay

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.util.ResourceLocation
import net.minecraft.util.math.BlockPos
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.features.lightoverlay.api.LightRenderer
import org.ender_development.alltheoverlays.features.lightoverlay.api.LightScanner
import org.ender_development.alltheoverlays.features.lightoverlay.api.RenderType
import org.ender_development.alltheoverlays.utils.extensions.color
import org.lwjgl.opengl.GL11
import java.awt.Color

class LightOverlayRenderer : LightRenderer {
    companion object {
        private val texture = ResourceLocation(Reference.MOD_ID, "textures/blank.png")
        private val render = Minecraft.getMinecraft().renderManager

        // Gets wonky at 20Mio+ x / z
        fun renderCross(pos: BlockPos, color: Color) {
            val y = pos.y + 0.005
            val x0 = pos.x.toDouble()
            val x1 = x0.inc()
            val z0 = pos.z.toDouble()
            val z1 = z0.inc()

            val tessellator = Tessellator.getInstance()
            val renderer = tessellator.buffer

            renderer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR)
            listOf(
                x0 to z0,
                x1 to z1,
                x1 to z0,
                x0 to z1,
            ).forEach { renderer.pos(it.first, y, it.second).color(color.red, color.green, color.blue, color.alpha).endVertex() }
            tessellator.draw()
        }
    }

    override fun renderOverlays(scanner: LightScanner) {
        Minecraft.getMinecraft().renderEngine.bindTexture(texture)
        GlStateManager.pushMatrix()
        GL11.glLineWidth(AllTheOverlaysConfig.LIGHTLEVEL.spawnLineWidth)
        GlStateManager.translate(-render.viewerPosX, -render.viewerPosY, -render.viewerPosZ)

        scanner.getLightModes().forEach {
            when (it.second) {
                RenderType.NONE -> return@forEach
                RenderType.NIGHT -> renderCross(it.first, AllTheOverlaysConfig.LIGHTLEVEL.spawnNightColor.color())
                RenderType.ALWAYS -> renderCross(it.first, AllTheOverlaysConfig.LIGHTLEVEL.spawnAlwaysColor.color())
            }
        }

        GlStateManager.popMatrix()
    }
}
