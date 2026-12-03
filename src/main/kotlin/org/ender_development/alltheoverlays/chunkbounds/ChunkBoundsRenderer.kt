/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.chunkbounds

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.util.ResourceLocation
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.utils.enums.GuiPosition
import org.ender_development.alltheoverlays.utils.extensions.color
import org.lwjgl.opengl.GL11
import java.awt.Color
import kotlin.math.min

object ChunkBoundsRenderer {
    private val blank = ResourceLocation(Reference.MOD_ID, "textures/blank.png")
    private val render = Minecraft.getMinecraft().renderManager

    fun renderRegionText(offsetX: Int, offsetY: Int, position: GuiPosition, text: List<String>, colorBorder: Int = Color.white.rgb, colorBackground: Int = Color.black.rgb, padding: Int = 4) {
        val mc = Minecraft.getMinecraft()
        val fontRenderer = mc.fontRenderer
        val scaledResolution = ScaledResolution(mc)
        val (x, y) = position.drawBox(
            offsetX,
            offsetY,
            text.maxOf { fontRenderer.getStringWidth(it) + 2 * padding },
            fontRenderer.FONT_HEIGHT * text.size + 2 * padding,
            scaledResolution.scaledWidth,
            scaledResolution.scaledHeight,
            colorBorder,
            colorBackground,
        )
        val yText = y + padding
        text.forEach {
            fontRenderer.drawStringWithShadow(it, (x + padding).toFloat(), yText + (text.indexOf(it) * fontRenderer.FONT_HEIGHT).toFloat(), colorBorder)
        }
    }

    fun renderOverlays() {
        val player = Minecraft.getMinecraft().player
        Minecraft.getMinecraft().renderEngine.bindTexture(blank)

        GlStateManager.pushMatrix()
        GL11.glLineWidth(AllTheOverlaysConfig.CHUNKBOUNDS.boundsLineWidth)
        GlStateManager.translate(-render.viewerPosX, -render.viewerPosY, -render.viewerPosZ)

        val h = player.world.height.toDouble()
        val h0 = player.posY
        val h1 = min(h, h0 - ChunkBoundsHandler.CHUNK_SIZE)
        val h2 = min(h, h0 + ChunkBoundsHandler.CHUNK_SIZE)
        val h3 = min(h1, 0.0)

        val (x0, x1) = (player.chunkCoordX * ChunkBoundsHandler.CHUNK_SIZE).toDouble().let { it to it + ChunkBoundsHandler.CHUNK_SIZE }
        val (z0, z1) = (player.chunkCoordZ * ChunkBoundsHandler.CHUNK_SIZE).toDouble().let { it to it + ChunkBoundsHandler.CHUNK_SIZE }

        val radius = AllTheOverlaysConfig.CHUNKBOUNDS.radius * 16

        setColor(AllTheOverlaysConfig.CHUNKBOUNDS.edgeColor.color())
        val offsets = (-16 - radius)..radius step 16
        offsets.forEach { xo ->
            offsets.forEach { yo ->
                renderEdge(x0 - xo, z0 - yo, h, h3)
            }
        }

        if (AllTheOverlaysConfig.CHUNKBOUNDS.middle) {
            setColor(AllTheOverlaysConfig.CHUNKBOUNDS.middleColor.color())
            renderEdge(x0 + 8, z0 + 8, h, h3)
        }

        when (ChunkBoundsHandler.renderMode) {
            RenderMode.GRID -> {
                setColor(AllTheOverlaysConfig.CHUNKBOUNDS.gridColor.color())
                renderGrid(x0, h1, z0 - 0.005, x0, h2, z1 + 0.005, 1.0)
                renderGrid(x1, h1, z0 - 0.005, x1, h2, z1 + 0.005, 1.0)
                renderGrid(x0 - 0.005, h1, z0, x1 + 0.005, h2, z0, 1.0)
                renderGrid(x0 - 0.005, h1, z1, x1 + 0.005, h2, z1, 1.0)
            }

            RenderMode.REGIONS -> {
                val regionBlocks = ChunkBoundsHandler.REGION_SIZE * ChunkBoundsHandler.CHUNK_SIZE
                val (regionBorderX0, regionBorderX1) = (player.chunkCoordX.floorDiv(ChunkBoundsHandler.REGION_SIZE) * regionBlocks).let { it to it + regionBlocks }
                val (regionBorderY0, regionBorderY1) = (player.chunkCoordY.floorDiv(ChunkBoundsHandler.REGION_SIZE) * regionBlocks).let { it to it + regionBlocks }
                val (regionBorderZ0, regionBorderZ1) = (player.chunkCoordZ.floorDiv(ChunkBoundsHandler.REGION_SIZE) * regionBlocks).let { it to it + regionBlocks }

                setColor(AllTheOverlaysConfig.CHUNKBOUNDS.gridColor.color())
                renderGrid(regionBorderX0 - 0.005, regionBorderY0 - 0.005, regionBorderZ0 - 0.005, regionBorderX1 + 0.005, regionBorderY1 + 0.005, regionBorderZ1 + 0.005, 16.0)
            }

            else -> {}
        }

        GlStateManager.enableDepth()
        GlStateManager.popMatrix()
    }

    private fun setColor(color: Color) {
        val components = color.getRGBComponents(null)
        GlStateManager.color(components[0], components[1], components[2])
    }

    private fun renderEdge(x: Double, z: Double, h: Double, h3: Double) {
        val tess = Tessellator.getInstance()
        val renderer = tess.buffer

        renderer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION)
        renderer.pos(x, h3, z).endVertex()
        renderer.pos(x, h, z).endVertex()
        tess.draw()
    }

    private fun renderGrid(x0: Double, y0: Double, z0: Double, x1: Double, y1: Double, z1: Double, step: Double) {
        val tess = Tessellator.getInstance()
        val buf = tess.buffer

        fun line(ax: Double, ay: Double, az: Double, bx: Double, by: Double, bz: Double) {
            buf.pos(ax, ay, az).endVertex()
            buf.pos(bx, by, bz).endVertex()
        }

        fun steps(from: Double, to: Double) = generateSequence(from) { it + step }.takeWhile { it <= to }

        buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION)

        for (x in steps(x0, x1)) {
            line(x, y0, z0, x, y1, z0)
            line(x, y0, z1, x, y1, z1)
            line(x, y0, z0, x, y0, z1)
            line(x, y1, z0, x, y1, z1)
        }
        for (y in steps(y0, y1)) {
            line(x0, y, z0, x1, y, z0)
            line(x0, y, z1, x1, y, z1)
            line(x0, y, z0, x0, y, z1)
            line(x1, y, z0, x1, y, z1)
        }
        for (z in steps(z0, z1)) {
            line(x0, y0, z, x1, y0, z)
            line(x0, y1, z, x1, y1, z)
            line(x0, y0, z, x0, y1, z)
            line(x1, y0, z, x1, y1, z)
        }

        tess.draw()
    }
}
