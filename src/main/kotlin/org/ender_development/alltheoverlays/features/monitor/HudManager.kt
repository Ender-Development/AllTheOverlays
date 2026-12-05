/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.monitor

import com.sun.management.OperatingSystemMXBean
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.I18n
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import org.ender_development.alltheoverlays.Reference
import org.ender_development.alltheoverlays.utils.Utils
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GLContext
import java.lang.management.ManagementFactory
import kotlin.math.max

object HudManager {
    private const val MAX_SAMPELS = 200
    private val fpsSamples = ArrayDeque<Int>(MAX_SAMPELS)
    private val tpsSamples = ArrayDeque<Int>(MAX_SAMPELS)

    var visible = AllTheOverlaysConfig.MONITOR.onByDefault

    var tps = 20.0
    var tick = 50.0
    var ping = 0
    var oneLow = 0
    var zeroZeroOneLow = 0

    private var lastTime = 0L
    private var currentFps = 0

    val avgTps: Double
        get() = if (tpsSamples.isEmpty()) tps else (tpsSamples.sumOf { it } / tpsSamples.size).toDouble()
    val ramLoad: String
        get() = Runtime.getRuntime().let {
            val used = ((it.totalMemory() - it.freeMemory()) / 1048576L).toInt()
            val total = (it.maxMemory() / 1048576L).toInt().toString()
            return@let "${"%0${total.length}d".format(used)}/${total}MB"
        }
    val cpuLoad: Int
        get() = try {
            val load = (ManagementFactory.getOperatingSystemMXBean() as OperatingSystemMXBean).systemCpuLoad
            if (load < 0) 0 else (load * 100).toInt()
        } catch (_: Exception) {
            0
        }
    val vramLoad: String
        get() = try {
            val caps = GLContext.getCapabilities()
            when {
                caps.GL_NVX_gpu_memory_info -> {
                    val total = GL11.glGetInteger(36936)
                    val avail = GL11.glGetInteger(36937)
                    val totalMB = (total / 1024).toString()
                    val availMB = "%0${totalMB.length}d".format((total - avail) / 1024)
                    "$availMB/${totalMB}MB"
                }

                caps.GL_ATI_meminfo -> {
                    val buffer = BufferUtils.createIntBuffer(4)
                    GL11.glGetInteger(34812, buffer)
                    I18n.format("gui.${Reference.MOD_ID}.display.vram", buffer[0] / 1024)
                }

                else -> "N/A"
            }
        } catch (_: Exception) {
            "N/A"
        }

    fun toggleVisibility() {
        visible = !visible
        Utils.notifyPlayer("toggle_performance_overlay", if (visible) "on" else "off", Minecraft.getMinecraft().player)
    }

    fun updateTpsPing(newTps: Double, newTick: Double, newPing: Int) {
        if (newPing != 0) {
            ping = newPing
        }
        tick = newTick
        tps = newTps
        tpsSamples.let { if (it.size >= MAX_SAMPELS) it.removeFirst() }
        tpsSamples.addLast(newPing)
    }

    fun addFpsSample(fps: Int) {
        currentFps = fps
        fpsSamples.let { if (it.size >= MAX_SAMPELS) it.removeFirst() }
        fpsSamples.addLast(currentFps)
        val now = System.currentTimeMillis()
        if (Math.subtractExact(now, lastTime) < 500L) return
        recalcLows()
        lastTime = now
    }

    private fun recalcLows() {
        if (fpsSamples.isEmpty()) {
            oneLow = currentFps
            zeroZeroOneLow = currentFps
            return
        }
        val sorted = fpsSamples.sorted()
        oneLow = sorted[max(0, (sorted.size * 0.01).toInt() - 1)]
        zeroZeroOneLow = sorted[max(0, (sorted.size * 0.0001).toInt() - 1)]
    }
}
