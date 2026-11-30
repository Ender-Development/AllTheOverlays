/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.monitor.network

import io.netty.buffer.ByteBuf
import net.minecraft.client.Minecraft
import net.minecraftforge.fml.common.network.simpleimpl.IMessage
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext
import org.ender_development.alltheoverlays.monitor.hud.HudManager

class TpsPing(var tps: Double, var tick: Double, var ping: Int) : IMessage {
    constructor() : this(0.0, 0.0, 0)

    override fun fromBytes(buf: ByteBuf?) {
        if (buf == null) return
        tps = buf.readDouble()
        tick = buf.readDouble()
        ping = buf.readInt()
    }

    override fun toBytes(buf: ByteBuf?) {
        if (buf == null) return
        buf.writeDouble(tps)
        buf.writeDouble(tick)
        buf.writeInt(ping)
    }

    class Handler : IMessageHandler<TpsPing, IMessage> {
        override fun onMessage(message: TpsPing?, ctx: MessageContext?): IMessage? {
            if (message == null) return message
            Minecraft.getMinecraft().addScheduledTask { HudManager.updateTpsPing(message.tps, message.tick, message.ping) }
            return null
        }
    }
}
