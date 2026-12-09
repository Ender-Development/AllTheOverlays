/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.utils

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.text.TextComponentString
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.utils.extensions.translate
import org.lwjgl.opengl.GL11

object Utils {
    fun notifyPlayer(name: String, state: String, player: EntityPlayer) {
        val state = "msg.alltheoverlays.$state".translate()
        val text = TextComponentString("msg.alltheoverlays.$name".translate(state))
        player.sendStatusMessage(text, true)
    }

    @SideOnly(Side.CLIENT)
    fun drawNamePlate(text: String, x: Double, y: Double, z: Double) {
        val mc = Minecraft.getMinecraft()
        val render = mc.renderManager
        val pitchYaw = mc.player.pitchYaw
        val i = mc.fontRenderer.getStringWidth(text) / 2
        val lightingWasEnabled = GL11.glIsEnabled(GL11.GL_LIGHTING)
        GlStateManager.pushMatrix()
        GlStateManager.translate(-render.viewerPosX, -render.viewerPosY, -render.viewerPosZ)
        GlStateManager.translate(x, y, z)
        GlStateManager.glNormal3f(0.0F, 1.0F, 0.0F)
        GlStateManager.rotate(-pitchYaw.y, 0.0F, 1.0F, 0.0F)
        GlStateManager.rotate(pitchYaw.x, 1.0F, 0.0F, 0.0F)
        GlStateManager.scale(-0.025F, -0.025F, 0.025F)
        GlStateManager.disableLighting()
        GlStateManager.depthMask(false)
        GlStateManager.enableBlend()
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO)
        GlStateManager.disableTexture2D()

        val tessellator = Tessellator.getInstance()
        val bufferbuilder = tessellator.buffer
        bufferbuilder.begin(7, DefaultVertexFormats.POSITION)
        GlStateManager.color(0.0F, 0.0F, 0.0F, 0.25F)
        bufferbuilder.pos(-i - 1.0, -1.0, 0.0).endVertex()
        bufferbuilder.pos(-i - 1.0, 8.0, 0.0).endVertex()
        bufferbuilder.pos(i + 1.0, 8.0, 0.0).endVertex()
        bufferbuilder.pos(i + 1.0, -1.0, 0.0).endVertex()
        tessellator.draw()

        GlStateManager.enableTexture2D()
        GlStateManager.depthMask(true)
        mc.fontRenderer.drawString(text, -i, 0, -1)
        if (lightingWasEnabled) GlStateManager.enableLighting()
        GlStateManager.disableBlend()
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F)
        GlStateManager.popMatrix()
    }

    val isOptifineInstalled: Boolean
        get() = try {
            Class.forName("optifine.Installer", false, this.javaClass.classLoader)
            true
        } catch (_: ClassNotFoundException) {
            false
        }
}
